package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.remote.CloudSermon
import com.example.data.remote.CloudSermonTopic
import com.example.data.remote.OperationType
import com.example.data.remote.SecuritySettings
import com.example.data.remote.WorkspaceState
import com.example.data.remote.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

data class SyncedSermons(
    val sermons: List<CloudSermon>,
    val hasPendingWrites: Boolean = false
)

interface SermonCloudGateway {
    fun observeSermons(userId: String): Flow<List<CloudSermon>>
    fun observeSermonsWithMetadata(userId: String): Flow<SyncedSermons> =
        observeSermons(userId).map { SyncedSermons(sermons = it, hasPendingWrites = false) }
    suspend fun getSermonOnce(userId: String, sermonId: String): Result<CloudSermon?>
    suspend fun getSermonCount(userId: String): Result<Int>
    suspend fun createSermon(userId: String, sermon: CloudSermon, explicitId: String? = null): Result<String>
    suspend fun updateSermon(userId: String, sermonId: String, sermon: CloudSermon): Result<Unit>
    suspend fun deleteSermon(userId: String, sermonId: String): Result<Unit>
    fun observeSecuritySettings(userId: String): Flow<SecuritySettings?>
    suspend fun saveSecuritySettings(
        userId: String,
        lockEnabled: Boolean,
        passwordHash: String,
        passwordSalt: String,
        hint: String
    ): Result<Unit>
    fun observeWorkspaceState(userId: String): Flow<WorkspaceState?>
    suspend fun saveWorkspaceState(userId: String, state: WorkspaceState): Result<Unit>
    suspend fun refreshFromServer(userId: String): Result<Unit>
}

class CloudSermonRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : SermonCloudGateway {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Usuário precisa estar conectado com Google antes de acessar a nuvem.")
        if (expectedUserId != null) {
            check(uid == expectedUserId) { "Usuário conectado foi alterado; operação cancelada." }
        }
        return uid
    }

    override fun observeSermons(userId: String): Flow<List<CloudSermon>> =
        observeSermonsWithMetadata(userId).map { it.sermons }

    override fun observeSermonsWithMetadata(userId: String): Flow<SyncedSermons> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/sermons"
        emitAll(
            db.collection("users").document(uid).collection("sermons")
                .snapshots(MetadataChanges.INCLUDE)
                .map { snapshot ->
                    val items = snapshot.toObjects(
                        CloudSermon::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                    SyncedSermons(
                        sermons = items,
                        hasPendingWrites = snapshot.metadata.hasPendingWrites()
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    override suspend fun getSermonOnce(userId: String, sermonId: String): Result<CloudSermon?> {
        val docPath = "users/$userId/sermons/$sermonId"
        return try {
            val uid = requireUserId(userId)
            require(sermonId.isNotBlank()) { "Sermon ID must not be blank" }
            val snap = db.collection("users").document(uid)
                .collection("sermons").document(sermonId)
                .get()
                .await()
            val sermon = snap.toObject(
                CloudSermon::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(sermon)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    override suspend fun getSermonCount(userId: String): Result<Int> {
        val path = "users/$userId/sermons"
        return try {
            val uid = requireUserId(userId)
            val snap = db.collection("users").document(uid)
                .collection("sermons")
                .get()
                .await()
            Result.success(snap.size())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    override suspend fun createSermon(
        userId: String,
        sermon: CloudSermon,
        explicitId: String?
    ): Result<String> {
        val docId = (explicitId?.takeIf { it.matches(Regex("^[a-zA-Z0-9_\\-]+$")) }
            ?: UUID.randomUUID().toString().replace("-", "_")).take(128)
        val docPath = "users/$userId/sermons/$docId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
                .collection("sermons").document(docId)

            val boundedTopics = sermon.topics.take(50).map { topic ->
                CloudSermonTopic(
                    id = topic.id.ifBlank { UUID.randomUUID().toString().replace("-", "_") }.take(128),
                    title = topic.title.take(300),
                    content = topic.content.take(20000)
                ).toMap()
            }

            val payload = mapOf(
                "userId" to uid,
                "title" to sermon.title.take(300),
                "church" to sermon.church.take(200),
                "date" to sermon.date.take(40),
                "time" to sermon.time.take(40),
                "location" to sermon.location.take(200),
                "scriptureText" to sermon.scriptureText.take(4000),
                "introduction" to sermon.introduction.take(20000),
                "topics" to boundedTopics,
                "conclusion" to sermon.conclusion.take(20000),
                "appeal" to sermon.appeal.take(20000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun updateSermon(
        userId: String,
        sermonId: String,
        sermon: CloudSermon
    ): Result<Unit> {
        val docPath = "users/$userId/sermons/$sermonId"
        return try {
            val uid = requireUserId(userId)
            require(sermonId.isNotBlank() && sermonId.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) {
                "Invalid sermon ID for update"
            }
            val docRef = db.collection("users").document(uid)
                .collection("sermons").document(sermonId)

            val boundedTopics = sermon.topics.take(50).map { topic ->
                CloudSermonTopic(
                    id = topic.id.ifBlank { UUID.randomUUID().toString().replace("-", "_") }.take(128),
                    title = topic.title.take(300),
                    content = topic.content.take(20000)
                ).toMap()
            }

            val payload = mapOf(
                "title" to sermon.title.take(300),
                "church" to sermon.church.take(200),
                "date" to sermon.date.take(40),
                "time" to sermon.time.take(40),
                "location" to sermon.location.take(200),
                "scriptureText" to sermon.scriptureText.take(4000),
                "introduction" to sermon.introduction.take(20000),
                "topics" to boundedTopics,
                "conclusion" to sermon.conclusion.take(20000),
                "appeal" to sermon.appeal.take(20000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun deleteSermon(userId: String, sermonId: String): Result<Unit> {
        val docPath = "users/$userId/sermons/$sermonId"
        return try {
            val uid = requireUserId(userId)
            require(sermonId.isNotBlank() && sermonId.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) {
                "Invalid sermon ID for delete"
            }
            db.collection("users").document(uid)
                .collection("sermons").document(sermonId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    override fun observeSecuritySettings(userId: String): Flow<SecuritySettings?> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/settings/security"
        emitAll(
            db.collection("users").document(uid)
                .collection("settings").document("security")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            SecuritySettings::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    override suspend fun saveSecuritySettings(
        userId: String,
        lockEnabled: Boolean,
        passwordHash: String,
        passwordSalt: String,
        hint: String
    ): Result<Unit> {
        val docPath = "users/$userId/settings/security"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
                .collection("settings").document("security")

            if (lockEnabled) {
                require(passwordHash.length == 64 && passwordSalt.length >= 16) {
                    "Password hash/salt invalid for enabled lock"
                }
            }

            val existingSnap = docRef.get().await()
            if (!existingSnap.exists()) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "lockEnabled" to lockEnabled,
                    "passwordHash" to passwordHash.take(128),
                    "passwordSalt" to passwordSalt.take(64),
                    "hint" to hint.take(120),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf(
                    "lockEnabled" to lockEnabled,
                    "passwordHash" to passwordHash.take(128),
                    "passwordSalt" to passwordSalt.take(64),
                    "hint" to hint.take(120),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    override fun observeWorkspaceState(userId: String): Flow<WorkspaceState?> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/settings/workspace"
        emitAll(
            db.collection("users").document(uid)
                .collection("settings").document("workspace")
                .snapshots(MetadataChanges.INCLUDE)
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            WorkspaceState::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    override suspend fun saveWorkspaceState(userId: String, state: WorkspaceState): Result<Unit> {
        val docPath = "users/$userId/settings/workspace"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
                .collection("settings").document("workspace")

            val existingSnap = docRef.get().await()
            if (!existingSnap.exists()) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "activeSermonId" to state.activeSermonId.take(128),
                    "selectedNavIndex" to state.selectedNavIndex.coerceIn(0, 5),
                    "bibleTab" to state.bibleTab.coerceIn(0, 3),
                    "bibleSearchQuery" to state.bibleSearchQuery.take(200),
                    "bibleSelectedTheme" to state.bibleSelectedTheme.take(80),
                    "bibleSelectedBookId" to state.bibleSelectedBookId.take(40),
                    "bibleSelectedChapter" to state.bibleSelectedChapter.coerceIn(0, 200),
                    "selectedPortalId" to state.selectedPortalId.take(64),
                    "portalCurrentUrl" to state.portalCurrentUrl.take(500),
                    "timerMinutes" to state.timerMinutes.coerceIn(1, 180),
                    "deviceSessionId" to state.deviceSessionId.take(128),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf(
                    "activeSermonId" to state.activeSermonId.take(128),
                    "selectedNavIndex" to state.selectedNavIndex.coerceIn(0, 5),
                    "bibleTab" to state.bibleTab.coerceIn(0, 3),
                    "bibleSearchQuery" to state.bibleSearchQuery.take(200),
                    "bibleSelectedTheme" to state.bibleSelectedTheme.take(80),
                    "bibleSelectedBookId" to state.bibleSelectedBookId.take(40),
                    "bibleSelectedChapter" to state.bibleSelectedChapter.coerceIn(0, 200),
                    "selectedPortalId" to state.selectedPortalId.take(64),
                    "portalCurrentUrl" to state.portalCurrentUrl.take(500),
                    "timerMinutes" to state.timerMinutes.coerceIn(1, 180),
                    "deviceSessionId" to state.deviceSessionId.take(128),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun refreshFromServer(userId: String): Result<Unit> {
        val path = "users/$userId/sermons"
        return try {
            val uid = requireUserId(userId)
            val userRef = db.collection("users").document(uid)
            userRef.collection("sermons").get(Source.SERVER).await()
            userRef.collection("settings").document("workspace").get(Source.SERVER).await()
            userRef.collection("settings").document("security").get(Source.SERVER).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }
}

package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.remote.CloudSermon
import com.example.data.remote.SecuritySettings
import com.example.data.remote.WorkspaceState
import com.example.data.repository.SermonCloudGateway
import com.example.data.repository.SyncedSermons
import com.example.ui.viewmodel.InsertTarget
import com.example.ui.viewmodel.SermonViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class FakeSermonCloudGateway : SermonCloudGateway {
    val sermonsFlow = MutableStateFlow<List<CloudSermon>>(emptyList())
    private val securityFlow = MutableStateFlow<SecuritySettings?>(null)
    val workspaceFlow = MutableStateFlow<WorkspaceState?>(null)
    var refreshCallCount = 0

    override fun observeSermons(userId: String): Flow<List<CloudSermon>> = sermonsFlow

    override fun observeSermonsWithMetadata(userId: String): Flow<SyncedSermons> =
        MutableStateFlow(SyncedSermons(emptyList(), false)).let {
            kotlinx.coroutines.flow.flow {
                sermonsFlow.collect { emit(SyncedSermons(it, false)) }
            }
        }

    override suspend fun getSermonOnce(userId: String, sermonId: String): Result<CloudSermon?> =
        Result.success(sermonsFlow.value.firstOrNull { it.id == sermonId })

    override suspend fun getSermonCount(userId: String): Result<Int> =
        Result.success(sermonsFlow.value.size)

    override suspend fun createSermon(
        userId: String,
        sermon: CloudSermon,
        explicitId: String?
    ): Result<String> {
        val docId = explicitId ?: "sermon_${sermonsFlow.value.size + 1}"
        sermonsFlow.value = sermonsFlow.value + sermon.copy(id = docId)
        return Result.success(docId)
    }

    override suspend fun updateSermon(
        userId: String,
        sermonId: String,
        sermon: CloudSermon
    ): Result<Unit> {
        sermonsFlow.value = sermonsFlow.value.map {
            if (it.id == sermonId) sermon.copy(id = sermonId) else it
        }
        return Result.success(Unit)
    }

    override suspend fun deleteSermon(userId: String, sermonId: String): Result<Unit> {
        sermonsFlow.value = sermonsFlow.value.filterNot { it.id == sermonId }
        return Result.success(Unit)
    }

    override fun observeSecuritySettings(userId: String): Flow<SecuritySettings?> = securityFlow

    override suspend fun saveSecuritySettings(
        userId: String,
        lockEnabled: Boolean,
        passwordHash: String,
        passwordSalt: String,
        hint: String
    ): Result<Unit> {
        securityFlow.value = SecuritySettings(
            id = "security",
            userId = userId,
            lockEnabled = lockEnabled,
            passwordHash = passwordHash,
            passwordSalt = passwordSalt,
            hint = hint
        )
        return Result.success(Unit)
    }

    override fun observeWorkspaceState(userId: String): Flow<WorkspaceState?> = workspaceFlow

    override suspend fun saveWorkspaceState(userId: String, state: WorkspaceState): Result<Unit> {
        workspaceFlow.value = state.copy(id = "workspace")
        return Result.success(Unit)
    }

    override suspend fun refreshFromServer(userId: String): Result<Unit> {
        refreshCallCount++
        return Result.success(Unit)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SermonUndoRedoTest {

    private lateinit var viewModel: SermonViewModel
    private lateinit var fakeGateway: FakeSermonCloudGateway

    @Before
    fun setup() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val dao = AppDatabase.getDatabase(app).sermonDao()
        fakeGateway = FakeSermonCloudGateway()
        viewModel = SermonViewModel(
            cloudRepository = fakeGateway,
            localMigrationDao = dao,
            currentUserId = "test_user_uid",
            onTriggerAlert = {}
        )
    }

    @Test
    fun testInitialUndoRedoState() {
        assertFalse(viewModel.canUndo.value)
        assertFalse(viewModel.canRedo.value)
        assertEquals(0, viewModel.undoCount.value)
    }

    @Test
    fun testUndoAndRedoTextEdit() = runTest {
        val initialTitle = viewModel.activeSermon.value.title
        viewModel.updateTitle("Novo Título Inspirador")

        assertTrue(viewModel.canUndo.value)
        assertEquals("Novo Título Inspirador", viewModel.activeSermon.value.title)

        val undoResult = viewModel.undo()
        assertTrue(undoResult)
        assertEquals(initialTitle, viewModel.activeSermon.value.title)
        assertTrue(viewModel.canRedo.value)

        val redoResult = viewModel.redo()
        assertTrue(redoResult)
        assertEquals("Novo Título Inspirador", viewModel.activeSermon.value.title)
        assertTrue(viewModel.canUndo.value)
    }

    @Test
    fun testUndoAddAndRemoveTopic() = runTest {
        val initialTopicCount = viewModel.activeSermon.value.topics.size

        viewModel.addTopic(title = "Tópico de Teste", content = "Conteúdo relevante")
        assertEquals(initialTopicCount + 1, viewModel.activeSermon.value.topics.size)
        assertTrue(viewModel.canUndo.value)

        val undoResult = viewModel.undo()
        assertTrue(undoResult)
        assertEquals(initialTopicCount, viewModel.activeSermon.value.topics.size)
        assertTrue(viewModel.canRedo.value)

        val redoResult = viewModel.redo()
        assertTrue(redoResult)
        assertEquals(initialTopicCount + 1, viewModel.activeSermon.value.topics.size)
        assertEquals("Tópico de Teste", viewModel.activeSermon.value.topics.last().title)

        viewModel.removeTopic(viewModel.activeSermon.value.topics.size - 1)
        assertEquals(initialTopicCount, viewModel.activeSermon.value.topics.size)

        val undoRemoveResult = viewModel.undo()
        assertTrue(undoRemoveResult)
        assertEquals(initialTopicCount + 1, viewModel.activeSermon.value.topics.size)
        assertEquals("Tópico de Teste", viewModel.activeSermon.value.topics.last().title)
    }

    @Test
    fun testUndoInsertVerse() = runTest {
        val initialScripture = viewModel.activeSermon.value.scriptureText
        val verseToAdd = "Jo 3:16 - Porque Deus amou o mundo..."

        viewModel.insertVerse(verseToAdd, InsertTarget.SCRIPTURE_TEXT)
        assertTrue(viewModel.activeSermon.value.scriptureText.contains("Jo 3:16"))
        assertTrue(viewModel.canUndo.value)

        val undoResult = viewModel.undo()
        assertTrue(undoResult)
        assertEquals(initialScripture, viewModel.activeSermon.value.scriptureText)
        assertTrue(viewModel.canRedo.value)

        val redoResult = viewModel.redo()
        assertTrue(redoResult)
        assertTrue(viewModel.activeSermon.value.scriptureText.contains("Jo 3:16"))
    }

    @Test
    fun testSequentialMultipleUndos() = runTest {
        val originalTitle = viewModel.activeSermon.value.title
        val originalChurch = viewModel.activeSermon.value.church

        viewModel.updateTitle("Título Passo 1")
        viewModel.commitPendingSnapshot()

        viewModel.updateChurch("Igreja Batista Central")
        viewModel.commitPendingSnapshot()

        viewModel.addTopic(title = "Tópico Passo 3", content = "Texto")

        assertEquals("Título Passo 1", viewModel.activeSermon.value.title)
        assertEquals("Igreja Batista Central", viewModel.activeSermon.value.church)

        assertTrue(viewModel.undo())
        assertFalse(viewModel.activeSermon.value.topics.any { it.title == "Tópico Passo 3" })
        assertEquals("Igreja Batista Central", viewModel.activeSermon.value.church)

        assertTrue(viewModel.undo())
        assertEquals(originalChurch, viewModel.activeSermon.value.church)
        assertEquals("Título Passo 1", viewModel.activeSermon.value.title)

        assertTrue(viewModel.undo())
        assertEquals(originalTitle, viewModel.activeSermon.value.title)
    }

    @Test
    fun testRemoteWorkspaceAndSermonUpdatesSyncAutomatically() = runTest {
        val remoteSermon1 = CloudSermon(
            id = "sermon_pc_1",
            userId = "test_user_uid",
            title = "Sermão Editado no PC"
        )
        val remoteSermon2 = CloudSermon(
            id = "sermon_pc_2",
            userId = "test_user_uid",
            title = "Segundo Sermão Sincronizado"
        )
        fakeGateway.sermonsFlow.value = listOf(remoteSermon1, remoteSermon2)
        fakeGateway.workspaceFlow.value = WorkspaceState(
            id = "workspace",
            userId = "test_user_uid",
            activeSermonId = "sermon_pc_2",
            selectedNavIndex = 4,
            bibleTab = 1,
            bibleSelectedBookId = "joao",
            bibleSelectedChapter = 3,
            selectedPortalId = "rec_online",
            portalCurrentUrl = "https://reconline.simdif.com",
            timerMinutes = 45,
            deviceSessionId = "other_device_session"
        )

        // Allow main dispatcher coroutines in viewModelScope to process collected flows
        kotlinx.coroutines.delay(150)

        assertEquals(4, viewModel.workspaceState.value.selectedNavIndex)
        assertEquals("rec_online", viewModel.workspaceState.value.selectedPortalId)
        assertEquals("https://reconline.simdif.com", viewModel.workspaceState.value.portalCurrentUrl)
        assertEquals("joao", viewModel.workspaceState.value.bibleSelectedBookId)
        assertEquals(3, viewModel.workspaceState.value.bibleSelectedChapter)
        assertEquals(45, viewModel.timerState.value.initialMinutes)
        assertEquals("sermon_pc_2", viewModel.activeSermon.value.id)
        assertEquals("Segundo Sermão Sincronizado", viewModel.activeSermon.value.title)

        // Simulate live edit on that sermon from the other device
        fakeGateway.sermonsFlow.value = listOf(
            remoteSermon1,
            remoteSermon2.copy(title = "Segundo Sermão Atualizado Agora")
        )
        kotlinx.coroutines.delay(150)
        assertEquals("Segundo Sermão Atualizado Agora", viewModel.activeSermon.value.title)

        // Sync now refreshes from server
        viewModel.syncNow()
        kotlinx.coroutines.delay(100)
        assertTrue(fakeGateway.refreshCallCount >= 1)
    }
}

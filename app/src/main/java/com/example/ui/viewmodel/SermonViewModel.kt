package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SermonDao
import com.example.data.local.TopicConverter
import com.example.data.model.SermonEntity
import com.example.data.model.SermonTopic
import com.example.data.remote.CloudSermon
import com.example.data.remote.CloudSermonTopic
import com.example.data.remote.SecuritySettings
import com.example.data.remote.WorkspaceState
import com.example.data.repository.SermonCloudGateway
import com.example.data.repository.SyncedSermons
import com.example.util.SecurityPasswordHasher
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class InsertTarget(val label: String) {
    SCRIPTURE_TEXT("Texto Base"),
    INTRODUCTION("Introdução"),
    LAST_TOPIC("Novo Tópico"),
    CONCLUSION("Conclusão"),
    APPEAL("Apelo")
}

data class ActiveSermonState(
    val id: String = "",
    val title: String = "",
    val church: String = "",
    val date: String = "",
    val time: String = "",
    val location: String = "",
    val scriptureText: String = "",
    val introduction: String = "",
    val topics: List<SermonTopic> = listOf(
        SermonTopic(title = "I. O Fundamento Bíblico", content = ""),
        SermonTopic(title = "II. O Desenvolvimento Espiritual", content = ""),
        SermonTopic(title = "III. A Aplicação Prática", content = "")
    ),
    val conclusion: String = "",
    val appeal: String = "",
    val isSaved: Boolean = true,
    val lastSavedFormatted: String = ""
)

data class PulpitTimerState(
    val initialMinutes: Int = 35,
    val remainingSeconds: Int = 35 * 60,
    val isRunning: Boolean = false,
    val isExpired: Boolean = false,
    val overtimeSeconds: Int = 0,
    val alertCount: Int = 0,
    val maxAlerts: Int = 3
) {
    val formattedTime: String
        get() {
            return if (!isExpired) {
                val mins = remainingSeconds / 60
                val secs = remainingSeconds % 60
                String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
            } else {
                val mins = overtimeSeconds / 60
                val secs = overtimeSeconds % 60
                String.format(Locale.getDefault(), "+%02d:%02d", mins, secs)
            }
        }

    val progressFraction: Float
        get() {
            val total = initialMinutes * 60f
            if (total <= 0f) return 0f
            return (remainingSeconds / total).coerceIn(0f, 1f)
        }
}

class SermonViewModel(
    private val cloudRepository: SermonCloudGateway,
    private val localMigrationDao: SermonDao,
    private val currentUserId: String,
    private val onTriggerAlert: () -> Unit
) : ViewModel() {

    private val sessionId: String = UUID.randomUUID().toString()

    private val syncedSermonsState: StateFlow<UiState<SyncedSermons>> = cloudRepository
        .observeSermonsWithMetadata(currentUserId)
        .map<SyncedSermons, UiState<SyncedSermons>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing sermons", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Falha ao sincronizar sermões."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val sermonsUiState: StateFlow<UiState<List<CloudSermon>>> = syncedSermonsState
        .map { state ->
            when (state) {
                is UiState.Loading -> UiState.Loading
                is UiState.Success -> UiState.Success(state.data.sermons)
                is UiState.Error -> UiState.Error(state.message)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val allSermons: StateFlow<List<CloudSermon>> = syncedSermonsState
        .map { state ->
            when (state) {
                is UiState.Success -> state.data.sermons
                else -> emptyList()
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val isCloudPendingWrites: StateFlow<Boolean> = syncedSermonsState
        .map { state ->
            when (state) {
                is UiState.Success -> state.data.hasPendingWrites
                else -> false
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = false
        )

    val securitySettings: StateFlow<SecuritySettings?> = cloudRepository
        .observeSecuritySettings(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing security settings", firestoreError ?: error)
            emit(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = null
        )

    private val _workspaceState = MutableStateFlow(
        WorkspaceState(
            userId = currentUserId,
            deviceSessionId = sessionId
        )
    )
    val workspaceState: StateFlow<WorkspaceState> = _workspaceState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _activeSermon = MutableStateFlow(ActiveSermonState())
    val activeSermon: StateFlow<ActiveSermonState> = _activeSermon.asStateFlow()

    private val _syncError = MutableStateFlow<String?>(null)
    val syncError: StateFlow<String?> = _syncError.asStateFlow()

    private var autoSaveJob: Job? = null
    private var workspaceSaveJob: Job? = null
    private val saveMutex = Mutex()
    private val workspaceMutex = Mutex()
    private var hasAppliedInitialWorkspace = false

    // Undo / Redo History
    private val undoStacks = mutableMapOf<String, ArrayDeque<ActiveSermonState>>()
    private val redoStacks = mutableMapOf<String, ArrayDeque<ActiveSermonState>>()
    private val maxHistorySize = 60

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    private val _undoCount = MutableStateFlow(0)
    val undoCount: StateFlow<Int> = _undoCount.asStateFlow()

    private var pendingBaseState: ActiveSermonState? = null
    private var currentEditingFieldKey: String? = null
    private var historyDebounceJob: Job? = null

    // Pulpit Timer State
    private val _timerState = MutableStateFlow(PulpitTimerState())
    val timerState: StateFlow<PulpitTimerState> = _timerState.asStateFlow()
    private var timerJob: Job? = null

    init {
        initializeCloudData()
        observeWorkspaceSync()
        observeActiveSelection()
    }

    private fun initializeCloudData() {
        viewModelScope.launch {
            val countResult = cloudRepository.getSermonCount(currentUserId)
            val cloudCount = countResult.getOrNull() ?: return@launch
            if (cloudCount == 0) {
                val localSermons = try {
                    localMigrationDao.getAllSermonsOnce()
                } catch (_: Exception) {
                    emptyList()
                }
                if (localSermons.isNotEmpty()) {
                    localSermons.forEach { local ->
                        val domainTopics = TopicConverter.jsonToTopics(local.topicsJson)
                        val cloud = CloudSermon(
                            userId = currentUserId,
                            title = local.title,
                            church = local.church,
                            date = local.date,
                            time = local.time,
                            location = local.location,
                            scriptureText = local.scriptureText,
                            introduction = local.introduction,
                            topics = domainTopics.map {
                                CloudSermonTopic(id = it.id, title = it.title, content = it.content)
                            },
                            conclusion = local.conclusion,
                            appeal = local.appeal
                        )
                        cloudRepository.createSermon(currentUserId, cloud)
                    }
                } else {
                    val sample = CloudSermon(
                        userId = currentUserId,
                        title = "A Excelência e o Poder da Palavra de Deus",
                        church = "Igreja Evangélica Assembleia de Deus",
                        date = getCurrentDateString(),
                        time = "19:00",
                        location = "Templo Central",
                        scriptureText = "2 Timóteo 4:1-5",
                        introduction = "O apóstolo Paulo, no crepúsculo de sua jornada terrena, deixa seu testamento pastoral a Timóteo. Em tempos difíceis e desafiadores, a única âncora inabalável da igreja é a pregação fiel, pura e autoritativa da Palavra de Deus.",
                        topics = listOf(
                            CloudSermonTopic(
                                id = UUID.randomUUID().toString(),
                                title = "I. O Mandamento Solene do Pregador (v. 1-2)",
                                content = "Pregue a palavra a tempo e fora de tempo. A proclamação não depende das preferências humanas ou modismos culturais, mas do temor do Senhor e da autoridade divina."
                            ),
                            CloudSermonTopic(
                                id = UUID.randomUUID().toString(),
                                title = "II. A Resposta Contra as Falsas Doutrinas (v. 3-4)",
                                content = "Haverá tempo em que não suportarão a sã doutrina. O remédio bíblico nunca é a complacência, mas a exposição clara da Verdade que liberta e santifica."
                            ),
                            CloudSermonTopic(
                                id = UUID.randomUUID().toString(),
                                title = "III. O Cumprimento Integral do Ministério (v. 5)",
                                content = "Sê sóbrio em tudo, suporta as aflições, faze a obra de um evangelista, cumpre cabalmente o teu ministério. A fidelidade é a coroa do servo de Cristo."
                            )
                        ),
                        conclusion = "A Palavra de Deus é viva, eficaz e suficiente. Ela não volta vazia. Que o nosso coração permaneça firmado nesta verdade eterna até o dia de Cristo.",
                        appeal = "Você que hoje ouve a voz do Senhor: entregue seus caminhos a Cristo. Renove hoje o seu compromisso com a Verdade e receba a graça restauradora do Evangelho."
                    )
                    val res = cloudRepository.createSermon(currentUserId, sample)
                    res.onSuccess { newId ->
                        loadSermonInternal(newId, syncToWorkspace = true)
                    }
                }
            }
        }
    }

    private fun observeWorkspaceSync() {
        viewModelScope.launch {
            cloudRepository.observeWorkspaceState(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing workspace state", firestoreError ?: error)
                    emit(null)
                }
                .collect { remote ->
                    if (remote == null) {
                        hasAppliedInitialWorkspace = true
                        return@collect
                    }
                    val isRemoteFromOtherSession = !hasAppliedInitialWorkspace || remote.deviceSessionId != sessionId
                    if (isRemoteFromOtherSession && workspaceSaveJob?.isActive != true) {
                        hasAppliedInitialWorkspace = true
                        _workspaceState.value = remote.copy(
                            userId = currentUserId,
                            selectedNavIndex = remote.selectedNavIndex.coerceIn(0, 5),
                            bibleTab = remote.bibleTab.coerceIn(0, 3),
                            bibleSelectedChapter = remote.bibleSelectedChapter.coerceIn(0, 200),
                            timerMinutes = remote.timerMinutes.coerceIn(1, 180)
                        )
                        // Sync timer preset across devices when timer is idle
                        val targetMinutes = remote.timerMinutes.coerceIn(1, 180)
                        val curTimer = _timerState.value
                        if (!curTimer.isRunning && !curTimer.isExpired && curTimer.initialMinutes != targetMinutes) {
                            _timerState.value = PulpitTimerState(
                                initialMinutes = targetMinutes,
                                remainingSeconds = targetMinutes * 60,
                                isRunning = false,
                                isExpired = false,
                                overtimeSeconds = 0,
                                alertCount = 0
                            )
                        }
                        // Switch active sermon automatically if changed on another device
                        val current = _activeSermon.value
                        if (remote.activeSermonId.isNotBlank() &&
                            remote.activeSermonId != current.id &&
                            current.isSaved &&
                            autoSaveJob?.isActive != true
                        ) {
                            loadSermonInternal(remote.activeSermonId, syncToWorkspace = false)
                        }
                    } else {
                        hasAppliedInitialWorkspace = true
                    }
                }
        }
    }

    private fun observeActiveSelection() {
        viewModelScope.launch {
            allSermons.collect { list ->
                if (list.isEmpty()) return@collect
                val current = _activeSermon.value
                if (current.id.isBlank()) {
                    val preferredId = _workspaceState.value.activeSermonId
                    val preferred = list.firstOrNull { it.id == preferredId } ?: list.first()
                    loadSermonFromCloud(preferred)
                } else {
                    val matching = list.firstOrNull { it.id == current.id }
                    if (matching != null && current.isSaved && autoSaveJob?.isActive != true && !saveMutex.isLocked) {
                        val remoteState = cloudToActiveState(matching)
                        if (hasContentDiff(current, remoteState)) {
                            _activeSermon.value = remoteState
                            updateUndoRedoStatus()
                        } else if (current.lastSavedFormatted != remoteState.lastSavedFormatted &&
                            remoteState.lastSavedFormatted.isNotBlank()
                        ) {
                            _activeSermon.value = current.copy(lastSavedFormatted = remoteState.lastSavedFormatted)
                        }
                    }
                }
            }
        }
    }

    private fun updateLocalWorkspace(
        immediate: Boolean = false,
        transform: (WorkspaceState) -> WorkspaceState
    ) {
        val updated = transform(_workspaceState.value).copy(
            userId = currentUserId,
            deviceSessionId = sessionId
        )
        if (updated == _workspaceState.value && workspaceSaveJob?.isActive == true) {
            return
        }
        _workspaceState.value = updated
        workspaceSaveJob?.cancel()
        workspaceSaveJob = viewModelScope.launch {
            delay(if (immediate) 80L else 350L)
            persistWorkspaceStateNow(updated)
        }
    }

    private suspend fun persistWorkspaceStateNow(state: WorkspaceState) {
        workspaceMutex.withLock {
            cloudRepository.saveWorkspaceState(currentUserId, state)
                .onFailure { err ->
                    Log.w(TAG, "Failed to sync workspace state", err)
                }
        }
    }

    fun updateSelectedNavIndex(index: Int) {
        val clamped = index.coerceIn(0, 5)
        if (_workspaceState.value.selectedNavIndex == clamped) return
        updateLocalWorkspace(immediate = true) { it.copy(selectedNavIndex = clamped) }
    }

    fun updateBibleTab(tab: Int) {
        val clamped = tab.coerceIn(0, 3)
        if (_workspaceState.value.bibleTab == clamped) return
        updateLocalWorkspace(immediate = true) { it.copy(bibleTab = clamped) }
    }

    fun updateBibleSearchQuery(query: String) {
        if (_workspaceState.value.bibleSearchQuery == query) return
        updateLocalWorkspace(immediate = false) { it.copy(bibleSearchQuery = query.take(200)) }
    }

    fun updateBibleSelectedTheme(theme: String) {
        if (_workspaceState.value.bibleSelectedTheme == theme) return
        updateLocalWorkspace(immediate = true) { it.copy(bibleSelectedTheme = theme.take(80)) }
    }

    fun updateBibleBookChapter(bookId: String, chapter: Int) {
        val safeBook = bookId.take(40)
        val safeChap = chapter.coerceIn(0, 200)
        val current = _workspaceState.value
        if (current.bibleSelectedBookId == safeBook && current.bibleSelectedChapter == safeChap) return
        updateLocalWorkspace(immediate = true) {
            it.copy(bibleSelectedBookId = safeBook, bibleSelectedChapter = safeChap)
        }
    }

    fun updatePortalSelection(portalId: String, url: String) {
        val safePortal = portalId.take(64)
        val safeUrl = url.take(500)
        val current = _workspaceState.value
        if (current.selectedPortalId == safePortal && current.portalCurrentUrl == safeUrl) return
        updateLocalWorkspace(immediate = true) {
            it.copy(selectedPortalId = safePortal, portalCurrentUrl = safeUrl)
        }
    }

    fun flushPendingChanges() {
        commitPendingSnapshot()
        val hasUnsavedSermon = !_activeSermon.value.isSaved || autoSaveJob?.isActive == true
        if (hasUnsavedSermon) {
            autoSaveJob?.cancel()
            saveCurrentSermonImmediately()
        }
        if (workspaceSaveJob?.isActive == true) {
            workspaceSaveJob?.cancel()
            val snapshot = _workspaceState.value
            viewModelScope.launch {
                persistWorkspaceStateNow(snapshot)
            }
        }
    }

    fun syncNow() {
        flushPendingChanges()
        viewModelScope.launch {
            if (_isRefreshing.value) return@launch
            _isRefreshing.value = true
            cloudRepository.refreshFromServer(currentUserId)
                .onSuccess {
                    _syncError.value = null
                }
                .onFailure { err ->
                    // Do not spam error if merely offline; real permission/network issues are still surfaced gently
                    Log.w(TAG, "Server refresh warning", err)
                }
            _isRefreshing.value = false
        }
    }

    fun clearSyncError() {
        _syncError.value = null
    }

    private fun getCurrentDateString(): String {
        return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
    }

    private fun getCurrentTimeString(): String {
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }

    fun createNewSermon() {
        commitPendingSnapshot()
        val newSermon = ActiveSermonState(
            id = "",
            title = "Novo Esboço de Sermão",
            church = _activeSermon.value.church,
            date = getCurrentDateString(),
            time = getCurrentTimeString(),
            location = _activeSermon.value.location,
            scriptureText = "",
            introduction = "",
            topics = listOf(
                SermonTopic(title = "I. Primeiro Ponto", content = ""),
                SermonTopic(title = "II. Segundo Ponto", content = ""),
                SermonTopic(title = "III. Terceiro Ponto", content = "")
            ),
            conclusion = "",
            appeal = "",
            isSaved = false
        )
        _activeSermon.value = newSermon
        updateUndoRedoStatus()
        saveCurrentSermonImmediately()
    }

    fun loadSermon(id: String) {
        loadSermonInternal(id, syncToWorkspace = true)
    }

    private fun loadSermonInternal(id: String, syncToWorkspace: Boolean) {
        if (id.isBlank()) return
        commitPendingSnapshot()
        viewModelScope.launch {
            val localMatch = allSermons.value.firstOrNull { it.id == id }
            if (localMatch != null) {
                loadSermonFromCloud(localMatch)
                if (syncToWorkspace) {
                    updateLocalWorkspace(immediate = true) { it.copy(activeSermonId = localMatch.id) }
                }
            } else {
                val res = cloudRepository.getSermonOnce(currentUserId, id)
                res.onSuccess { fetched ->
                    if (fetched != null) {
                        loadSermonFromCloud(fetched)
                        if (syncToWorkspace) {
                            updateLocalWorkspace(immediate = true) { it.copy(activeSermonId = fetched.id) }
                        }
                    }
                }.onFailure { err ->
                    _syncError.value = err.localizedMessage ?: "Erro ao carregar sermão."
                }
            }
        }
    }

    private fun cloudToActiveState(cloud: CloudSermon): ActiveSermonState {
        val domainTopics = cloud.domainTopics()
        return ActiveSermonState(
            id = cloud.id,
            title = cloud.title,
            church = cloud.church,
            date = cloud.date,
            time = cloud.time,
            location = cloud.location,
            scriptureText = cloud.scriptureText,
            introduction = cloud.introduction,
            topics = if (domainTopics.isNotEmpty()) domainTopics else listOf(SermonTopic(title = "I. Introdução ao Ponto", content = "")),
            conclusion = cloud.conclusion,
            appeal = cloud.appeal,
            isSaved = true,
            lastSavedFormatted = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(cloud.updatedAtMillis()))
        )
    }

    private fun loadSermonFromCloud(cloud: CloudSermon) {
        pendingBaseState = null
        currentEditingFieldKey = null
        _activeSermon.value = cloudToActiveState(cloud)
        updateUndoRedoStatus()
    }

    // ==========================================
    // UNDO & REDO ENGINE
    // ==========================================

    private fun currentSermonKey(): String = _activeSermon.value.id

    private fun hasContentDiff(a: ActiveSermonState, b: ActiveSermonState): Boolean {
        return a.title != b.title ||
            a.church != b.church ||
            a.date != b.date ||
            a.time != b.time ||
            a.location != b.location ||
            a.scriptureText != b.scriptureText ||
            a.introduction != b.introduction ||
            a.topics != b.topics ||
            a.conclusion != b.conclusion ||
            a.appeal != b.appeal
    }

    private fun pushToUndoStack(state: ActiveSermonState, clearRedo: Boolean = true) {
        val key = currentSermonKey()
        val stack = undoStacks.getOrPut(key) { ArrayDeque() }
        if (stack.isNotEmpty() && !hasContentDiff(stack.last(), state)) {
            return
        }
        if (stack.size >= maxHistorySize) {
            stack.removeFirst()
        }
        stack.addLast(state)
        if (clearRedo) {
            redoStacks[key]?.clear()
        }
        updateUndoRedoStatus()
    }

    private fun pushToRedoStack(state: ActiveSermonState) {
        val key = currentSermonKey()
        val stack = redoStacks.getOrPut(key) { ArrayDeque() }
        if (stack.isNotEmpty() && !hasContentDiff(stack.last(), state)) {
            return
        }
        if (stack.size >= maxHistorySize) {
            stack.removeFirst()
        }
        stack.addLast(state)
        updateUndoRedoStatus()
    }

    fun updateUndoRedoStatus() {
        val key = currentSermonKey()
        val undoStack = undoStacks[key]
        val redoStack = redoStacks[key]
        val hasPending = pendingBaseState != null && hasContentDiff(pendingBaseState!!, _activeSermon.value)
        val uCount = (undoStack?.size ?: 0) + (if (hasPending) 1 else 0)
        _canUndo.value = uCount > 0
        _undoCount.value = uCount
        _canRedo.value = (redoStack?.isNotEmpty() == true)
    }

    fun commitPendingSnapshot() {
        historyDebounceJob?.cancel()
        val base = pendingBaseState ?: return
        pendingBaseState = null
        currentEditingFieldKey = null
        if (hasContentDiff(base, _activeSermon.value)) {
            pushToUndoStack(base, clearRedo = true)
        } else {
            updateUndoRedoStatus()
        }
    }

    private fun recordTextChange(fieldKey: String) {
        if (currentEditingFieldKey != null && currentEditingFieldKey != fieldKey) {
            commitPendingSnapshot()
        }
        currentEditingFieldKey = fieldKey
        if (pendingBaseState == null) {
            pendingBaseState = _activeSermon.value
        }
        historyDebounceJob?.cancel()
        historyDebounceJob = viewModelScope.launch {
            delay(750)
            commitPendingSnapshot()
        }
        updateUndoRedoStatus()
    }

    private fun recordDiscreteAction() {
        commitPendingSnapshot()
        pushToUndoStack(_activeSermon.value, clearRedo = true)
    }

    private fun migrateHistory(fromKey: String, toKey: String) {
        if (fromKey == toKey) return
        undoStacks.remove(fromKey)?.let { oldStack ->
            val target = undoStacks.getOrPut(toKey) { ArrayDeque() }
            target.addAll(0, oldStack)
        }
        redoStacks.remove(fromKey)?.let { oldStack ->
            val target = redoStacks.getOrPut(toKey) { ArrayDeque() }
            target.addAll(0, oldStack)
        }
    }

    private fun applyRestoredState(state: ActiveSermonState) {
        autoSaveJob?.cancel()
        _activeSermon.value = state.copy(
            id = _activeSermon.value.id,
            isSaved = false
        )
        scheduleAutoSave()
        updateUndoRedoStatus()
    }

    fun undo(): Boolean {
        if (pendingBaseState != null) {
            val base = pendingBaseState!!
            pendingBaseState = null
            currentEditingFieldKey = null
            historyDebounceJob?.cancel()

            if (hasContentDiff(base, _activeSermon.value)) {
                pushToRedoStack(_activeSermon.value)
                applyRestoredState(base)
                return true
            }
        }

        val key = currentSermonKey()
        val stack = undoStacks[key]
        if (stack == null || stack.isEmpty()) {
            updateUndoRedoStatus()
            return false
        }

        val previous = stack.removeLast()
        pushToRedoStack(_activeSermon.value)
        applyRestoredState(previous)
        return true
    }

    fun redo(): Boolean {
        commitPendingSnapshot()
        val key = currentSermonKey()
        val stack = redoStacks[key]
        if (stack == null || stack.isEmpty()) {
            updateUndoRedoStatus()
            return false
        }

        val next = stack.removeLast()
        pushToUndoStack(_activeSermon.value, clearRedo = false)
        applyRestoredState(next)
        return true
    }

    fun updateTitle(value: String) {
        recordTextChange("title")
        _activeSermon.value = _activeSermon.value.copy(title = value, isSaved = false)
        updateUndoRedoStatus()
        scheduleAutoSave()
    }

    fun updateChurch(value: String) {
        recordTextChange("church")
        _activeSermon.value = _activeSermon.value.copy(church = value, isSaved = false)
        updateUndoRedoStatus()
        scheduleAutoSave()
    }

    fun updateDate(value: String) {
        recordTextChange("date")
        _activeSermon.value = _activeSermon.value.copy(date = value, isSaved = false)
        updateUndoRedoStatus()
        scheduleAutoSave()
    }

    fun updateTime(value: String) {
        recordTextChange("time")
        _activeSermon.value = _activeSermon.value.copy(time = value, isSaved = false)
        updateUndoRedoStatus()
        scheduleAutoSave()
    }

    fun updateLocation(value: String) {
        recordTextChange("location")
        _activeSermon.value = _activeSermon.value.copy(location = value, isSaved = false)
        updateUndoRedoStatus()
        scheduleAutoSave()
    }

    fun updateScriptureText(value: String) {
        recordTextChange("scriptureText")
        _activeSermon.value = _activeSermon.value.copy(scriptureText = value, isSaved = false)
        updateUndoRedoStatus()
        scheduleAutoSave()
    }

    fun updateIntroduction(value: String) {
        recordTextChange("introduction")
        _activeSermon.value = _activeSermon.value.copy(introduction = value, isSaved = false)
        updateUndoRedoStatus()
        scheduleAutoSave()
    }

    fun addTopic(title: String = "", content: String = "") {
        recordDiscreteAction()
        val currentList = _activeSermon.value.topics.toMutableList()
        val romanNumerals = listOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X")
        val nextNumber = if (currentList.size < romanNumerals.size) "${romanNumerals[currentList.size]}." else "${currentList.size + 1}."
        val defaultTitle = if (title.isBlank()) "$nextNumber Novo Tópico" else title
        currentList.add(SermonTopic(id = UUID.randomUUID().toString(), title = defaultTitle, content = content))
        _activeSermon.value = _activeSermon.value.copy(topics = currentList, isSaved = false)
        updateUndoRedoStatus()
        scheduleAutoSave()
    }

    fun updateTopicTitle(index: Int, newTitle: String) {
        recordTextChange("topic_${index}_title")
        val currentList = _activeSermon.value.topics.toMutableList()
        if (index in currentList.indices) {
            currentList[index] = currentList[index].copy(title = newTitle)
            _activeSermon.value = _activeSermon.value.copy(topics = currentList, isSaved = false)
            updateUndoRedoStatus()
            scheduleAutoSave()
        }
    }

    fun updateTopicContent(index: Int, newContent: String) {
        recordTextChange("topic_${index}_content")
        val currentList = _activeSermon.value.topics.toMutableList()
        if (index in currentList.indices) {
            currentList[index] = currentList[index].copy(content = newContent)
            _activeSermon.value = _activeSermon.value.copy(topics = currentList, isSaved = false)
            updateUndoRedoStatus()
            scheduleAutoSave()
        }
    }

    fun removeTopic(index: Int) {
        recordDiscreteAction()
        val currentList = _activeSermon.value.topics.toMutableList()
        if (index in currentList.indices) {
            currentList.removeAt(index)
            _activeSermon.value = _activeSermon.value.copy(topics = currentList, isSaved = false)
            updateUndoRedoStatus()
            scheduleAutoSave()
        }
    }

    fun updateConclusion(value: String) {
        recordTextChange("conclusion")
        _activeSermon.value = _activeSermon.value.copy(conclusion = value, isSaved = false)
        updateUndoRedoStatus()
        scheduleAutoSave()
    }

    fun updateAppeal(value: String) {
        recordTextChange("appeal")
        _activeSermon.value = _activeSermon.value.copy(appeal = value, isSaved = false)
        updateUndoRedoStatus()
        scheduleAutoSave()
    }

    fun insertVerse(verseFormatted: String, target: InsertTarget) {
        recordDiscreteAction()
        when (target) {
            InsertTarget.SCRIPTURE_TEXT -> {
                val current = _activeSermon.value.scriptureText
                val updated = if (current.isBlank()) verseFormatted else "$current; $verseFormatted"
                _activeSermon.value = _activeSermon.value.copy(scriptureText = updated, isSaved = false)
            }
            InsertTarget.INTRODUCTION -> {
                val current = _activeSermon.value.introduction
                val updated = if (current.isBlank()) verseFormatted else "$current\n\n$verseFormatted"
                _activeSermon.value = _activeSermon.value.copy(introduction = updated, isSaved = false)
            }
            InsertTarget.LAST_TOPIC -> {
                val currentList = _activeSermon.value.topics.toMutableList()
                if (currentList.isNotEmpty()) {
                    val lastIdx = currentList.size - 1
                    val prevContent = currentList[lastIdx].content
                    val updated = if (prevContent.isBlank()) verseFormatted else "$prevContent\n$verseFormatted"
                    currentList[lastIdx] = currentList[lastIdx].copy(content = updated)
                    _activeSermon.value = _activeSermon.value.copy(topics = currentList, isSaved = false)
                } else {
                    currentList.add(SermonTopic(id = UUID.randomUUID().toString(), title = "I. Versículo Bíblico", content = verseFormatted))
                    _activeSermon.value = _activeSermon.value.copy(topics = currentList, isSaved = false)
                }
            }
            InsertTarget.CONCLUSION -> {
                val current = _activeSermon.value.conclusion
                val updated = if (current.isBlank()) verseFormatted else "$current\n\n$verseFormatted"
                _activeSermon.value = _activeSermon.value.copy(conclusion = updated, isSaved = false)
            }
            InsertTarget.APPEAL -> {
                val current = _activeSermon.value.appeal
                val updated = if (current.isBlank()) verseFormatted else "$current\n\n$verseFormatted"
                _activeSermon.value = _activeSermon.value.copy(appeal = updated, isSaved = false)
            }
        }
        updateUndoRedoStatus()
        scheduleAutoSave()
    }

    private fun scheduleAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(500)
            saveCurrentSermonImmediately()
        }
    }

    fun saveCurrentSermonImmediately() {
        viewModelScope.launch {
            saveMutex.withLock {
                val state = _activeSermon.value
                val cloudPayload = CloudSermon(
                    id = state.id,
                    userId = currentUserId,
                    title = state.title,
                    church = state.church,
                    date = state.date,
                    time = state.time,
                    location = state.location,
                    scriptureText = state.scriptureText,
                    introduction = state.introduction,
                    topics = state.topics.map {
                        CloudSermonTopic(id = it.id, title = it.title, content = it.content)
                    },
                    conclusion = state.conclusion,
                    appeal = state.appeal
                )
                if (state.id.isBlank()) {
                    val createResult = cloudRepository.createSermon(currentUserId, cloudPayload)
                    createResult.onSuccess { newId ->
                        migrateHistory("", newId)
                        val timeStr = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                        val snapshotAfterSave = _activeSermon.value
                        val unchangedWhileSaving = !hasContentDiff(state, snapshotAfterSave)
                        _activeSermon.value = snapshotAfterSave.copy(
                            id = newId,
                            isSaved = unchangedWhileSaving,
                            lastSavedFormatted = timeStr
                        )
                        updateLocalWorkspace(immediate = true) { it.copy(activeSermonId = newId) }
                        _syncError.value = null
                    }.onFailure { err ->
                        _syncError.value = err.localizedMessage ?: "Falha ao criar sermão na nuvem."
                    }
                } else {
                    val updateResult = cloudRepository.updateSermon(currentUserId, state.id, cloudPayload)
                    updateResult.onSuccess {
                        val timeStr = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                        val snapshotAfterSave = _activeSermon.value
                        val unchangedWhileSaving = !hasContentDiff(state, snapshotAfterSave)
                        _activeSermon.value = snapshotAfterSave.copy(
                            isSaved = unchangedWhileSaving,
                            lastSavedFormatted = timeStr
                        )
                        if (_workspaceState.value.activeSermonId != state.id) {
                            updateLocalWorkspace(immediate = true) { it.copy(activeSermonId = state.id) }
                        }
                        _syncError.value = null
                    }.onFailure { err ->
                        _syncError.value = err.localizedMessage ?: "Falha ao sincronizar alterações."
                    }
                }
                updateUndoRedoStatus()
            }
        }
    }

    fun duplicateSermon(sermon: CloudSermon) {
        commitPendingSnapshot()
        viewModelScope.launch {
            val duplicated = sermon.copy(
                id = "",
                userId = currentUserId,
                title = "${sermon.title} (Cópia)",
                date = getCurrentDateString()
            )
            cloudRepository.createSermon(currentUserId, duplicated)
                .onSuccess { newId ->
                    loadSermonInternal(newId, syncToWorkspace = true)
                }
                .onFailure { err ->
                    _syncError.value = err.localizedMessage ?: "Falha ao duplicar sermão."
                }
        }
    }

    fun deleteSermon(id: String) {
        if (id.isBlank()) return
        commitPendingSnapshot()
        undoStacks.remove(id)
        redoStacks.remove(id)
        viewModelScope.launch {
            cloudRepository.deleteSermon(currentUserId, id)
                .onSuccess {
                    if (_activeSermon.value.id == id) {
                        val remaining = allSermons.value.firstOrNull { it.id != id }
                        if (remaining != null) {
                            loadSermonFromCloud(remaining)
                            updateLocalWorkspace(immediate = true) { it.copy(activeSermonId = remaining.id) }
                        } else {
                            createNewSermon()
                        }
                    }
                    updateUndoRedoStatus()
                }
                .onFailure { err ->
                    _syncError.value = err.localizedMessage ?: "Falha ao excluir sermão."
                }
        }
    }

    fun getCurrentSermonEntity(): SermonEntity {
        val state = _activeSermon.value
        return SermonEntity(
            id = state.id.hashCode().toLong(),
            title = state.title,
            church = state.church,
            date = state.date,
            time = state.time,
            location = state.location,
            scriptureText = state.scriptureText,
            introduction = state.introduction,
            topicsJson = TopicConverter.topicsToJson(state.topics),
            conclusion = state.conclusion,
            appeal = state.appeal,
            updatedAt = System.currentTimeMillis()
        )
    }

    // ==========================================
    // CLOUD SECURITY PASSWORD SETTINGS
    // ==========================================

    fun saveSecurityPassword(
        password: String,
        hint: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val salt = SecurityPasswordHasher.generateSalt()
            val hash = SecurityPasswordHasher.hashPassword(password, salt)
            val result = cloudRepository.saveSecuritySettings(
                userId = currentUserId,
                lockEnabled = true,
                passwordHash = hash,
                passwordSalt = salt,
                hint = hint
            )
            onResult(result)
        }
    }

    fun disableSecurityPassword(onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val result = cloudRepository.saveSecuritySettings(
                userId = currentUserId,
                lockEnabled = false,
                passwordHash = "",
                passwordSalt = "",
                hint = ""
            )
            onResult(result)
        }
    }

    // ==========================================
    // PULPIT TIMER METHODS
    // ==========================================

    fun setTimerMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(1, 180)
        timerJob?.cancel()
        _timerState.value = PulpitTimerState(
            initialMinutes = clamped,
            remainingSeconds = clamped * 60,
            isRunning = false,
            isExpired = false,
            overtimeSeconds = 0,
            alertCount = 0
        )
        updateLocalWorkspace(immediate = true) { it.copy(timerMinutes = clamped) }
    }

    fun adjustTimerMinutes(deltaMinutes: Int) {
        val current = _timerState.value
        val newInitial = (current.initialMinutes + deltaMinutes).coerceIn(1, 180)
        if (!current.isRunning && !current.isExpired) {
            setTimerMinutes(newInitial)
        } else {
            val newRemaining = (current.remainingSeconds + deltaMinutes * 60).coerceAtLeast(0)
            _timerState.value = current.copy(
                initialMinutes = newInitial,
                remainingSeconds = newRemaining,
                isExpired = newRemaining == 0
            )
            updateLocalWorkspace(immediate = true) { it.copy(timerMinutes = newInitial) }
        }
    }

    fun toggleTimer() {
        if (_timerState.value.isRunning) {
            pauseTimer()
        } else {
            startTimer()
        }
    }

    fun startTimer() {
        if (_timerState.value.isRunning) return
        _timerState.value = _timerState.value.copy(isRunning = true)
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_timerState.value.isRunning) {
                delay(1000)
                val current = _timerState.value
                if (!current.isExpired) {
                    val nextRemaining = current.remainingSeconds - 1
                    if (nextRemaining <= 0) {
                        _timerState.value = current.copy(
                            remainingSeconds = 0,
                            isExpired = true,
                            overtimeSeconds = 0,
                            alertCount = 1
                        )
                        onTriggerAlert()
                    } else {
                        _timerState.value = current.copy(remainingSeconds = nextRemaining)
                    }
                } else {
                    val nextOvertime = current.overtimeSeconds + 1
                    var newAlertCount = current.alertCount

                    if (nextOvertime == 60 && current.alertCount < 2) {
                        newAlertCount = 2
                        onTriggerAlert()
                    } else if (nextOvertime == 120 && current.alertCount < 3) {
                        newAlertCount = 3
                        onTriggerAlert()
                    }

                    _timerState.value = current.copy(
                        overtimeSeconds = nextOvertime,
                        alertCount = newAlertCount
                    )
                }
            }
        }
    }

    fun pauseTimer() {
        _timerState.value = _timerState.value.copy(isRunning = false)
        timerJob?.cancel()
    }

    fun resetTimer() {
        timerJob?.cancel()
        val initial = _timerState.value.initialMinutes
        _timerState.value = PulpitTimerState(
            initialMinutes = initial,
            remainingSeconds = initial * 60,
            isRunning = false,
            isExpired = false,
            overtimeSeconds = 0,
            alertCount = 0
        )
    }

    fun stopAlerts() {
        val current = _timerState.value
        _timerState.value = current.copy(alertCount = 3)
    }

    fun testAlert() {
        onTriggerAlert()
    }

    private companion object {
        const val TAG = "SermonVM"
    }
}

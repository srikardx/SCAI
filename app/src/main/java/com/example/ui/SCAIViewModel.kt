package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SCAIPresetTask(
    val id: String,
    val title: String,
    val subtitle: String,
    val statusText: String,
    val stepsText: String,
    val timeText: String,
    val iconEmoji: String,
    val iconBgColorHex: String,
    val command: String,
    val customSteps: List<ScaiStep>? = null
)

class SCAIViewModel(
    application: Application,
    private val repository: SCAIRepository
) : AndroidViewModel(application) {

    // Dynamic preset tasks list state
    private val _presetTasks = MutableStateFlow<List<SCAIPresetTask>>(
        listOf(
            SCAIPresetTask("1", "Book flight to Singapore", "Opened IndiGo app, searched SIN rout...", "Done", "7/7 steps", "12 min ago", "✈️", "FFB388FF", "Book flight to Singapore"),
            SCAIPresetTask("2", "Order dinner from Swiggy", "Favorite restaurant selected, usual orde...", "Awaiting", "4/5 steps", "2 min ago", "🍔", "FFFF9100", "Order dinner from Swiggy"),
            SCAIPresetTask("3", "Send project report to Rahul", "Composed email, attached Q3_Report.p...", "Awaiting", "3/5 steps", "8 min ago", "📧", "FF2196F3", "Send project report to Rahul"),
            SCAIPresetTask("4", "Set morning alarm for 6 AM", "Clock app opened, alarm created and con...", "Done", "3/3 steps", "1 hr ago", "⏰", "FF00E676", "Set morning alarm for 6 AM")
        )
    )
    val presetTasks: StateFlow<List<SCAIPresetTask>> = _presetTasks.asStateFlow()

    // Dynamic custom task builder states
    private val _customTaskName = MutableStateFlow("")
    val customTaskName: StateFlow<String> = _customTaskName.asStateFlow()

    private val _customTaskCommand = MutableStateFlow("")
    val customTaskCommand: StateFlow<String> = _customTaskCommand.asStateFlow()

    private val _customTaskIconEmoji = MutableStateFlow("🤖")
    val customTaskIconEmoji: StateFlow<String> = _customTaskIconEmoji.asStateFlow()

    private val _customTaskStepsInput = MutableStateFlow("Open Target App\nFill Form Details\nVerify Screen Info\nComplete Secure Action")
    val customTaskStepsInput: StateFlow<String> = _customTaskStepsInput.asStateFlow()

    private val _customTaskIsPayment = MutableStateFlow(false)
    val customTaskIsPayment: StateFlow<Boolean> = _customTaskIsPayment.asStateFlow()

    private val _customTaskIsPrivacy = MutableStateFlow(false)
    val customTaskIsPrivacy: StateFlow<Boolean> = _customTaskIsPrivacy.asStateFlow()

    fun updateCustomTaskName(name: String) { _customTaskName.value = name }
    fun updateCustomTaskCommand(cmd: String) { _customTaskCommand.value = cmd }
    fun updateCustomTaskIconEmoji(emoji: String) { _customTaskIconEmoji.value = emoji }
    fun updateCustomTaskStepsInput(steps: String) { _customTaskStepsInput.value = steps }
    fun toggleCustomTaskIsPayment() { _customTaskIsPayment.value = !_customTaskIsPayment.value }
    fun toggleCustomTaskIsPrivacy() { _customTaskIsPrivacy.value = !_customTaskIsPrivacy.value }

    fun addCustomPresetTask() {
        val name = _customTaskName.value.ifBlank { "Custom Task" }
        val cmd = _customTaskCommand.value.ifBlank { "Execute custom action" }
        val emoji = _customTaskIconEmoji.value
        val rawSteps = _customTaskStepsInput.value.split("\n").filter { it.isNotBlank() }
        val isPayment = _customTaskIsPayment.value
        val isPrivacy = _customTaskIsPrivacy.value

        val finalSteps = rawSteps.mapIndexed { idx, stepName ->
            ScaiStep(
                actionName = stepName,
                actionDescription = "SCAI dynamically executes '$stepName' based on user intent.",
                screenName = "Simulated Custom Screen ${idx + 1}",
                status = "Processing: $stepName...",
                isPrivacyScreen = isPrivacy && (idx == 1 || idx == rawSteps.size - 2),
                isPaymentScreen = isPayment && (idx == rawSteps.size - 1)
            )
        }

        val newTask = SCAIPresetTask(
            id = System.currentTimeMillis().toString(),
            title = name,
            subtitle = "Custom user-built task flow: $cmd",
            statusText = "Ready",
            stepsText = "${finalSteps.size}/${finalSteps.size} steps",
            timeText = "Just now",
            iconEmoji = emoji,
            iconBgColorHex = "FF00E5FF",
            command = cmd,
            customSteps = finalSteps
        )

        _presetTasks.value = listOf(newTask) + _presetTasks.value

        // Clear input states
        _customTaskName.value = ""
        _customTaskCommand.value = ""
        _customTaskIconEmoji.value = "🤖"
        _customTaskStepsInput.value = "Open Target App\nFill Form Details\nVerify Screen Info\nComplete Secure Action"
        _customTaskIsPayment.value = false
        _customTaskIsPrivacy.value = false
    }

    // Fluctuation performance states
    private val _simulatedCpuLoad = MutableStateFlow(32.4f)
    val simulatedCpuLoad: StateFlow<Float> = _simulatedCpuLoad.asStateFlow()

    private val _simulatedLatency = MutableStateFlow(84)
    val simulatedLatency: StateFlow<Int> = _simulatedLatency.asStateFlow()

    private val _simulatedAttentionConfidence = MutableStateFlow(98.8f)
    val simulatedAttentionConfidence: StateFlow<Float> = _simulatedAttentionConfidence.asStateFlow()

    private val _simulatedCacheUsage = MutableStateFlow(1.4f)
    val simulatedCacheUsage: StateFlow<Float> = _simulatedCacheUsage.asStateFlow()

    // Configuration state
    private val _configState = MutableStateFlow(SCAIConfigEntity())
    val configState: StateFlow<SCAIConfigEntity> = _configState.asStateFlow()

    // Task logs state
    val taskLogs: StateFlow<List<SCAITaskLogEntity>> = repository.allLogsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Long-Term Cognitive Memories state
    val cognitiveMemories: StateFlow<List<SCAIMemoryEntity>> = repository.allMemoriesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _newMemoryCategory = MutableStateFlow("Favorite App")
    val newMemoryCategory: StateFlow<String> = _newMemoryCategory.asStateFlow()

    private val _newMemoryKey = MutableStateFlow("")
    val newMemoryKey: StateFlow<String> = _newMemoryKey.asStateFlow()

    private val _newMemoryValue = MutableStateFlow("")
    val newMemoryValue: StateFlow<String> = _newMemoryValue.asStateFlow()

    fun updateNewMemoryCategory(cat: String) { _newMemoryCategory.value = cat }
    fun updateNewMemoryKey(key: String) { _newMemoryKey.value = key }
    fun updateNewMemoryValue(valueText: String) { _newMemoryValue.value = valueText }

    fun addMemory() {
        val cat = _newMemoryCategory.value
        val k = _newMemoryKey.value.trim()
        val v = _newMemoryValue.value.trim()
        if (k.isNotEmpty() && v.isNotEmpty()) {
            viewModelScope.launch {
                repository.insertMemory(SCAIMemoryEntity(category = cat, keyName = k, valueText = v))
                _newMemoryKey.value = ""
                _newMemoryValue.value = ""
            }
        }
    }

    fun deleteMemory(memory: SCAIMemoryEntity) {
        viewModelScope.launch {
            repository.deleteMemory(memory)
        }
    }

    // Simulation states
    private val _isExecutingTask = MutableStateFlow(false)
    val isExecutingTask: StateFlow<Boolean> = _isExecutingTask.asStateFlow()

    private val _currentTaskSteps = MutableStateFlow<List<ScaiStep>>(emptyList())
    val currentTaskSteps: StateFlow<List<ScaiStep>> = _currentTaskSteps.asStateFlow()

    private val _currentStepIndex = MutableStateFlow(-1)
    val currentStepIndex: StateFlow<Int> = _currentStepIndex.asStateFlow()

    private val _isHaltedForPayment = MutableStateFlow(false)
    val isHaltedForPayment: StateFlow<Boolean> = _isHaltedForPayment.asStateFlow()

    private val _isHaltedForPrivacy = MutableStateFlow(false)
    val isHaltedForPrivacy: StateFlow<Boolean> = _isHaltedForPrivacy.asStateFlow()

    private val _assistantMessage = MutableStateFlow("Hi, I am SCAI, your Cognitive OS. Select a task or call my name to activate.")
    val assistantMessage: StateFlow<String> = _assistantMessage.asStateFlow()

    private val _wakeWordCalled = MutableStateFlow(false)
    val wakeWordCalled: StateFlow<Boolean> = _wakeWordCalled.asStateFlow()

    private val _inputCommand = MutableStateFlow("")
    val inputCommand: StateFlow<String> = _inputCommand.asStateFlow()

    // Login states
    private val _isUserLoggedIn = MutableStateFlow(false)
    val isUserLoggedIn: StateFlow<Boolean> = _isUserLoggedIn.asStateFlow()

    private val _loggedInName = MutableStateFlow("")
    val loggedInName: StateFlow<String> = _loggedInName.asStateFlow()

    private val _loggedInDisplayName = MutableStateFlow("")
    val loggedInDisplayName: StateFlow<String> = _loggedInDisplayName.asStateFlow()

    private val _userLoginOtp = MutableStateFlow("")
    val userLoginOtp: StateFlow<String> = _userLoginOtp.asStateFlow()

    fun login(name: String, displayName: String, otp: String) {
        if (name.isNotBlank() && displayName.isNotBlank() && otp.isNotBlank()) {
            _loggedInName.value = name
            _loggedInDisplayName.value = displayName
            _userLoginOtp.value = otp
            _isUserLoggedIn.value = true
        }
    }

    fun logout() {
        _isUserLoggedIn.value = false
        _loggedInName.value = ""
        _loggedInDisplayName.value = ""
        _userLoginOtp.value = ""
    }

    // Simulation simulation job
    private var simulationJob: Job? = null
    private var currentCommandText = ""

    init {
        // Load initial config or create default
        viewModelScope.launch {
            val initialConfig = repository.getOrInitializeConfig()
            _configState.value = initialConfig
        }
        // Prepopulate default memories
        viewModelScope.launch {
            repository.allMemoriesFlow.first().let { current ->
                if (current.isEmpty()) {
                    val defaults = listOf(
                        SCAIMemoryEntity(category = "Favorite App", keyName = "Music Player", valueText = "Spotify"),
                        SCAIMemoryEntity(category = "Favorite App", keyName = "Food Delivery", valueText = "Swiggy"),
                        SCAIMemoryEntity(category = "Favorite Contact", keyName = "Mom", valueText = "+91 98765 43210"),
                        SCAIMemoryEntity(category = "Favorite Contact", keyName = "Rahul (Manager)", valueText = "+91 88888 77777"),
                        SCAIMemoryEntity(category = "Location", keyName = "Home", valueText = "123 Main St, Springfield"),
                        SCAIMemoryEntity(category = "Location", keyName = "Office", valueText = "456 Corporate Blvd, Tech City"),
                        SCAIMemoryEntity(category = "Music Preference", keyName = "Relaxing Work", valueText = "Lo-fi Chill Beats Study Playlist"),
                        SCAIMemoryEntity(category = "Transport", keyName = "Preferred Cab", valueText = "Uber Premier"),
                        SCAIMemoryEntity(category = "Daily Routine", keyName = "Morning Alarm", valueText = "6:00 AM Weekdays"),
                        SCAIMemoryEntity(category = "Website", keyName = "Portfolio Builder", valueText = "https://ai.studio/build")
                    )
                    defaults.forEach { repository.insertMemory(it) }
                }
            }
        }
        // Fluctuating metric simulation loop
        viewModelScope.launch {
            val random = java.util.Random()
            while (true) {
                delay(2000)
                _simulatedCpuLoad.value = 25f + random.nextFloat() * 30f
                _simulatedLatency.value = 70 + random.nextInt(50)
                _simulatedAttentionConfidence.value = 96.5f + random.nextFloat() * 3.3f
                _simulatedCacheUsage.value = 1.2f + random.nextFloat() * 0.8f
            }
        }
    }

    fun setInputCommand(command: String) {
        _inputCommand.value = command
    }

    /**
     * Simulates the wake word being triggered (by click or keyword).
     */
    fun callWakeWord() {
        viewModelScope.launch {
            _wakeWordCalled.value = true
            val wake = _configState.value.wakeWord
            _assistantMessage.value = "Hello. I'm listening. What can I do for you today? (I will respond using voice profile '${_configState.value.voiceName}')"
        }
    }

    fun deactivateWakeWord() {
        _wakeWordCalled.value = false
        _assistantMessage.value = "SCAI is in standby mode. Call '${_configState.value.wakeWord}' or select a preset task."
    }

    /**
     * Submits a text command to SCAI to begin the simulated phone control.
     */
    fun submitCommand(command: String) {
        if (command.isBlank()) return
        _inputCommand.value = ""
        _wakeWordCalled.value = false
        currentCommandText = command

        // Cancel previous task running
        simulationJob?.cancel()

        simulationJob = viewModelScope.launch {
            _isExecutingTask.value = true
            _currentStepIndex.value = 0
            _isHaltedForPayment.value = false
            _isHaltedForPrivacy.value = false
            _assistantMessage.value = "Analyzing intent for: \"$command\"..."

            // Get steps from Gemini (or custom task preset, or fallback local rules)
            val matchedPreset = _presetTasks.value.firstOrNull { it.command.equals(command, ignoreCase = true) }
            val steps = if (matchedPreset != null && !matchedPreset.customSteps.isNullOrEmpty()) {
                matchedPreset.customSteps
            } else {
                GeminiClient.generateStepsForTask(command)
            }
            _currentTaskSteps.value = steps

            executeStepsSequentially(steps)
        }
    }

    private suspend fun executeStepsSequentially(steps: List<ScaiStep>) {
        var completedWithoutInterrupt = true
        val stepsStrList = mutableListOf<String>()

        for (i in steps.indices) {
            _currentStepIndex.value = i
            val step = steps[i]
            stepsStrList.add("[${step.screenName}] - ${step.actionName}: ${step.actionDescription}")

            // 1. Check Privacy Screen Auto-Detection
            if (step.isPrivacyScreen && _configState.value.privacyModeEnabled) {
                _isHaltedForPrivacy.value = true
                _assistantMessage.value = "Privacy screen detected on '${step.screenName}'. Pausing screen analysis and recording to protect sensitive information."
                
                // Pause simulation until user clicks to dismiss/proceed
                while (_isHaltedForPrivacy.value) {
                    delay(500)
                }
            }

            // 2. Check Payment Protection Trigger
            if (step.isPaymentScreen && _configState.value.paymentProtectionEnabled) {
                _isHaltedForPayment.value = true
                _assistantMessage.value = "Everything is ready on '${step.screenName}'. Please review and confirm the payment."
                
                // Write log of Halted Payment
                saveTaskLog(
                    taskName = "Simulate: $currentCommandText",
                    command = currentCommandText,
                    status = "HALTED_FOR_PAYMENT",
                    steps = stepsStrList.joinToString("\n"),
                    alerts = "Payment protection engaged at checkout on '${step.screenName}'."
                )

                // Wait here until user approves payment or cancels
                while (_isHaltedForPayment.value) {
                    delay(500)
                }
            }

            // Standard step transition delay to simulate real human taps/scrolls
            _assistantMessage.value = "SCAI Action: ${step.status} (${step.actionDescription})"
            delay(2500)
        }

        // Finished all steps successfully!
        _isExecutingTask.value = false
        _currentStepIndex.value = -1
        _assistantMessage.value = "Task completed successfully! All steps executed safely."
        
        saveTaskLog(
            taskName = "Simulate: $currentCommandText",
            command = currentCommandText,
            status = "COMPLETED",
            steps = stepsStrList.joinToString("\n"),
            alerts = "Completed all simulated actions safely."
        )
    }

    /**
     * User clicks to authorize the pending payment.
     */
    fun authorizePayment() {
        viewModelScope.launch {
            _isHaltedForPayment.value = false
            _assistantMessage.value = "Payment authorized by user. Completing payment step..."
        }
    }

    /**
     * User acknowledges the privacy mode pause and continues the simulation.
     */
    fun dismissPrivacy() {
        _isHaltedForPrivacy.value = false
    }

    /**
     * Cancels the currently executing simulation.
     */
    fun cancelCurrentTask() {
        simulationJob?.cancel()
        val prevStatus = if (_isHaltedForPayment.value) "HALTED_FOR_PAYMENT" else "CANCELLED"
        _isExecutingTask.value = false
        _currentStepIndex.value = -1
        _isHaltedForPayment.value = false
        _isHaltedForPrivacy.value = false
        _assistantMessage.value = "Task cancelled by user. Returning to standby mode."

        // Save a log of cancellation
        viewModelScope.launch {
            if (currentCommandText.isNotEmpty()) {
                val stepsDone = _currentTaskSteps.value
                    .take(maxOf(0, _currentStepIndex.value))
                    .joinToString("\n") { "[${it.screenName}] - ${it.actionName}" }
                saveTaskLog(
                    taskName = "Simulate: $currentCommandText",
                    command = currentCommandText,
                    status = prevStatus,
                    steps = stepsDone,
                    alerts = "Cancelled by user."
                )
            }
        }
    }

    private suspend fun saveTaskLog(
        taskName: String,
        command: String,
        status: String,
        steps: String,
        alerts: String
    ) {
        val entity = SCAITaskLogEntity(
            taskName = taskName,
            inputCommand = command,
            status = status,
            stepsCompleted = steps,
            securityAlerts = alerts
        )
        repository.insertLog(entity)
    }

    // Config Modifications
    fun updateWakeWord(word: String) {
        viewModelScope.launch {
            val updated = _configState.value.copy(wakeWord = word)
            _configState.value = updated
            repository.updateConfig(updated)
        }
    }

    fun updateVoiceName(voice: String) {
        viewModelScope.launch {
            val updated = _configState.value.copy(voiceName = voice)
            _configState.value = updated
            repository.updateConfig(updated)
        }
    }

    fun togglePermission(permission: String) {
        viewModelScope.launch {
            val current = _configState.value
            val updated = when (permission) {
                "overlay" -> current.copy(overlayPermission = !current.overlayPermission)
                "recording" -> current.copy(screenRecordingPermission = !current.screenRecordingPermission)
                "mic" -> current.copy(micPermission = !current.micPermission)
                "location" -> current.copy(locationPermission = !current.locationPermission)
                else -> current
            }
            _configState.value = updated
            repository.updateConfig(updated)
        }
    }

    fun updateLearnedPreferences(
        home: String,
        office: String,
        restaurant: String,
        app: String,
        payment: String
    ) {
        viewModelScope.launch {
            val updated = _configState.value.copy(
                homeAddress = home,
                officeAddress = office,
                favoriteRestaurant = restaurant,
                favoriteDeliveryApp = app,
                preferredPaymentMethod = payment
            )
            _configState.value = updated
            repository.updateConfig(updated)
        }
    }

    fun toggleSecuritySetting(setting: String) {
        viewModelScope.launch {
            val current = _configState.value
            val updated = when (setting) {
                "privacy" -> current.copy(privacyModeEnabled = !current.privacyModeEnabled)
                "payment" -> current.copy(paymentProtectionEnabled = !current.paymentProtectionEnabled)
                "biometric" -> current.copy(biometricVerificationRequired = !current.biometricVerificationRequired)
                else -> current
            }
            _configState.value = updated
            repository.updateConfig(updated)
        }
    }

    fun clearAuditLogs() {
        viewModelScope.launch {
            repository.clearLogs()
        }
    }

    fun addCustomLog(taskName: String, command: String, status: String, steps: String, alerts: String) {
        viewModelScope.launch {
            saveTaskLog(taskName, command, status, steps, alerts)
        }
    }
}

class SCAIViewModelFactory(
    private val application: Application,
    private val repository: SCAIRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SCAIViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SCAIViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

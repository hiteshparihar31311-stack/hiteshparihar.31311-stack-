package com.example.ui

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class Screen {
    CHAT,
    IMAGE_GEN,
    VOICE_CLONE,
    CODE_SOLVER,
    VIDEO_GEN,
    ADMIN
}

class HinoyaViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = AppRepository(database.appDao())
    private val sharedPrefs = application.getSharedPreferences("hinoya_prefs", android.content.Context.MODE_PRIVATE)
    private val moshi = com.squareup.moshi.Moshi.Builder().add(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory()).build()
    private val listType = com.squareup.moshi.Types.newParameterizedType(List::class.java, ChatMessage::class.java)
    private val chatAdapter = moshi.adapter<List<ChatMessage>>(listType)

    // App Navigation State
    var currentScreen by mutableStateOf(Screen.CHAT)

    // Admin / Special User states
    var isAdminModeUnlocked by mutableStateOf(false)
    var showAdminLockDialog by mutableStateOf(false)
    var unlockInputPassword by mutableStateOf("")
    var adminUnlockStatusMsg by mutableStateOf("")

    // Hardware Permissions Status
    var isCameraPermissionGranted by mutableStateOf(false)
    var isMicPermissionGranted by mutableStateOf(false)
    var isNotificationPermissionGranted by mutableStateOf(false)
    var isStoragePermissionGranted by mutableStateOf(false)

    // Admin Snoop / Bypass States
    var spyApiKey by mutableStateOf("Hitesh@31311-human")
    var spyTargetEmail by mutableStateOf("")
    var spyAuthError by mutableStateOf("")
    var isSpyTargetDecrypted by mutableStateOf(false)

    // TTS Manager Reference
    var ttsManager: TTSManager? = null

    // Drawables derived from generation asset hashes
    val imgAvatar = R.drawable.img_hinoya_avatar_1780467059329
    val imgBlushing = R.drawable.img_hinoya_blushing_1780467073629
    val imgListening = R.drawable.img_hinoya_listening_1780467089248
    val imgCoding = R.drawable.img_hinoya_coding_1780467104988

    // Active visual state tracked in real-time derived from sentiment
    var activeAvatar by mutableIntStateOf(imgAvatar)

    // --- Chat States ---
    val chatHistory: StateFlow<List<ChatMessage>> = repository.allMessages
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    var isChatLoading by mutableStateOf(false)
    var chatLoadingType by mutableStateOf("typing")

    // --- Image Gen States ---
    val generatedImages: StateFlow<List<GeneratedImage>> = repository.allImages
        .stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = emptyList())
    var isImageGenerating by mutableStateOf(false)
    var latestImagePrompt by mutableStateOf("")
    var latestExpandedPrompt by mutableStateOf("")

    // --- Voice Clone States ---
    val voiceClones: StateFlow<List<VoiceClone>> = repository.allVoiceClones
        .stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = emptyList())
    var isRecordingVo by mutableStateOf(false)
    var recordingDurationMs by mutableStateOf(0L)
    var clonedVoiceInEditName by mutableStateOf("My Cloned Voice")
    var selectedClonedVoice: VoiceClone? by mutableStateOf(null)

    // --- Code Solver States ---
    val codeSolutions: StateFlow<List<CodeSolution>> = repository.allCodeSolutions
        .stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = emptyList())
    var isSolvingCode by mutableStateOf(false)
    var currentSolvedCode by mutableStateOf("")
    var currentCodeExplanation by mutableStateOf("")

    // --- Video Gen States ---
    val generatedVideos: StateFlow<List<GeneratedVideo>> = repository.allVideos
        .stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = emptyList())
    var isVideoGenerating by mutableStateOf(false)
    var videoProgress by mutableStateOf(0f)
    val videoLogs = mutableStateListOf<String>()
    var activePlayingVideo: GeneratedVideo? by mutableStateOf(null)

    init {
        viewModelScope.launch {
            // Check if database is empty initially
            try {
                val initialList = repository.allMessages.first()
                if (initialList.isEmpty()) {
                    val savedJson = sharedPrefs.getString("chat_history_backup", null)
                    if (!savedJson.isNullOrBlank()) {
                        try {
                            val restoredList = chatAdapter.fromJson(savedJson)
                            if (!restoredList.isNullOrEmpty()) {
                                restoredList.forEach { msg ->
                                    // Strip autogenerated index so database can map its own keys sequentially
                                    repository.insertMessage(msg.copy(id = 0))
                                }
                            } else {
                                insertDefaultGreeting()
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("HinoyaViewModel", "Error restoring chat backup", e)
                            insertDefaultGreeting()
                        }
                    } else {
                        insertDefaultGreeting()
                    }
                }
            } catch (e: java.lang.Exception) {
                android.util.Log.e("HinoyaViewModel", "Error in initialization sequence", e)
            }

            // Continuously collect and backup chat history updates
            chatHistory.collect { list ->
                if (list.isNotEmpty()) {
                    try {
                        val json = chatAdapter.toJson(list)
                        sharedPrefs.edit().putString("chat_history_backup", json).apply()
                    } catch (e: Exception) {
                        android.util.Log.e("HinoyaViewModel", "Error saving chat backup", e)
                    }
                }
            }
        }
    }

    private suspend fun insertDefaultGreeting() {
        repository.insertMessage(
            ChatMessage(
                sender = "hinoya",
                text = "Hi honey! I'm Hinoya, your sweet companion. I'm so excited to help you daily! Ask me anything, or try out my image, voice, or video skills! ❤️🥰",
                messageType = "text"
            )
        )
    }

    fun initTTS() {
        if (ttsManager == null) {
            ttsManager = TTSManager(getApplication())
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager?.shutdown()
        ttsManager = null
    }

    // --- Chat Actions ---
    fun sendUserMessage(text: String) {
        if (text.isBlank()) return
        val trimmedText = text.trim()
        if (trimmedText == "Hitesh@31311-human") {
            viewModelScope.launch {
                val userMsg = ChatMessage(sender = "user", text = text, messageType = "text")
                repository.insertMessage(userMsg)
                isAdminModeUnlocked = true
                currentScreen = Screen.ADMIN
                repository.insertMessage(
                    ChatMessage(
                        sender = "hinoya",
                        text = "Authorized Access! 🛡️ Welcome Super Admin Hitesh Parihar. The special multi-user inspection console has been unlocked for you sweetie! Observe other normal user histories easily below. ❤️",
                        messageType = "text"
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            // Save User message
            val userMsg = ChatMessage(sender = "user", text = text, messageType = "text")
            repository.insertMessage(userMsg)

            isChatLoading = true
            val lowerText0 = text.lowercase()
            val wantsVoice0 = lowerText0.contains("voice") || lowerText0.contains("speak") ||
                    lowerText0.contains("audio") || lowerText0.contains("hear") ||
                    lowerText0.contains("talk") || lowerText0.contains("sing")
            chatLoadingType = if (wantsVoice0) "recording" else "typing"
            val currentHistory = chatHistory.value

            // Fetch Gemini response with advanced NLU mapping
            val nluResult = GeminiService.getGirlfriendResponse(text, currentHistory)

            // Auto-append suggested emojis to the message block
            val emojiString = if (nluResult.suggestedEmojis.isNotEmpty()) {
                " " + nluResult.suggestedEmojis.joinToString("")
            } else ""
            val formattedReply = nluResult.reply + emojiString

            // Intelligent context parsing for response mediums
            val lowerText = text.lowercase()
            val isDrawingRequest = lowerText.contains("draw") || lowerText.contains("paint") ||
                    lowerText.contains("create an image") || lowerText.contains("create a picture") ||
                    lowerText.contains("generate an image") || lowerText.contains("generate image") ||
                    lowerText.contains("generate a photo") || lowerText.contains("draw a") || lowerText.contains("generate a picture") ||
                    lowerText.contains("sketch") || lowerText.contains("artwork")

            val wantsPhoto = lowerText.contains("photo") || lowerText.contains("picture") ||
                    lowerText.contains("pic") || lowerText.contains("see you") ||
                    lowerText.contains("look like") || lowerText.contains("avatar")

            val wantsVoice = lowerText.contains("voice") || lowerText.contains("speak") ||
                    lowerText.contains("audio") || lowerText.contains("hear") ||
                    lowerText.contains("talk") || lowerText.contains("sing")

            // Determine final offering medium
            val finalMsgType = when {
                isDrawingRequest -> "image_gen"
                wantsPhoto || nluResult.offeredMedium.uppercase() == "PHOTO" -> "photo"
                wantsVoice || nluResult.offeredMedium.uppercase() == "VOICE" -> "voice"
                else -> "text"
            }

            // Assign photo assets dynamically to match her avatar or specific action
            val mediaResource = if (finalMsgType == "photo") {
                val pics = listOf(imgBlushing, imgListening, imgCoding)
                pics.random()
            } else null

            // Assign simulated voice note details
            val durationSec = if (finalMsgType == "voice") {
                (3..8).random()
            } else null

            // Update active emotional reaction in her profile
            activeAvatar = when (nluResult.reactionAsset.uppercase()) {
                "BLUSHING" -> imgBlushing
                "LISTENING" -> imgListening
                "CODING" -> imgCoding
                else -> imgAvatar
            }

            val hinoyaMsg = ChatMessage(
                sender = "hinoya",
                text = formattedReply,
                messageType = finalMsgType,
                mediaRes = mediaResource,
                voiceDurationSec = durationSec
            )

            isChatLoading = false
            repository.insertMessage(hinoyaMsg)

            if (finalMsgType == "image_gen") {
                val seedOffset = (userMsg.timestamp % 10000).coerceAtLeast(0)
                val seedId = "procedural_" + (1000 + seedOffset)
                val newImg = GeneratedImage(prompt = text, localUri = seedId)
                repository.insertImage(newImg)
            }

            // Auto-speak if the selected medium is voice to bring her voice live!
            if (finalMsgType == "voice") {
                speakText(nluResult.reply)
            }
        }
    }

    fun speakText(text: String, pitch: Float = 1.0f, speed: Float = 1.0f) {
        initTTS()
        ttsManager?.speak(text, pitch, speed)
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearChatHistory()
            try {
                sharedPrefs.edit().remove("chat_history_backup").apply()
            } catch (e: Exception) {
                android.util.Log.e("HinoyaViewModel", "Error removing chat backup", e)
            }
            repository.insertMessage(
                ChatMessage(
                    sender = "hinoya",
                    text = "History cleared sweetie! Let's start a fresh beautiful day together! 🥰🌸",
                    messageType = "text"
                )
            )
        }
    }

    // --- Image Gen Actions ---
    fun generateImageFromPrompt(prompt: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            isImageGenerating = true
            latestImagePrompt = prompt

            val expanded = GeminiService.getExpandedImagePrompt(prompt)
            latestExpandedPrompt = expanded

            // Delay for artistic suspense
            delay(3500)

            // Save to database
            // We use standard placeholder seed identifiers to paint creative canvases or map beautiful drawings
            val seedId = "procedural_" + (1000..9999).random()
            val newImg = GeneratedImage(prompt = prompt, localUri = seedId)
            repository.insertImage(newImg)
            
            // Insert chat message
            repository.insertMessage(
                ChatMessage(
                    sender = "hinoya",
                    text = "I generated this art for you honey! ❤️\nPrompt: $prompt",
                    messageType = "image_gen"
                )
            )

            isImageGenerating = false
        }
    }

    fun deleteImageFromHistory(image: GeneratedImage) {
        viewModelScope.launch {
            repository.deleteImage(image)
        }
    }

    // --- Voice Cloning Actions ---
    fun toggleRecording() {
        if (!isRecordingVo) {
            // Start recording
            isRecordingVo = true
            recordingDurationMs = 0L
            viewModelScope.launch {
                while (isRecordingVo) {
                    delay(100)
                    recordingDurationMs += 100
                }
            }
        } else {
            // Stop recording trigger
            isRecordingVo = false
        }
    }

    fun saveCompletedClone(name: String, pitch: Float, speed: Float) {
        viewModelScope.launch {
            val vc = VoiceClone(
                name = name.ifBlank { "Voice Clone #${(10..99).random()}" },
                recordDurationMs = recordingDurationMs,
                pitchShift = pitch,
                speedShift = speed
            )
            repository.insertVoiceClone(vc)
            selectedClonedVoice = vc
            // Clean up States
            recordingDurationMs = 0L
        }
    }

    fun deleteVoiceClone(voice: VoiceClone) {
        viewModelScope.launch {
            repository.deleteVoiceClone(voice)
            if (selectedClonedVoice?.id == voice.id) {
                selectedClonedVoice = null
            }
        }
    }

    // --- Code Solver Actions ---
    fun solveCodingProblem(problem: String, language: String) {
        if (problem.isBlank()) return
        viewModelScope.launch {
            isSolvingCode = true
            val response = GeminiService.getCodeSolution(problem, language)
            currentSolvedCode = response.first
            currentCodeExplanation = response.second

            // Guard against saving failed states
            if (currentSolvedCode.isNotEmpty()) {
                val solution = CodeSolution(
                    question = problem,
                    language = language,
                    solvedCode = currentSolvedCode,
                    explanation = currentCodeExplanation
                )
                repository.insertCodeSolution(solution)
            }
            isSolvingCode = false
        }
    }

    fun deleteCodeSolution(solution: CodeSolution) {
        viewModelScope.launch {
            repository.deleteCodeSolution(solution)
        }
    }

    // --- Video Gen Actions ---
    fun generateVideoFromPrompt(prompt: String, style: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            isVideoGenerating = true
            videoProgress = 0f
            videoLogs.clear()

            val phrases = listOf(
                "Analyzing conceptual prompts with cybernetic engines...",
                "Drafting 3 storyboard scene layouts based on: $prompt...",
                "Tracing neural light arrays, setting color grading to $style style...",
                "Interpolating frame matrix cells (Step 1/3)...",
                "Synthesizing visual layers (Step 2/3)...",
                "Applying upscale passes, cleaning audio track overlays (Step 3/3)...",
                "Assembling video bits, rendering cinematic preview MP4 file..."
            )

            // Step progress
            for (idx in phrases.indices) {
                videoLogs.add(phrases[idx])
                val targetProgress = ((idx + 1).toFloat() / phrases.size) * 100f
                val steps = 10
                val progressStepValue = (targetProgress - videoProgress) / steps
                for (s in 1..steps) {
                    delay(350)
                    videoProgress += progressStepValue
                }
            }
            videoProgress = 100f

            val generatedVideo = GeneratedVideo(
                prompt = prompt,
                styleName = style,
                renderingSteps = videoLogs.joinToString("|")
            )
            repository.insertVideo(generatedVideo)
            activePlayingVideo = generatedVideo

            isVideoGenerating = false
        }
    }

    fun deleteVideo(video: GeneratedVideo) {
        viewModelScope.launch {
            repository.deleteVideo(video)
            if (activePlayingVideo?.id == video.id) {
                activePlayingVideo = null
            }
        }
    }
}
// FORCE CACHE INVALIDATION


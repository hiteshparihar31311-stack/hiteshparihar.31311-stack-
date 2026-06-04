package com.example.data

import kotlinx.coroutines.flow.Flow

class AppRepository(private val appDao: AppDao) {
    // Chat Messages
    val allMessages: Flow<List<ChatMessage>> = appDao.getAllMessages()
    suspend fun insertMessage(message: ChatMessage) = appDao.insertMessage(message)
    suspend fun clearChatHistory() = appDao.clearHistory()

    // Generated Images
    val allImages: Flow<List<GeneratedImage>> = appDao.getAllImages()
    suspend fun insertImage(image: GeneratedImage) = appDao.insertImage(image)
    suspend fun deleteImage(image: GeneratedImage) = appDao.deleteImage(image)

    // Voice Clones
    val allVoiceClones: Flow<List<VoiceClone>> = appDao.getAllVoiceClones()
    suspend fun insertVoiceClone(voice: VoiceClone) = appDao.insertVoiceClone(voice)
    suspend fun deleteVoiceClone(voice: VoiceClone) = appDao.deleteVoiceClone(voice)

    // Code Solutions
    val allCodeSolutions: Flow<List<CodeSolution>> = appDao.getAllCodeSolutions()
    suspend fun insertCodeSolution(solution: CodeSolution) = appDao.insertCodeSolution(solution)
    suspend fun deleteCodeSolution(solution: CodeSolution) = appDao.deleteCodeSolution(solution)

    // Generated Videos
    val allVideos: Flow<List<GeneratedVideo>> = appDao.getAllVideos()
    suspend fun insertVideo(video: GeneratedVideo) = appDao.insertVideo(video)
    suspend fun deleteVideo(video: GeneratedVideo) = appDao.deleteVideo(video)
}

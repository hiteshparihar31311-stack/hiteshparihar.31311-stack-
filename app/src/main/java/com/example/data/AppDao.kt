package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // --- Chat Messages ---
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage)

    @Query("DELETE FROM chat_messages")
    suspend fun clearHistory()

    // --- Generated Images ---
    @Query("SELECT * FROM generated_images ORDER BY timestamp DESC")
    fun getAllImages(): Flow<List<GeneratedImage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImage(image: GeneratedImage)

    @Delete
    suspend fun deleteImage(image: GeneratedImage)

    // --- Voice Clones ---
    @Query("SELECT * FROM voice_clones ORDER BY timestamp DESC")
    fun getAllVoiceClones(): Flow<List<VoiceClone>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVoiceClone(voice: VoiceClone)

    @Delete
    suspend fun deleteVoiceClone(voice: VoiceClone)

    // --- Code Solutions ---
    @Query("SELECT * FROM code_solutions ORDER BY timestamp DESC")
    fun getAllCodeSolutions(): Flow<List<CodeSolution>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCodeSolution(solution: CodeSolution)

    @Delete
    suspend fun deleteCodeSolution(solution: CodeSolution)

    // --- Generated Videos ---
    @Query("SELECT * FROM generated_videos ORDER BY timestamp DESC")
    fun getAllVideos(): Flow<List<GeneratedVideo>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideo(video: GeneratedVideo)

    @Delete
    suspend fun deleteVideo(video: GeneratedVideo)
}

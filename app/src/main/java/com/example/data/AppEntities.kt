package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String, // "user" or "hinoya"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val messageType: String = "text", // "text", "voice", "photo"
    val mediaRes: Int? = null, // Store Android resource ID if any (e.g. R.drawable.img_hinoya)
    val voiceDurationSec: Int? = null // For voice notes
) : Serializable

@Entity(tableName = "generated_images")
data class GeneratedImage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val prompt: String,
    val localUri: String, // Path or resource
    val timestamp: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "voice_clones")
data class VoiceClone(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val recordDurationMs: Long,
    val pitchShift: Float = 1.0f,
    val speedShift: Float = 1.0f,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "code_solutions")
data class CodeSolution(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val question: String,
    val language: String,
    val solvedCode: String,
    val explanation: String,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "generated_videos")
data class GeneratedVideo(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val prompt: String,
    val styleName: String,
    val renderingSteps: String, // JSON style steps
    val durationSec: Int = 5,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable

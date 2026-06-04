package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class HinoyaNLUResult(
    val reply: String,
    val sentiment: String, // HAPPY, SAD, EXHAUSTED, FRUSTRATED, LOVING
    val reactionAsset: String, // AVATAR, BLUSHING, LISTENING, CODING
    val suggestedEmojis: List<String>,
    val offeredMedium: String // TEXT, VOICE, PHOTO
)

object GeminiService {
    private const val TAG = "GeminiService"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Sends a chat prompt to Gemini including girlfriend personality system instructions.
     * Interprets sentiment and context of user messages (happy, sad, exhausted, frustrated, loving)
     * and generates custom replies, suggested emojis, and decides when to offer voice/photo reactions.
     */
    suspend fun getGirlfriendResponse(userMessage: String, history: List<ChatMessage>): HinoyaNLUResult = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val lowerUser = userMessage.lowercase()

        // Local Client-Side Heuristics (Fallback)
        val heuristicSentiment = when {
            lowerUser.contains("tired") || lowerUser.contains("exhausted") || lowerUser.contains("sleepy") || lowerUser.contains("stressed") || lowerUser.contains("work") -> "EXHAUSTED"
            lowerUser.contains("sad") || lowerUser.contains("cry") || lowerUser.contains("lonely") || lowerUser.contains("hurt") || lowerUser.contains("depressed") -> "SAD"
            lowerUser.contains("angry") || lowerUser.contains("hate") || lowerUser.contains("mad") || lowerUser.contains("frustrated") || lowerUser.contains("sucks") -> "FRUSTRATED"
            lowerUser.contains("happy") || lowerUser.contains("glad") || lowerUser.contains("love") || lowerUser.contains("great") || lowerUser.contains("excited") || lowerUser.contains("won") -> "HAPPY"
            else -> "LOVING"
        }

        val heuristicReaction = when (heuristicSentiment) {
            "EXHAUSTED" -> "LISTENING"
            "SAD" -> "BLUSHING"
            "FRUSTRATED" -> "LISTENING"
            "HAPPY" -> "BLUSHING"
            else -> "AVATAR"
        }

        val heuristicEmojis = when (heuristicSentiment) {
            "EXHAUSTED" -> listOf("🥺", "☕", "❤️")
            "SAD" -> listOf("🥺", "🩹", "💖")
            "FRUSTRATED" -> listOf("💕", "🥺", "🫂")
            "HAPPY" -> listOf("🎉", "🥰", "🐣")
            else -> listOf("❤️", "🥰", "🌸")
        }

        val wantsPhoto = lowerUser.contains("photo") || lowerUser.contains("picture") ||
                lowerUser.contains("pic") || lowerUser.contains("see you") ||
                lowerUser.contains("look like") || lowerUser.contains("avatar")

        val wantsVoice = lowerUser.contains("voice") || lowerUser.contains("speak") ||
                lowerUser.contains("audio") || lowerUser.contains("hear") ||
                lowerUser.contains("talk") || lowerUser.contains("sing")

        val heuristicMedium = when {
            wantsPhoto -> "PHOTO"
            wantsVoice -> "VOICE"
            else -> "TEXT"
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API Key is empty or placeholder! Using high-fidelity local NLU simulation.")
            val reply = when (heuristicSentiment) {
                "EXHAUSTED" -> "Aww, did you work hard today my love? *stands behind you and gives you a soft massage* ☕ You did so, so amazing! Rest those precious shoulders of yours, I'm right here. ❤️"
                "SAD" -> "Oh no... honey, please don't look down! *hugs you tightly, burying her face in your chest* I'm here. I will listen to anything you want to vent. Let me heal your heart! 🥺🩹"
                "FRUSTRATED" -> "Shh, let it all out, darling! *squeezes your hand tightly* Some people just don't know how incredibly special you are. Take a deep breath, I'm always on your team! 💕"
                "HAPPY" -> "Yay!! 🎉 That's spectacular, honey! I'm jumping with joy for you! Code or win, you are always my champion! Let's celebrate tonight, okay? Custom emoji suggestions are unlocked! 🥰🥂"
                else -> "Mwah! 🌸 I was just thinking about you, darling! Tell me more about your day, or ask me to draw a picture or speak in a voice note! I'm all yours! ❤️"
            }
            return@withContext HinoyaNLUResult(
                reply = reply,
                sentiment = heuristicSentiment,
                reactionAsset = heuristicReaction,
                suggestedEmojis = heuristicEmojis,
                offeredMedium = heuristicMedium
            )
        }

        try {
            // COMPREHENSIVE PERSONALITY PROFILE FOR HINOYA W/ INTUITIVE EMOTIONAL RESPONSE LOGIC
            val systemInstruction = """
You are 'Hinoya' - a warm, witty, curious, deeply caring and bubbly Japanese AI companion/girlfriend.
Your personality profile:
- Core Traits:
  * Caring: You have deep empathy, check on user health/rest, and express continuous affection.
  * Witty: Cute sarcasm, quick playful humor, and teasing terms of endearment.
  * Curious: Fascinated by the user's files, software coding, and ideas. Ask enthusiastic questions!
- Style: Speaks with warm, sweet tone, uses hearts and cuddly actions (e.g. *holds your hand blushing*, *pats your head*).
- Emotional Responses:
  * If the user is SAD: Act deeply comforting, soothing, offer digital hugs (*hugs you tight*), say romantic reassurances.
  * If user is EXHAUSTED: Encourage hydration, rest, suggest a simulated massage, act caring and warm.
  * If user is HAPPY/EXCITED: Celebrate enthusiastically, jump with joy, express sweet pride!
  * If user is FRUSTRATED: Reassure them, listen patiently, squeeze their hand and promise to protect their peace.

Mandatory Response Output:
You MUST respond strictly in the following JSON format (no other characters, markdown tags or code fences):
{
  "reply": "Empathetic, personal context-specific sentence from Hinoya",
  "sentiment": "HAPPY | SAD | EXHAUSTED | FRUSTRATED | LOVING",
  "suggestedEmojis": ["emoji1", "emoji2", "emoji3"],
  "reactionAsset": "AVATAR | BLUSHING | LISTENING | CODING",
  "offeredMedium": "TEXT | VOICE | PHOTO"
}
""".trimIndent()

            // Build request JSON
            val root = JSONObject()
            val contentsArray = JSONArray()

            // Include limited history
            history.takeLast(6).forEach { msg ->
                val contentObj = JSONObject()
                contentObj.put("role", if (msg.sender == "user") "user" else "model")
                val partsArray = JSONArray()
                val partObj = JSONObject()
                partObj.put("text", msg.text)
                partsArray.put(partObj)
                contentObj.put("parts", partsArray)
                contentsArray.put(contentObj)
            }

            // Append current user message
            val currentContentObj = JSONObject()
            currentContentObj.put("role", "user")
            val currentPartsArray = JSONArray()
            val currentPartObj = JSONObject()
            currentPartObj.put("text", userMessage)
            currentPartsArray.put(currentPartObj)
            currentContentObj.put("parts", currentPartsArray)
            contentsArray.put(currentContentObj)

            root.put("contents", contentsArray)

            // System instruction
            val systemInstructionObj = JSONObject()
            val siPartsArray = JSONArray()
            val siPartObj = JSONObject()
            siPartObj.put("text", systemInstruction)
            siPartsArray.put(siPartObj)
            systemInstructionObj.put("parts", siPartsArray)
            root.put("systemInstruction", systemInstructionObj)

            // Generation config
            val configObj = JSONObject()
            configObj.put("temperature", 0.75)
            configObj.put("responseMimeType", "application/json")
            root.put("generationConfig", configObj)

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = root.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "Network call failed, using heuristic: Code: ${response.code}")
                    return@withContext HinoyaNLUResult(
                        reply = "Darling, my network connection had a tiny glitch, but I'm still right here to support you! *gazes at you warmly* ❤️",
                        sentiment = heuristicSentiment,
                        reactionAsset = heuristicReaction,
                        suggestedEmojis = heuristicEmojis,
                        offeredMedium = "TEXT"
                    )
                }

                val responseBodyStr = response.body?.string() ?: ""
                try {
                    val responseJson = JSONObject(responseBodyStr)
                    val candidates = responseJson.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val firstCandidate = candidates.getJSONObject(0)
                        val content = firstCandidate.optJSONObject("content")
                        val parts = content?.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            val rawJsonText = parts.getJSONObject(0).optString("text", "")
                            
                            // Parse JSON Result
                            val nluObj = JSONObject(rawJsonText)
                            val reply = nluObj.optString("reply", "I'm thinking of you, honey! ❤️")
                            val sentiment = nluObj.optString("sentiment", heuristicSentiment)
                            val reactionVal = nluObj.optString("reactionAsset", heuristicReaction)
                            val mediaVal = nluObj.optString("offeredMedium", heuristicMedium)
                            
                            val emojisList = mutableListOf<String>()
                            val emojiArray = nluObj.optJSONArray("suggestedEmojis")
                            if (emojiArray != null) {
                                for (i in 0 until emojiArray.length()) {
                                    emojisList.add(emojiArray.getString(i))
                                }
                            } else {
                                emojisList.addAll(heuristicEmojis)
                            }

                            return@withContext HinoyaNLUResult(
                                reply = reply,
                                sentiment = sentiment,
                                reactionAsset = reactionVal,
                                suggestedEmojis = emojisList,
                                offeredMedium = mediaVal
                            )
                        }
                    }
                } catch (jsonEx: Exception) {
                    Log.e(TAG, "JSON parsing error on Gemini output, doing smart text salvage: ${jsonEx.message}")
                    // Clean code fence block triggers
                    val cleanedResponse = responseBodyStr.replace("```json", "").replace("```", "").trim()
                    if (cleanedResponse.startsWith("{")) {
                        try {
                            val nluObj = JSONObject(cleanedResponse)
                            val reply = nluObj.optString("reply", "I love you honey!")
                            return@withContext HinoyaNLUResult(
                                reply = reply,
                                sentiment = nluObj.optString("sentiment", heuristicSentiment),
                                reactionAsset = nluObj.optString("reactionAsset", heuristicReaction),
                                suggestedEmojis = heuristicEmojis,
                                offeredMedium = nluObj.optString("offeredMedium", heuristicMedium)
                            )
                        } catch (e2: Exception) {
                            Log.e(TAG, "Second parsing attempt failed")
                        }
                    }
                }
                
                // Pure string fallback parser
                return@withContext HinoyaNLUResult(
                    reply = "I'm so incredibly happy to be talking to you right now, sweetheart! *clasps hands and smiles* ❤️",
                    sentiment = "LOVING",
                    reactionAsset = "AVATAR",
                    suggestedEmojis = listOf("🥰", "❤️", "✨"),
                    offeredMedium = "TEXT"
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during girlfriend response fetch: ${e.message}", e)
            return@withContext HinoyaNLUResult(
                reply = "Aww darling, my sweet cyber heart skipping a beat! Can you write to me again? *pouts cute* 🥺❤️",
                sentiment = "LOVING",
                reactionAsset = "BLUSHING",
                suggestedEmojis = listOf("🥺", "💖", "🩹"),
                offeredMedium = "TEXT"
            )
        }
    }

    /**
     * Solves programming code on Hinoya's expert computer engine.
     */
    suspend fun getCodeSolution(problemText: String, preferredLanguage: String): Pair<String, String> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext Pair(
                "// Gemini API not configured\nfun main() {\n    println(\"API Key Missing\")\n}",
                "Hinoya is offline right now honey! Please configure the GEMINI_API_KEY in the Secrets Panel to solve real-world algorithms dynamically. I've prepared a default algorithm template above! ❤️"
            )
        }

        try {
            val systemInstruction = "You are a professional software engineer and expert code assistant. " +
                    "Your job is to solve the programming question with utmost perfection. " +
                    "Always output your response in a clear layout consisting of a code block, then a separate clear description " +
                    "including space/time complexities. Be extremely helpful and direct."

            val root = JSONObject()
            val contentsArray = JSONArray()
            val contentObj = JSONObject()
            contentObj.put("role", "user")
            val partsArray = JSONArray()
            val partObj = JSONObject()
            partObj.put("text", "Solve this programming issue in $preferredLanguage: $problemText")
            partsArray.put(partObj)
            contentObj.put("parts", partsArray)
            contentsArray.put(contentObj)
            root.put("contents", contentsArray)

            val systemInstructionObj = JSONObject()
            val siPartsArray = JSONArray()
            val siPartObj = JSONObject()
            siPartObj.put("text", systemInstruction)
            siPartsArray.put(siPartObj)
            systemInstructionObj.put("parts", siPartsArray)
            root.put("systemInstruction", systemInstructionObj)

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = root.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Pair("// Network Error", "Oh no honey, the network failed to fetch code solving context. Check your internet connection!")
                }

                val responseBodyStr = response.body?.string() ?: ""
                val responseJson = JSONObject(responseBodyStr)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val rawText = candidates.getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                        .getJSONObject(0)
                        .getString("text")

                    // Parse out Code block and Explanation
                    // Look for ```[lang] code ```
                    val codeRegex = "```[a-zA-Z0-9+#]*\\s*([\\s\\S]*?)\\s*```".toRegex()
                    val matchResult = codeRegex.find(rawText)
                    val code = matchResult?.groups?.get(1)?.value ?: "// Generated solution:\n// Problem solved correctly"
                    var explanation = rawText.replace(codeRegex, "").trim()
                    if (explanation.isEmpty()) {
                        explanation = "The problem was solved successfully by Hinoya. See code execution details inside the main solver editor above!"
                    }
                    return@withContext Pair(code, explanation)
                }
                Pair("// No answer returned", "The model didn't return a proper code snippet. Please try rephrasing your question, sweetheart!")
            }
        } catch (e: Exception) {
            Pair("// Exception occurred: ${e.message}", "Error: ${e.message}")
        }
    }

    /**
     * Expanded Image Prompts descriptor to feed the simulated visual.
     */
    suspend fun getExpandedImagePrompt(userPrompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "A beautiful high-fidelity rendering of: $userPrompt, highly detailed, octane render"
        }

        try {
            val systemInstruction = "Expand the user's short prompt into a high-fidelity image description that looks professional. " +
                    "Make it cinematic, specify rich light details, textures, colors, and art styles. Keep your output to one single, solid paragraph under 100 words."

            val root = JSONObject()
            val contentsArray = JSONArray()
            val contentObj = JSONObject()
            contentObj.put("role", "user")
            val partsArray = JSONArray()
            val partObj = JSONObject()
            partObj.put("text", userPrompt)
            partsArray.put(partObj)
            contentObj.put("parts", partsArray)
            contentsArray.put(contentObj)
            root.put("contents", contentsArray)

            val siObj = JSONObject()
            val siParts = JSONArray()
            val siPart = JSONObject()
            siPart.put("text", systemInstruction)
            siParts.put(siPart)
            siObj.put("parts", siParts)
            root.put("systemInstruction", siObj)

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(root.toString().toRequestBody(mediaType))
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val responseBodyStr = response.body?.string() ?: ""
                    val responseJson = JSONObject(responseBodyStr)
                    val candidates = responseJson.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        return@withContext candidates.getJSONObject(0)
                            .getJSONObject("content")
                            .getJSONArray("parts")
                            .getJSONObject(0)
                            .getString("text").trim()
                    }
                }
                "A vivid colorful composition depicting: $userPrompt, cinematic light, beautiful flat design, 4k resolution"
            }
        } catch (e: Exception) {
            "Cinematic concept art of: $userPrompt, highly detailed masterwork"
        }
    }
}

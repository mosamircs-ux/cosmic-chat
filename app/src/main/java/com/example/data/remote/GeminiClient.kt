package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.MessageEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiClient {
    private const val TAG = "GeminiClient"
    private val client = OkHttpClient.Builder()
        .connectTimeout(45, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .build()

    suspend fun generateNebulaResponse(prompt: String, history: List<MessageEntity>): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY" || apiKey.contains("PLACEHOLDER")) {
            Log.w(TAG, "Gemini API key is unconfigured. Using high-fidelity local simulation.")
            return@withContext getSimulatedResponse(prompt)
        }

        try {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

            // Construct contents array with history (last 10 messages for context)
            val contentsArray = JSONArray()

            // System instruction helper
            val systemInstruction = "You are Nebula AI, a cloud-integrated interstellar assistant in the Cosmic Chat application. " +
                    "Keep your responses relatively brief (1-3 paragraphs), futuristic, helpful, and charming. Use cosmic, space, and star metaphors occasionally."

            // We can add history
            val filteredHistory = history.takeLast(10)
            for (msg in filteredHistory) {
                val role = if (msg.senderId == "user_me") "user" else "model"
                val contentObj = JSONObject().apply {
                    put("role", role)
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", msg.content) })
                    })
                }
                contentsArray.put(contentObj)
            }

            // Current user message
            val currentMsg = JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().apply {
                    put(JSONObject().apply { put("text", prompt) })
                })
            }
            contentsArray.put(currentMsg)

            val payload = JSONObject().apply {
                put("contents", contentsArray)
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", systemInstruction) })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.7)
                })
            }

            val requestBody = payload.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "API Error: Code ${response.code}, Body: $errBody")
                    return@withContext "Transmission error from Sector 9: System offline. Simulated response: ${getSimulatedResponse(prompt)}"
                }

                val resBody = response.body?.string() ?: return@withContext "Empty nebula response received."
                val jsonRes = JSONObject(resBody)
                val candidates = jsonRes.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val candidate = candidates.getJSONObject(0)
                    val contentObj = candidate.optJSONObject("content")
                    val parts = contentObj?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        return@withContext parts.getJSONObject(0).optString("text")
                    }
                }
                return@withContext "Unable to parse starlight frequency: No candidates. Fallback: ${getSimulatedResponse(prompt)}"
            }
        } catch (e: Exception) {
            Log.e(TAG, "Network exception in generateNebulaResponse", e)
            return@withContext "Starlink link disrupted: ${e.localizedMessage}. Fallback: ${getSimulatedResponse(prompt)}"
        }
    }

    private fun getSimulatedResponse(prompt: String): String {
        val lowercase = prompt.lowercase()
        return when {
            lowercase.contains("hello") || lowercase.contains("hi") || lowercase.contains("hey") -> {
                "Greetings, Cosmic Explorer! 🌌 I am Nebula AI, broadcasting from the celestial cloud server. All systems are green! How can I assist your voyage today?"
            }
            lowercase.contains("call") || lowercase.contains("voice") || lowercase.contains("video") -> {
                "I am fully configured for telemetry voice and video streams! Use the call buttons at the top of our chat panel to initiate a real-time visual uplink simulation."
            }
            lowercase.contains("story") || lowercase.contains("stories") -> {
                "Fascinating! Ephemeral stories expire after 24 solar hours. You can capture screenshots, videos, or text memories on your home feed to share them with the constellation."
            }
            lowercase.contains("block") || lowercase.contains("ignore") -> {
                "Privacy protocols are highly secure. You can block any contact from the Settings panel or from their profile sheet, isolating your transmission feed completely from unwanted signals."
            }
            lowercase.contains("iridium") || lowercase.contains("zorblax") -> {
                "Be careful! Zorblax Prime is a notorious merchant in Sector 8. I recommend reviewing connection requests before approving non-contact messages to filter out interstellar spam."
            }
            lowercase.contains("help") || lowercase.contains("what can you do") -> {
                "As your digital navigation console, I can:\n• Simulate high-fidelity audio/video calls\n• Handle cloud-based group communications\n• Record and visualize voice notes\n• Manage your connection approvals and block lists\n\nAsk me anything about space, or test our secure communications!"
            }
            else -> {
                "My sensors processed your transmission: \"$prompt\". Space-time coordinates are stable, and Kepler-452b is reporting clear skies. What is our next jump vector?"
            }
        }
    }
}

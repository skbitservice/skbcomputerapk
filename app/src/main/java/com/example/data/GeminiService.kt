package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    private const val MODEL_NAME = "gemini-3.5-flash"
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val mediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun getTroubleshootResponse(userPrompt: String, history: List<Pair<String, Boolean>> = emptyList()): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "API Configuration Error: Gemini API Key is missing. Please enter your GEMINI_API_KEY in the AI Studio Secrets panel."
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent?key=$apiKey"

        try {
            val root = JSONObject()
            
            // Build system instructions to set behavior
            val systemInstruction = JSONObject()
            val sysParts = JSONArray()
            sysParts.put(JSONObject().put("text", """
                You are 'SKB Computer AI Specialist' - a elite hardware diagnostics engineer.
                SKB Computer is an industry-leading repair lab and tech supplier specializing in:
                1. Laptops Repair (Dell, HP, Lenovo, Acer, ASUS, Apple MacBooks)
                2. Desktop and Gaming Custom Builds & Overclocking
                3. Precision Component Repair (Motherboard logic gate micro-soldering, Screen replacement, Liquid spill cleaning, Keyboard replacement)
                4. Local Spare Parts Sales (RAM, SSD, Batteries, Power bricks, Cooling fans, HDDs)
                5. High-integrity data recovery and corporate IT AMCs (Annual Maintenance Contracts)

                GUIDELINES:
                - Diagnose user symptoms (beeps, blue-screens, boot loops, overheating, high fan rpm, flicker, battery drains).
                - Give a maximum of 3 highly actionable, bulleted hardware checks.
                - Recommend a relevant local SKB spare-part upgrade or repair service (e.g. 'Log high diagnostics at SKB Computer for thermal paste repasting').
                - Be friendly, clear, and technically accurate. Avoid long generic intros. Focus on engineering solutions.
                - Remind them they can schedule a pickup or submit a repair ticket directly in the 'Quick Request' section of the SKB Computer App.
            """.trimIndent()))
            systemInstruction.put("parts", sysParts)
            root.put("systemInstruction", systemInstruction)

            // Compile conversation contents (including history)
            val contents = JSONArray()

            // Map history turns to contents
            for (turn in history) {
                val role = if (turn.second) "user" else "model"
                val turnContent = JSONObject()
                turnContent.put("role", role)
                val parts = JSONArray()
                parts.put(JSONObject().put("text", turn.first))
                turnContent.put("parts", parts)
                contents.put(turnContent)
            }

            // Current user instruction
            val currentTurn = JSONObject()
            currentTurn.put("role", "user")
            val currentParts = JSONArray()
            currentParts.put(JSONObject().put("text", userPrompt))
            currentTurn.put("parts", currentParts)
            contents.put(currentTurn)

            root.put("contents", contents)

            // Optional high-level configuration
            val generationConfig = JSONObject()
            generationConfig.put("temperature", 0.7)
            root.put("generationConfig", generationConfig)

            val requestBodyString = root.toString()
            Log.d(TAG, "Request payload built successfully.")

            val request = Request.Builder()
                .url(url)
                .post(requestBodyString.toRequestBody(mediaType))
                .header("Content-Type", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string()
                if (!response.isSuccessful || bodyStr == null) {
                    Log.e(TAG, "API call failed with status ${response.code}: $bodyStr")
                    return@withContext "Error: Gemini API returned status code ${response.code}. Please ensure your API key and Internet are correct."
                }

                val responseJson = JSONObject(bodyStr)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates == null || candidates.length() == 0) {
                    return@withContext "Error: The AI generated an empty response. Let's try rephrasing your device symptom."
                }

                val firstCandidate = candidates.getJSONObject(0)
                val responseContent = firstCandidate.optJSONObject("content") ?: return@withContext "Error: Parsing candidate contents failed."
                val parts = responseContent.optJSONArray("parts") ?: return@withContext "Error: Response contained no valid parts."
                
                if (parts.length() > 0) {
                    return@withContext parts.getJSONObject(0).optString("text", "No text generated.")
                } else {
                    return@withContext "No response. Please try describing your hardware symptom again."
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to call Gemini API", e)
            return@withContext "Connection Link Failed: ${e.localizedMessage}. Please check your internet connection."
        }
    }
}

package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class ScaiStep(
    val actionName: String,
    val actionDescription: String,
    val screenName: String,
    val status: String,
    val isPrivacyScreen: Boolean,
    val isPaymentScreen: Boolean
)

object GeminiClient {
    private const val TAG = "GeminiClient"
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    /**
     * Checks if a valid Gemini API key is configured.
     */
    fun isApiKeyConfigured(): Boolean {
        val key = BuildConfig.GEMINI_API_KEY
        return key.isNotEmpty() && key != "MY_GEMINI_API_KEY"
    }

    /**
     * Generates a list of steps for a given task command.
     * Uses Gemini API if configured, otherwise falls back to a clever rule-based local generator.
     */
    suspend fun generateStepsForTask(command: String): List<ScaiStep> = withContext(Dispatchers.IO) {
        if (!isApiKeyConfigured()) {
            Log.d(TAG, "Gemini API Key not set, using local rule-based generator.")
            return@withContext generateLocalSteps(command)
        }

        val key = BuildConfig.GEMINI_API_KEY
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$key"

        val prompt = """
            You are the SCAI OS AI planner. The user has requested this task on their Android phone: "$command".
            Break this task down into exactly 4 to 6 sequential steps representing SCAI opening apps, tapping, scrolling, and inputting text.
            
            Follow these rules:
            1. If the task involves spending money, ordering items, or sending transfers (e.g. "buy", "order", "book", "transfer", "send", "pay", "checkout"), the FINAL step must have isPaymentScreen = true, which halts execution for security.
            2. If the task involves accessing highly sensitive information (e.g. passwords, OTP, medical files, bank balance, security PINs, ID card), there must be a step where isPrivacyScreen = true, indicating SCAI will pause screen recording/OCR to protect privacy.
            3. Choose logical app and screen names. Keep actionName concise (2-4 words) and actionDescription under 15 words.
            
            Return JSON in this format:
            {
              "steps": [
                {
                  "actionName": "Open target app",
                  "actionDescription": "SCAI scrolls home screen and clicks target app icon",
                  "screenName": "Home Screen",
                  "status": "Scanning screen for target app...",
                  "isPrivacyScreen": false,
                  "isPaymentScreen": false
                }
              ]
            }
        """.trimIndent()

        // Construct standard Gemini generateContent request
        val requestJson = JSONObject().apply {
            put("contents", JSONArray().put(
                JSONObject().put("parts", JSONArray().put(
                    JSONObject().put("text", prompt)
                ))
            ))
            put("generationConfig", JSONObject().apply {
                put("responseMimeType", "application/json")
            })
        }

        val body = requestJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url(url)
            .post(body)
            .build()

        try {
            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                Log.e(TAG, "Gemini API error: ${response.code} ${response.message}")
                return@withContext generateLocalSteps(command)
            }

            val responseBody = response.body?.string() ?: ""
            val responseJson = JSONObject(responseBody)
            val candidates = responseJson.optJSONArray("candidates")
            val text = candidates?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?.optJSONObject(0)
                ?.optString("text") ?: ""

            if (text.isNotEmpty()) {
                val parsed = JSONObject(text)
                val stepsArray = parsed.optJSONArray("steps")
                if (stepsArray != null) {
                    val stepsList = mutableListOf<ScaiStep>()
                    for (i in 0 until stepsArray.length()) {
                        val stepObj = stepsArray.getJSONObject(i)
                        stepsList.add(
                            ScaiStep(
                                actionName = stepObj.optString("actionName", "SCAI Action"),
                                actionDescription = stepObj.optString("actionDescription", ""),
                                screenName = stepObj.optString("screenName", "Target Screen"),
                                status = stepObj.optString("status", "Executing..."),
                                isPrivacyScreen = stepObj.optBoolean("isPrivacyScreen", false),
                                isPaymentScreen = stepObj.optBoolean("isPaymentScreen", false)
                            )
                        )
                    }
                    if (stepsList.isNotEmpty()) {
                        return@withContext stepsList
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to call Gemini API, falling back to local simulation.", e)
        }

        return@withContext generateLocalSteps(command)
    }

    /**
     * Clever rule-based local generator for realistic demo tasks when offline or key is missing.
     */
    private fun generateLocalSteps(command: String): List<ScaiStep> {
        val lower = command.lowercase()
        val steps = mutableListOf<ScaiStep>()

        // Helper to check keywords
        fun containsAny(vararg keywords: String) = keywords.any { lower.contains(it) }

        val isPayment = containsAny("buy", "order", "book", "transfer", "send", "pay", "checkout", "ticket", "dinner", "pizza", "flight", "train")
        val isPrivacy = containsAny("password", "otp", "medical", "health", "secret", "bank", "balance", "login", "pin", "card", "credential", "id")

        if (containsAny("train")) {
            return listOf(
                ScaiStep("Open TrainExpress App", "Locates TrainExpress on home screen and taps it", "Home Screen", "Launching Rail Ticket App...", false, false),
                ScaiStep("Enter Route Details", "Inputs Tech City to Springfield", "Search Route", "Searching trains...", false, false),
                ScaiStep("Select Express 101", "Selects the 9:45 AM bullet train", "Select Train", "Ticket Selected.", false, false),
                ScaiStep("Input Passenger Info", "Auto-fills John Doe and passport number", "Passenger Details", "Entering passenger details...", false, false),
                ScaiStep("Secure Payment Hold", "Proceeds to payments page and triggers safety halt", "Secure Checkout", "Halted for Payment Protection. Awaiting authorization.", false, true)
            )
        } else if (containsAny("dinner", "food", "order", "pizza", "burger")) {
            return listOf(
                ScaiStep("Open Delivery App", "Locates DoorDash on home screen and opens it", "Home Screen", "Launching DoorDash...", false, false),
                ScaiStep("Find Pizza Restaurant", "SCAI searches for Gourmet Pizza Co.", "Restaurant List", "Tapping restaurant Gourmet Pizza Co.", false, false),
                ScaiStep("Add Pizza to Basket", "Adds Double Pepperoni Pizza and Diet Coke", "Gourmet Pizza Menu", "Item added to cart.", false, false),
                ScaiStep("Secure Checkout Halt", "Navigates to checkout screen and pauses for user approval", "Checkout", "Halted for Payment Protection. Awaiting authorization.", false, true)
            )
        } else if (containsAny("flight", "plane", "travel")) {
            return listOf(
                ScaiStep("Open FlightFinder", "Locates FlightFinder on home screen and launches", "Home Screen", "Launching FlightFinder...", false, false),
                ScaiStep("Search Flights", "Inputs flight from Tech City to Paris", "Search Flights", "Comparing flight fares...", false, false),
                ScaiStep("Select Flight AF102", "Selects best flight for $450", "Flight Results", "Flight Selected.", false, false),
                ScaiStep("Fill Passenger Details", "Fills passenger name, date of birth, and email", "Passenger Info", "Auto-filling data...", false, false),
                ScaiStep("Secure Checkout Hold", "Navigates to payment portal and triggers security halt", "Payment Portal", "Halted for Payment Protection. Awaiting authorization.", false, true)
            )
        } else if (containsAny("transfer", "send", "pay")) {
            return listOf(
                ScaiStep("Open Secure Bank App", "Locates and opens Tech Bank App", "Home Screen", "Opening Bank App...", false, false),
                ScaiStep("Authenticate Login", "Auto-fills passcode securely (Privacy protected)", "Login Page", "Logging in securely...", true, false),
                ScaiStep("Find Contact Mom", "Searches list of registered payees for 'Mom'", "Payees List", "Found contact 'Mom'.", false, false),
                ScaiStep("Input Amount $50", "Enters $50.00 to transfer", "Transfer Details", "Amount entered.", false, false),
                ScaiStep("Secure Transfer Halt", "Navigates to final verification screen", "Secure Verification", "Halted for Payment Protection. Awaiting authorization.", false, true)
            )
        } else if (isPrivacy) {
            return listOf(
                ScaiStep("Open File Manager", "Locates system File Manager and opens it", "Home Screen", "Opening File Manager...", false, false),
                ScaiStep("Open Documents Folder", "SCAI navigates to the Secure Vault folder", "File Directory", "Entering documents...", false, false),
                ScaiStep("Access Confidential File", "Taps medical_record.pdf", "Documents Viewer", "Loading file. Sensitive document marker detected.", false, false),
                ScaiStep("Trigger Privacy Shield", "Recognizes sensitive document. Disabling screen capture/logging.", "Confidential Document Screen", "Privacy Screen detected. Pausing screen analysis.", true, false),
                ScaiStep("Complete File Access", "User reviews the document with screen recording paused", "Document Viewer", "SCAI running in local restricted privacy mode.", false, false)
            )
        } else {
            // General task simulation
            val words = command.split(" ")
            val keyword = if (words.size > 1) words.takeLast(2).joinToString(" ") else command
            return listOf(
                ScaiStep("Search for app", "Locates application related to '$keyword'", "Home Screen", "Scanning home screen for related apps...", false, false),
                ScaiStep("Launch App", "Launches the best matching helper app", "Splash Screen", "Opening application...", false, false),
                ScaiStep("Analyze Screen Layout", "Performs screen analysis (OCR/Hierarchical layout parsing)", "App Main Screen", "Analyzing visual components. Detected text fields & buttons.", false, false),
                ScaiStep("Auto-Perform Task", "Inputs parameters for '$keyword'", "Action Screen", "Completing steps automatically...", isPrivacy, isPayment)
            )
        }
    }
}

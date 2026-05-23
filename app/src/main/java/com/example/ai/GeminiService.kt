package com.example.ai

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.Commitment
import com.example.data.model.Transaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun getFinancialAdvice(
        userMessage: String,
        history: List<Pair<String, Boolean>>, // Pair of message to isUser
        transactions: List<Transaction>,
        commitments: List<Commitment>
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Kunci API Gemini tidak dikesan. Sila tetapkan kunci API dalam panel Secrets di AI Studio."
        }

        val url = "$BASE_URL?key=$apiKey"

        // Format summary of current data
        val totalIncome = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
        val totalExpense = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
        val totalCapital = transactions.filter { it.type == "CAPITAL" }.sumOf { it.amount }
        val totalWithdrawal = transactions.filter { it.type == "WITHDRAWAL" }.sumOf { it.amount }

        val netProfit = totalIncome - totalExpense
        val totalCashIn = totalIncome + totalCapital
        val totalCashOut = totalExpense + totalWithdrawal
        val netCashFlow = totalCashIn - totalCashOut

        val pendingReceivables = commitments.filter { it.isIncoming && it.status == "PENDING" }.sumOf { it.amount }
        val pendingPayables = commitments.filter { !it.isIncoming && it.status == "PENDING" }.sumOf { it.amount }

        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

        val transactionsSummary = if (transactions.isEmpty()) {
            "- Tiada transaksi direkodkan lagi."
        } else {
            transactions.take(20).joinToString("\n") { tx ->
                val dateStr = dateFormat.format(Date(tx.date))
                "- [$dateStr] ${tx.type} (${tx.category}): RM${String.format("%.2f", tx.amount)} - ${tx.description} via ${tx.paymentMethod}"
            }
        }

        val commitmentsSummary = if (commitments.isEmpty()) {
            "- Tiada komitmen direkodkan lagi."
        } else {
            commitments.take(20).joinToString("\n") { c ->
                val typeStr = if (c.isIncoming) "Belum Terima (Receivable)" else "Belum Bayar (Payable)"
                val dateStr = dateFormat.format(Date(c.dueDate))
                "- [$dateStr] RM${String.format("%.2f", c.amount)} [${c.status}] - ${c.name} ($typeStr)"
            }
        }

        val systemInstructionText = """
            Anda adalah AI Akauntan Pintar, seorang penganalisis kewangan dan akauntan perniagaan yang sangat profesional, pintar, dan mesra.
            Tugas anda adalah membantu pengguna menguruskan kewangan perniagaan mereka, menjejaki lejar, untung rugi, aliran tunai, serta komitmen.
            Sentiasa balas dalam Bahasa Melayu yang sopan, tersusun, profesional, dan padat. Gunakan format Markdown yang menarik (contohnya bullet points, bold text).

            Berikut adalah STATUS KEWANGAN semasa perniagaan pengguna:
            
            RINGKASAN UTAMA:
            * Jumlah Pendapatan (Income): RM${String.format("%.2f", totalIncome)}
            * Jumlah Perbelanjaan (Expense): RM${String.format("%.2f", totalExpense)}
            * Untung/Rugi Bersih (Net Profit/Loss): RM${String.format("%.2f", netProfit)}
            * Suntikan Modal (Capital Injected): RM${String.format("%.2f", totalCapital)}
            * Ambilan Pemilik (Withdrawals): RM${String.format("%.2f", totalWithdrawal)}
            
            RINGKASAN ALIRAN TUNAI:
            * Jumlah Aliran Tunai Masuk: RM${String.format("%.2f", totalCashIn)}
            * Jumlah Aliran Tunai Keluar: RM${String.format("%.2f", totalCashOut)}
            * Lebihan Aliran Tunai Bersih (Net Cash Flow): RM${String.format("%.2f", netCashFlow)}

            RINGKASAN KOMITMEN / BIL:
            * Akauntan Belum Terima (Belum Selesai): RM${String.format("%.2f", pendingReceivables)}
            * Akauntan Belum Bayar (Belum Selesai): RM${String.format("%.2f", pendingPayables)}

            SENARAI REKOD TRANSAKSI TERAKHIR (sehingga 20 rekod):
            $transactionsSummary

            SENARAI KOMITMEN DAN STATUS PEMBAYARAN (sehingga 20 rekod):
            $commitmentsSummary

            Sila bantu pengguna menganalisis akaun mereka jika ditanya, cadangkan cara optimisasi perbelanjaan, atau jawab soalan umum tentang perniagaan dan perakaunan mengikut prinsip double-entry atau perancangan aliran tunai yang kukuh.
        """.trimIndent()

        try {
            val root = JSONObject()

            // System Instruction
            val systemInstruction = JSONObject()
            val systemParts = JSONArray()
            val systemPart = JSONObject()
            systemPart.put("text", systemInstructionText)
            systemParts.put(systemPart)
            systemInstruction.put("parts", systemParts)
            root.put("systemInstruction", systemInstruction)

            // Contents (History + User message)
            val contentsArray = JSONArray()

            // Add history
            for (h in history) {
                val turnContent = JSONObject()
                turnContent.put("role", if (h.second) "user" else "model")
                val partsArr = JSONArray()
                val pt = JSONObject()
                pt.put("text", h.first)
                partsArr.put(pt)
                turnContent.put("parts", partsArr)
                contentsArray.put(turnContent)
            }

            // Add current message
            val currentTurn = JSONObject()
            currentTurn.put("role", "user")
            val currentParts = JSONArray()
            val cpt = JSONObject()
            cpt.put("text", userMessage)
            currentParts.put(cpt)
            currentTurn.put("parts", currentParts)
            contentsArray.put(currentTurn)

            root.put("contents", contentsArray)

            // Create generationConfig to set temperature or formatted output
            val generationConfig = JSONObject()
            generationConfig.put("temperature", 0.7)
            root.put("generationConfig", generationConfig)

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = root.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "Unsuccessful response from Gemini: Code ${response.code}, Body: $errBody")
                    return@withContext "Ralat: Gagal menghubungi AI Akauntan (Kod ${response.code}). Sila pastikan API Key anda betul."
                }

                val responseString = response.body?.string() ?: ""
                val responseJson = JSONObject(responseString)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val contentObj = firstCandidate.optJSONObject("content")
                    if (contentObj != null) {
                        val partsArr = contentObj.optJSONArray("parts")
                        if (partsArr != null && partsArr.length() > 0) {
                            return@withContext partsArr.getJSONObject(0).optString("text", "Tiada jawapan bertulis dikesan.")
                        }
                    }
                }
                return@withContext "Gagal mendapatkan maklum balas daripada AI Akauntan."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during call to Gemini API: ${e.message}", e)
            return@withContext "Ralat rangkaian: Gagal berhubung dengan AI Akauntan. Sila pastikan peranti mempunyai akses internet."
        }
    }
}

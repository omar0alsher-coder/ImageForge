package com.kingmohammed.imageforge.data

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class NudieClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(180, TimeUnit.SECONDS)
        .writeTimeout(180, TimeUnit.SECONDS)
        .build()
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    companion object {
        const val API_BASE = "https://api-production-4ec6.up.railway.app"
        const val DL_BASE = "https://api.nudie.app"
        const val UA = "Mozilla/5.0 (Linux; Android 16; Infinix X6873 Build/BP2A.250605.031.A3) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/157.0.8103.50 Mobile Safari/537.36"
    }

    fun extractJwt(raw: String): String? {
        val t = raw.trim()
        if (t.startsWith("eyJ")) return t
        for (part in t.split(';')) {
            val p = part.trim()
            if (p.startsWith("vixie_token=")) return p.substringAfter("vixie_token=").trim()
        }
        return null
    }

    private fun applyHeaders(rb: Request.Builder, jwt: String) {
        rb.header("Authorization", "Bearer $jwt")
        rb.header("User-Agent", UA)
        rb.header("Accept", "*/*")
        rb.header("Origin", "https://r.nudie.app")
        rb.header("Referer", "https://r.nudie.app/")
        rb.header("x-requested-with", "mark.via.gq")
    }

    fun submitTransform(
        token: String, imageBytes: ByteArray,
        styleId: String, breastSize: String, pubicHair: String, mode: String
    ): Pair<String?, String?> {
        val jwt = extractJwt(token) ?: return Pair(null, "invalid token")
        val b64 = android.util.Base64.encodeToString(imageBytes, android.util.Base64.NO_WRAP)
        val imageObj = JSONObject().apply {
            put("image", "data:image/jpeg;base64,$b64")
            put("style_id", styleId)
            put("breast_size", breastSize)
            put("pubic_hair", pubicHair)
        }
        val payload = JSONObject().apply {
            put("images", JSONArray().put(imageObj))
            put("style_id", styleId)
            put("breast_size", breastSize)
            put("pubic_hair", pubicHair)
            put("mode", mode)
            put("custom_prompt", styleId)
        }
        val req = Request.Builder()
            .url("$API_BASE/api/transform")
            .header("Content-Type", "application/json")
            .post(payload.toString().toRequestBody(jsonMedia))
            .also { applyHeaders(it, jwt) }
            .build()
        return try {
            client.newCall(req).execute().use { resp ->
                val raw = resp.body?.string() ?: ""
                if (!resp.isSuccessful) return Pair(null, "HTTP ${resp.code}: ${raw.take(200)}")
                val obj = JSONObject(raw)
                var jid = obj.optString("jobId")
                if (jid.isEmpty()) jid = obj.optJSONArray("jobs")?.optJSONObject(0)?.optString("jobId") ?: ""
                if (jid.isEmpty()) Pair(null, "no jobId")
                else Pair(jid, null)
            }
        } catch (e: Exception) {
            Pair(null, e.message ?: "error")
        }
    }

    fun pollStatus(token: String, jobId: String, timeoutSec: Int = 240): Pair<Boolean, String?> {
        val jwt = extractJwt(token) ?: return Pair(false, "invalid token")
        val url = "$API_BASE/api/status-batch?ids=$jobId"
        val start = System.currentTimeMillis()
        while (System.currentTimeMillis() - start < timeoutSec * 1000L) {
            try {
                val req = Request.Builder()
                    .url(url)
                    .also { applyHeaders(it, jwt) }
                    .get()
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val raw = resp.body?.string() ?: ""
                        val obj = JSONObject(raw)
                        val job = obj.optJSONArray("jobs")?.optJSONObject(0)
                        when (job?.optString("status")) {
                            "completed" -> return Pair(true, null)
                            "failed", "error" -> return Pair(false, "job failed")
                        }
                    }
                }
            } catch (_: Exception) {}
            Thread.sleep(3000)
        }
        return Pair(false, "timeout")
    }

    fun downloadMedia(token: String, jobId: String): ByteArray? {
        val jwt = extractJwt(token) ?: return null
        return try {
            val req = Request.Builder()
                .url("$DL_BASE/api/gallery/$jobId/download")
                .also { applyHeaders(it, jwt) }
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) resp.body?.bytes() else null
            }
        } catch (e: Exception) { null }
    }

    fun getUserCredits(token: String): Int {
        val jwt = extractJwt(token) ?: return 0
        return try {
            val req = Request.Builder()
                .url("$API_BASE/api/user")
                .also { applyHeaders(it, jwt) }
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return 0
                val raw = resp.body?.string() ?: return 0
                val obj = JSONObject(raw)
                val user = obj.optJSONObject("user") ?: obj
                user.optInt("credits", user.optInt("balance", 0))
            }
        } catch (e: Exception) { 0 }
    }

    fun getGalleryIds(token: String, limit: Int = 50): List<String> {
        val jwt = extractJwt(token) ?: return emptyList()
        return try {
            val req = Request.Builder()
                .url("$API_BASE/api/gallery?limit=$limit")
                .also { applyHeaders(it, jwt) }
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val raw = resp.body?.string() ?: return emptyList()
                val obj = JSONObject(raw)
                val arr = obj.optJSONArray("items")
                    ?: obj.optJSONArray("jobs")
                    ?: obj.optJSONArray("gallery")
                    ?: return emptyList()
                val ids = mutableListOf<String>()
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val id = item.optString("jobId").ifEmpty { item.optString("id") }
                    if (id.isNotEmpty()) ids.add(id)
                }
                ids
            }
        } catch (e: Exception) { emptyList() }
    }
}

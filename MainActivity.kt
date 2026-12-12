package com.example.nvidiamobilechat

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private lateinit var apiKey: EditText
    private lateinit var model: EditText
    private lateinit var prompt: EditText
    private lateinit var transcript: TextView
    private lateinit var send: Button
    private val messages = JSONArray()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 16)
            setBackgroundColor(Color.rgb(18, 22, 29))
        }
        fun label(text: String) = TextView(this).apply {
            this.text = text; textSize = 20f; setTextColor(Color.WHITE)
            setPadding(0, 8, 0, 8)
        }
        root.addView(label("NVIDIA AI Chat"))
        apiKey = EditText(this).apply {
            hint = "NVIDIA API Key"; setSingleLine(true)
            inputType = android.text.InputType.TYPE_CLASS_TEXT
        }
        apiKey.inputType =  android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        root.addView(apiKey)
        model = EditText(this).apply {
            setText("meta/llama-3.1-70b-instruct")
            hint = "Model ID"; setSingleLine(true)
        }
        root.addView(model)
        transcript = TextView(this).apply {
            text = "대화를 시작해 주세요.\n"
            textSize = 16f; setTextColor(Color.WHITE)
        }
        val scroll = ScrollView(this)
        scroll.addView(transcript)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        prompt = EditText(this).apply { hint = "메시지를 입력하세요"; setTextColor(Color.WHITE) }
        root.addView(prompt)
        send = Button(this).apply { text = "보내기" }
        root.addView(send)
        send.setOnClickListener { submit(scroll) }
        setContentView(root)
    }

    private fun submit(scroll: ScrollView) {
        val key = apiKey.text.toString().trim()
        val text = prompt.text.toString().trim()
        val modelId = model.text.toString().trim()
        if (key.isEmpty() || text.isEmpty() || modelId.isEmpty()) {
            Toast.makeText(this, "API 키, 모델, 메시지를 입력해 주세요.", Toast.LENGTH_SHORT).show()
            return
        }
        prompt.setText("")
        append("나", text)
        messages.put(JSONObject().put("role", "user").put("content", text))
        send.isEnabled = false
        thread {
            var answer = ""
            var error: String? = null
            try {
                val conn = (URL("https://integrate.api.nvidia.com/v1/chat/completions").openConnection() as HttpURLConnection)
                conn.requestMethod = "POST"
                conn.connectTimeout = 20000; conn.readTimeout = 60000
                conn.setRequestProperty("Authorization", "Bearer $key")
                conn.setRequestProperty("Content-Type", "application/json")
                conn.doOutput = true
                val body = JSONObject().put("model", modelId).put("messages", messages).put("temperature", 0.7).put("max_tokens", 1024)
                conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
                val response = stream.bufferedReader().use { it.readText() }
                if (conn.responseCode !in 200..299) throw Exception("HTTP ${conn.responseCode}: $response")
                answer = JSONObject(response).getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
                messages.put(JSONObject().put("role", "assistant").put("content", answer))
            } catch (e: Exception) { error = e.message ?: "요청 실패" }
            runOnUiThread {
                if (error != null) append("오류", error!!) else append("NVIDIA AI", answer)
                send.isEnabled = true
                scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
            }
        }
    }
    private fun append(who: String, text: String) {
        transcript.append("\n$who\n$text\n")
    }
}

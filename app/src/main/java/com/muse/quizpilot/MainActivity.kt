package com.muse.quizpilot

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private lateinit var browser: WebView
    private lateinit var address: EditText
    private lateinit var question: EditText
    private lateinit var answer: TextView
    private lateinit var backend: EditText

    private val bg = Color.rgb(14, 17, 25)
    private val panel = Color.rgb(26, 31, 43)
    private val accent = Color.rgb(117, 105, 255)
    private val white = Color.rgb(242, 244, 250)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(14, 14, 14, 10)
        }

        val heading = TextView(this).apply {
            text = "QUIZPILOT  ·  AI STUDY BROWSER"
            textSize = 18f
            setTextColor(white)
            setPadding(4, 8, 4, 12)
        }
        page.addView(heading)

        address = edit("https://forms.google.com", "Website address")
        page.addView(address, matchWrap())
        val nav = row()
        nav.addView(button("OPEN") { openPage() }, weighted())
        nav.addView(button("BACK") { if (::browser.isInitialized && browser.canGoBack()) browser.goBack() }, weighted())
        nav.addView(button("FORWARD") { if (::browser.isInitialized && browser.canGoForward()) browser.goForward() }, weighted())
        page.addView(nav)

        browser = WebView(this).apply {
            setBackgroundColor(Color.WHITE)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
        }
        page.addView(browser, LinearLayout.LayoutParams(-1, 0, 1.15f))

        val divider = TextView(this).apply {
            text = "AI QUESTION HELPER"
            textSize = 14f
            setTextColor(white)
            setPadding(2, 12, 2, 8)
        }
        page.addView(divider)

        backend = edit("", "Backend URL (https://your-server.example)")
        page.addView(backend, matchWrap())

        question = edit("", "Paste a question and its answer choices here")
        question.minLines = 2
        page.addView(question, matchWrap())

        val actions = row()
        actions.addView(button("GET EXPLANATION") { askAi() }, LinearLayout.LayoutParams(0, -2, 2f))
        actions.addView(button("COPY") { copyAnswer() }, LinearLayout.LayoutParams(0, -2, 1f))
        page.addView(actions)

        answer = TextView(this).apply {
            text = "Your explanation and suggested answer will appear here."
            textSize = 14f
            setTextColor(white)
            setPadding(12, 12, 12, 12)
            setBackgroundColor(panel)
        }
        page.addView(ScrollView(this).apply { addView(answer) },
            LinearLayout.LayoutParams(-1, 0, 0.75f))

        setContentView(page)
        openPage()
    }

    private fun edit(value: String, hintText: String) = EditText(this).apply {
        setText(value); hint = hintText; textSize = 14f; setTextColor(white)
        setHintTextColor(Color.LTGRAY); setSingleLine(true)
        setPadding(12, 8, 12, 8)
        setBackgroundColor(panel)
    }

    private fun row() = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 7 }
    private fun weighted() = LinearLayout.LayoutParams(0, -2, 1f)

    private fun button(label: String, action: () -> Unit) = Button(this).apply {
        text = label; textSize = 11f; setTextColor(Color.WHITE)
        setBackgroundColor(accent); setOnClickListener { action() }
    }

    private fun openPage() {
        var target = address.text.toString().trim()
        if (target.isEmpty()) target = "https://forms.google.com"
        if (!target.startsWith("https://") && !target.startsWith("http://")) target = "https://$target"
        browser.loadUrl(target)
    }

    private fun askAi() {
        val endpoint = backend.text.toString().trim().trimEnd('/')
        val prompt = question.text.toString().trim()
        if (endpoint.isEmpty()) { toast("Enter your backend URL first."); return }
        if (prompt.isEmpty()) { toast("Paste a question first."); return }
        answer.text = "Thinking…"
        thread {
            try {
                val conn = (URL("$endpoint/answer").openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"; connectTimeout = 20000; readTimeout = 60000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                }
                conn.outputStream.use { it.write(JSONObject().put("question", prompt).toString().toByteArray()) }
                val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
                val body = stream.bufferedReader().use { it.readText() }
                val result = JSONObject(body).optString("answer", body)
                runOnUiThread { answer.text = result }
                conn.disconnect()
            } catch (e: Exception) {
                runOnUiThread { answer.text = "Connection error: ${e.message}\nCheck your backend URL and internet connection." }
            }
        }
    }

    private fun copyAnswer() {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("QuizPilot answer", answer.text))
        toast("Copied.")
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

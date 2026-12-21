package com.mototube.app.ui

import android.annotation.SuppressLint
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.mototube.app.data.AuthManager
import com.mototube.app.data.YouTubeApi
import com.mototube.app.databinding.ActivityGoogleLoginBinding
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GoogleLoginActivity : AppCompatActivity() {

    private lateinit var b: ActivityGoogleLoginBinding
    private var autoFetchLiveKeys = false
    private var foundStreamKey = ""
    private var foundVideoId = ""
    private var scanJob: Job? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityGoogleLoginBinding.inflate(layoutInflater)
        setContentView(b.root)

        autoFetchLiveKeys = intent.getBooleanExtra("autoFetchLiveKeys", false)
        val startUrl = intent.getStringExtra("url")
            ?: if (autoFetchLiveKeys) {
                "https://studio.youtube.com/channel/UC/livestreaming"
            } else {
                "https://accounts.google.com/ServiceLogin?service=youtube&continue=https://m.youtube.com/"
            }
        val customTitle = intent.getStringExtra("title")
        if (!customTitle.isNullOrBlank()) {
            b.tvLoginTitle.text = customTitle
        }

        b.btnLoginBack.setOnClickListener { finish() }
        b.btnLoginDone.setOnClickListener {
            if (autoFetchLiveKeys) {
                checkClipboardForKeys()
                returnLiveKeysAndFinish()
            } else {
                captureCookiesAndFinish(showToast = true)
            }
        }

        val cm = CookieManager.getInstance()
        cm.setAcceptCookie(true)
        cm.setAcceptThirdPartyCookies(b.webViewLogin, true)

        b.webViewLogin.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            useWideViewPort = true
            loadWithOverviewMode = true
            // Desktop Chrome UA for YouTube Studio Live Control Room so Stream Key & Share URL load
            userAgentString = if (autoFetchLiveKeys) {
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
            } else {
                "Mozilla/5.0 (Linux; Android 10; Pixel 4) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
            }
        }

        if (autoFetchLiveKeys) {
            b.webViewLogin.addJavascriptInterface(LiveStudioBridge(), "MotoTubeBridge")
        }

        b.webViewLogin.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                b.pbLogin.visibility = if (newProgress < 100) View.VISIBLE else View.GONE
            }
        }

        b.webViewLogin.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                return false
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (url == null) return

                if (autoFetchLiveKeys && url.contains("studio.youtube.com")) {
                    // Extract videoId straight from Studio URL if present: /video/<11-char>/livestreaming
                    Regex("/video/([a-zA-Z0-9_-]{11})").find(url)?.groupValues?.getOrNull(1)?.let { vid ->
                        foundVideoId = vid
                    }
                    startStudioAutoScanner()
                } else if (!autoFetchLiveKeys && url.contains("youtube.com") && !url.contains("accounts.google.com")) {
                    val cookie = CookieManager.getInstance().getCookie("https://www.youtube.com") ?: ""
                    if (cookie.contains("SAPISID=") || cookie.contains("__Secure-3PAPISID=")) {
                        AuthManager.saveCookie(this@GoogleLoginActivity, cookie)
                        if (intent.getStringExtra("url") == null) {
                            Toast.makeText(
                                this@GoogleLoginActivity,
                                "Вход в YouTube выполнен! Персональная лента активна.",
                                Toast.LENGTH_LONG
                            ).show()
                            setResult(RESULT_OK)
                            finish()
                        }
                    }
                }
            }
        }

        b.webViewLogin.loadUrl(startUrl)
    }

    private fun startStudioAutoScanner() {
        if (scanJob?.isActive == true) return
        scanJob = lifecycleScope.launch {
            while (isActive && (foundStreamKey.isBlank() || foundVideoId.isBlank())) {
                b.webViewLogin.evaluateJavascript(
                    """
                    (function(){
                      try {
                        var keyRe = /\b[a-z0-9]{4}-[a-z0-9]{4}-[a-z0-9]{4}-[a-z0-9]{4}(?:-[a-z0-9]{4})?\b/;
                        var foundKey = '';
                        var foundVid = '';

                        // 1) Check URL for /video/<id>
                        var mUrl = location.href.match(/\/video\/([a-zA-Z0-9_-]{11})/);
                        if (mUrl) foundVid = mUrl[1];

                        // 2) Scan inputs (stream key is often inside an input value even when type=password)
                        var inputs = document.querySelectorAll('input');
                        for (var i = 0; i < inputs.length; i++) {
                          var val = (inputs[i].value || '').trim();
                          if (!foundKey && keyRe.test(val)) {
                            foundKey = val.match(keyRe)[0];
                          }
                          if (!foundVid) {
                            var vm = val.match(/(?:youtu\.be\/|youtube\.com\/(?:live\/|watch\?v=))([a-zA-Z0-9_-]{11})/);
                            if (vm) foundVid = vm[1];
                          }
                        }

                        // 3) Scan links & visible text for video link or key
                        if (!foundVid) {
                          var links = document.querySelectorAll('a[href]');
                          for (var j = 0; j < links.length; j++) {
                            var href = links[j].href || '';
                            var lm = href.match(/(?:youtu\.be\/|youtube\.com\/(?:live\/|watch\?v=))([a-zA-Z0-9_-]{11})/);
                            if (lm) { foundVid = lm[1]; break; }
                          }
                        }

                        if (!foundKey) {
                          var txt = document.body ? document.body.innerText : '';
                          var km = txt.match(keyRe);
                          if (km) foundKey = km[0];
                        }

                        if (foundKey || foundVid) {
                          MotoTubeBridge.onLiveData(foundKey, foundVid);
                        }
                      } catch(e) {}
                    })();
                    """.trimIndent(),
                    null
                )
                delay(1500L)
            }
        }
    }

    private fun checkClipboardForKeys() {
        runCatching {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clipText = cm.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString()?.trim() ?: ""
            if (clipText.isBlank()) return
            val keyRe = Regex("\\b[a-z0-9]{4}-[a-z0-9]{4}-[a-z0-9]{4}-[a-z0-9]{4}(?:-[a-z0-9]{4})?\\b")
            if (foundStreamKey.isBlank()) {
                keyRe.find(clipText)?.value?.let { foundStreamKey = it }
            }
            if (foundVideoId.isBlank()) {
                YouTubeApi.extractVideoId(clipText)?.let { foundVideoId = it }
            }
        }
    }

    private fun returnLiveKeysAndFinish() {
        val cookie = CookieManager.getInstance().getCookie("https://www.youtube.com") ?: ""
        if (cookie.isNotBlank()) AuthManager.saveCookie(this, cookie)
        val data = Intent().apply {
            putExtra("streamKey", foundStreamKey)
            putExtra("videoId", foundVideoId)
        }
        setResult(RESULT_OK, data)
        finish()
    }

    inner class LiveStudioBridge {
        @JavascriptInterface
        fun onLiveData(key: String?, vid: String?) {
            val k = key?.trim() ?: ""
            val v = vid?.trim() ?: ""
            var updated = false
            if (k.isNotBlank() && foundStreamKey.isBlank()) {
                foundStreamKey = k
                updated = true
            }
            if (v.isNotBlank() && foundVideoId.isBlank()) {
                foundVideoId = v
                updated = true
            }
            if (updated) {
                runOnUiThread {
                    val status = buildList {
                        if (foundStreamKey.isNotBlank()) add("Ключ ✓")
                        if (foundVideoId.isNotBlank()) add("Чат ✓")
                    }.joinToString(" • ")
                    b.tvLoginTitle.text = "YouTube Studio ($status)"
                    if (foundStreamKey.isNotBlank() && foundVideoId.isNotBlank()) {
                        Toast.makeText(
                            this@GoogleLoginActivity,
                            "✓ Ключ стрима и ID чата подтянуты автоматически!",
                            Toast.LENGTH_LONG
                        ).show()
                        returnLiveKeysAndFinish()
                    }
                }
            }
        }
    }

    private fun captureCookiesAndFinish(showToast: Boolean) {
        val cookie = CookieManager.getInstance().getCookie("https://www.youtube.com")
            ?: CookieManager.getInstance().getCookie("https://m.youtube.com")
            ?: ""
        if (cookie.isNotBlank()) {
            AuthManager.saveCookie(this, cookie)
            if (showToast) {
                val msg = if (AuthManager.isLoggedIn(this)) {
                    "Аккаунт YouTube подключён!"
                } else {
                    "Сессия сохранена (войдите в Google для полной авторизации)"
                }
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
            setResult(RESULT_OK)
        }
        finish()
    }

    override fun onDestroy() {
        scanJob?.cancel()
        b.webViewLogin.destroy()
        super.onDestroy()
    }
}

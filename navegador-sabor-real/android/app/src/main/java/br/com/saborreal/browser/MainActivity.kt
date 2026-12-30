package br.com.saborreal.browser

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var web: WebView

    private val pluginScript = """
        (function(){
          if (window.__saborRealPluginInstalled) return;
          window.__saborRealPluginInstalled = true;
          function addTool(){
            if (document.getElementById('sabor-real-tool')) return;
            var host = document.querySelector('#main header') || document.querySelector('header');
            if (!host) return;
            var button = document.createElement('button');
            button.id = 'sabor-real-tool';
            button.type = 'button';
            button.textContent = 'Organizar pedido';
            button.style.cssText = 'margin:6px 10px;padding:9px 12px;border:0;border-radius:9px;background:#087e59;color:white;font-weight:700;font-size:12px;z-index:999999;cursor:pointer';
            button.addEventListener('click', function(){
              var selected = (window.getSelection && window.getSelection().toString()) || '';
              window.SaborRealBridge.openOrganizer(selected);
            });
            host.appendChild(button);
          }
          addTool();
          new MutationObserver(addTool).observe(document.documentElement,{childList:true,subtree:true});
        })();
    """.trimIndent()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(7, 94, 84)
        window.navigationBarColor = Color.BLACK

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
        }
        val header = TextView(this).apply {
            text = "SABOR REAL CONNECT  ·  TESTE DE COMPATIBILIDADE"
            textSize = 12f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(7, 94, 84))
            setPadding(14, 15, 14, 15)
        }
        root.addView(header, LinearLayout.LayoutParams(-1, -2))

        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.databaseEnabled = true
        web.settings.loadsImagesAutomatically = true
        web.settings.useWideViewPort = true
        web.settings.loadWithOverviewMode = true
        web.settings.javaScriptCanOpenWindowsAutomatically = true
        web.settings.setSupportMultipleWindows(false)
        web.settings.userAgentString =
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true)
        web.addJavascriptInterface(SaborRealBridge(), "SaborRealBridge")
        web.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (url?.startsWith("https://web.whatsapp.com") == true) {
                    view?.evaluateJavascript(pluginScript, null)
                }
            }
        }
        web.webChromeClient = WebChromeClient()
        root.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)

        if (savedInstanceState == null) {
            web.loadUrl("https://web.whatsapp.com/")
        } else {
            web.restoreState(savedInstanceState)
        }
    }

    inner class SaborRealBridge {
        @JavascriptInterface
        fun openOrganizer(selectedText: String?) {
            runOnUiThread { showOrganizer(selectedText.orEmpty()) }
        }
    }

    private fun showOrganizer(initialText: String) {
        val input = EditText(this).apply {
            setText(initialText)
            hint = "Selecione texto no WhatsApp Web ou cole as mensagens aqui"
            minLines = 5
            maxLines = 12
            setPadding(18, 14, 18, 14)
        }
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 8, 20, 4)
            addView(TextView(this@MainActivity).apply {
                text = "Confira as mensagens recebidas. Esta versão de teste não envia nada automaticamente."
                textSize = 13f
            })
            addView(input, LinearLayout.LayoutParams(-1, -2))
        }
        AlertDialog.Builder(this)
            .setTitle("Organizador Sabor Real")
            .setView(panel)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Copiar texto") { _, _ ->
                val text = input.text.toString().trim()
                if (text.isNotEmpty()) {
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Mensagens para organizar", text))
                    Toast.makeText(this, "Texto copiado para a próxima etapa.", Toast.LENGTH_LONG).show()
                }
            }
            .show()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        web.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::web.isInitialized) web.destroy()
        super.onDestroy()
    }
}

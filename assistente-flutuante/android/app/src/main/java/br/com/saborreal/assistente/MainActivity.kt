package br.com.saborreal.assistente

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.webkit.CookieManager
import java.net.URLEncoder
import org.json.JSONTokener
import android.widget.Toast

class MainActivity : Activity() {
    companion object {
        private const val DEFAULT_PROMPT = "Organize este pedido do cliente do Hortifruti Sabor Real.\\n\\nSepare frutas, verduras, legumes e outros; mantenha quantidades; não invente itens; preserve observações; use • nas listas e UN para unidades.\\n\\nMENSAGENS DO CLIENTE:\\n{PEDIDO}"
    }
    private lateinit var source: EditText
    private lateinit var result: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!handleIncomingIntent(intent)) routeIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (!handleIncomingIntent(intent)) routeIntent(intent)
    }

    private fun routeIntent(incoming: Intent) {
        when {
            incoming.getBooleanExtra("open_quick_replies", false) -> showQuickReplies()
            incoming.getBooleanExtra("open_settings", false) -> showSettings()
            incoming.getBooleanExtra("open_organizer", false) -> {
                showOrganizer()
                if (incoming.getBooleanExtra("import_clipboard", false)) pasteClipboard(showMessage = false)
            }
            else -> showHome()
        }
    }

    private fun handleIncomingIntent(incoming: Intent): Boolean {
        val sharedText = when (incoming.action) {
            Intent.ACTION_SEND -> if (incoming.type == "text/plain") incoming.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString() else null
            Intent.ACTION_PROCESS_TEXT -> incoming.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()
            else -> null
        }
        if (sharedText.isNullOrBlank()) return false
        showOrganizer()
        source.setText(sharedText)
        source.setSelection(source.text.length)
        return true
    }

    private fun setScreen(content: LinearLayout) {
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(content, ViewGroup.LayoutParams(-1, -2))
        }
        setContentView(scroll)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun baseLayout(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(18), dp(20), dp(20))
        setBackgroundColor(Color.rgb(246, 250, 247))
    }

    private fun title(text: String, size: Float = 23f) = TextView(this).apply {
        this.text = text
        textSize = size
        setTextColor(Color.rgb(18, 55, 39))
        setPadding(0, dp(8), 0, dp(10))
    }

    private fun button(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text
        isAllCaps = false
        setOnClickListener { action() }
    }

    private fun showHome() {
        val root = baseLayout()
        root.addView(title("Sabor Real Assistente"))
        root.addView(TextView(this).apply {
            text = "Botão flutuante para organizar pedidos do WhatsApp."
            textSize = 15f
            setTextColor(Color.DKGRAY)
        })
        root.addView(button("Ativar botão flutuante") { enableOverlay() })
        root.addView(button("Ativar teclado Sabor Real") { enableCustomKeyboard() })
        root.addView(button("Configurar preenchimento automático no WhatsApp") { enableAccessibility() })
        root.addView(button("Desativar botão flutuante") {
            stopService(Intent(this@MainActivity, FloatingService::class.java))
            Toast.makeText(this, "Botão flutuante desativado.", Toast.LENGTH_SHORT).show()
        })
        root.addView(button("Abrir organizador de pedido") { showOrganizer() })
        root.addView(button("Configurações e respostas rápidas") { showSettings() })
        root.addView(button("Como usar") {
            Toast.makeText(this, "No WhatsApp, copie as mensagens desejadas. Depois toque no botão flutuante e importe o texto.", Toast.LENGTH_LONG).show()
        })
        root.addView(TextView(this).apply {
            text = "Privacidade: o aplicativo só utiliza o texto que você colar ou importar manualmente. Não lê conversas em segundo plano."
            textSize = 12f
            setTextColor(Color.GRAY)
            setPadding(0, dp(22), 0, 0)
        })
        setScreen(root)
    }

    private fun enableAccessibility() {
        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        Toast.makeText(this, "Ative Sabor Real Assistente na lista de serviços. Isso permite preencher a mensagem no WhatsApp, sem enviá-la.", Toast.LENGTH_LONG).show()
    }

    private fun enableCustomKeyboard() {
        try {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            Toast.makeText(this, "Nas configurações, habilite Teclado Sabor Real. Depois selecione-o como teclado padrão.", Toast.LENGTH_LONG).show()
        } catch (_: Exception) {
            Toast.makeText(this, "Não foi possível abrir as configurações de teclado deste Android.", Toast.LENGTH_LONG).show()
        }
    }

    private fun enableOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            val permissionIntent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            startActivity(permissionIntent)
            Toast.makeText(this, "Autorize 'sobrepor a outros apps' e volte para ativar o botão.", Toast.LENGTH_LONG).show()
            return
        }
        val serviceIntent = Intent(this, FloatingService::class.java)
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(serviceIntent) else startService(serviceIntent)
        Toast.makeText(this, "Botão flutuante ativado.", Toast.LENGTH_SHORT).show()
    }

    private fun showOrganizer() {
        val root = baseLayout()
        root.addView(title("Organizar pedido"))
        val organizedReplyReady = getSharedPreferences("sabor_real_assistente", Context.MODE_PRIVATE)
            .getBoolean("organized_reply_ready", false)
        root.addView(TextView(this).apply {
            text = if (organizedReplyReady)
                "Pedido organizado importado da área de transferência. Confira o conteúdo e toque em Enviar para o Cliente."
            else
                "Importe as mensagens copiadas do cliente e envie ao ChatGPT para organizar o pedido."
            textSize = 14f
            setTextColor(Color.DKGRAY)
        })
        source = EditText(this).apply {
            hint = "Cole aqui as mensagens do cliente..."
            minLines = 5
            gravity = Gravity.TOP
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.WHITE)
        }
        root.addView(source, LinearLayout.LayoutParams(-1, dp(150)))
        root.addView(title("Prompt editável para o ChatGPT", 17f))
        val promptEditor = EditText(this).apply {
            hint = "Instruções para organizar o pedido..."
            minLines = 5
            gravity = Gravity.TOP
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.WHITE)
            setText(getSharedPreferences("sabor_real_assistente", Context.MODE_PRIVATE).getString("custom_prompt", DEFAULT_PROMPT))
        }
        root.addView(promptEditor, LinearLayout.LayoutParams(-1, dp(130)))
        root.addView(button("Salvar prompt") {
            getSharedPreferences("sabor_real_assistente", Context.MODE_PRIVATE).edit().putString("custom_prompt", promptEditor.text.toString().trim()).apply()
            Toast.makeText(this, "Prompt salvo.", Toast.LENGTH_SHORT).show()
        })
        root.addView(button("Importar Pedido da área de transferência") { pasteClipboard() })
        if (organizedReplyReady) {
            root.addView(button("Enviar para o Cliente") { sendToCustomer() })
        } else {
            root.addView(button("Organizar mensagens") { organize() })
            root.addView(button("Enviar pedido ao ChatGPT") { openChatGPT() })
        }
        root.addView(title("Pedido editável", 18f))
        result = EditText(this).apply {
            hint = "O pedido organizado aparecerá aqui..."
            minLines = 7
            gravity = Gravity.TOP
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.WHITE)
        }
        root.addView(result, LinearLayout.LayoutParams(-1, dp(190)))
        root.addView(button("Copiar pedido") { copyResult() })
        root.addView(button("Voltar") { showHome() })
        setContentView(root)
    }

    private fun pasteClipboard(showMessage: Boolean = true) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val text = clipboard.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(this)
        if (text.isNullOrBlank()) {
            if (showMessage) Toast.makeText(this, "Não há texto copiado.", Toast.LENGTH_SHORT).show()
        } else {
            source.setText(text)
            source.setSelection(source.text.length)
        }
    }

    private fun organize() {
        val raw = source.text.toString().trim()
        if (raw.isBlank()) {
            Toast.makeText(this, "Cole ou digite as mensagens primeiro.", Toast.LENGTH_SHORT).show()
            return
        }
        val lines = raw.lines().map { it.trim() }.filter { it.isNotBlank() }
        val items = mutableListOf<String>()
        val notes = mutableListOf<String>()
        val ignored = listOf("bom dia", "boa tarde", "boa noite", "obrigado", "obrigada", "por favor", "quero fazer um pedido")
        val productNames = listOf(
            "banana", "mamão", "mamao", "papaya", "abacaxi", "manga", "maçã", "maca",
            "morango", "melancia", "melão", "melao", "uva", "kiwi", "caju", "mel",
            "laranja", "abacate", "ovo", "goiaba", "pera", "limão", "limao", "ameixa",
            "pêssego", "pessego", "coco", "água de coco", "agua de coco", "tomate",
            "cebola", "batata", "cenoura", "alface", "coentro", "couve", "milho"
        )
        val observationWords = listOf("entregar", "entrega", "retirar", "retirada", "pagamento", "pix", "endereço", "endereco", "troco", "horário", "horario", "observação", "observacao", "obs:")
        val quantity = Regex("""(?i).*\b(\d+|uma|um|duas|dois|três|tres|quatro|cinco|meia|meio)\b.*""")
        for (line in lines) {
            val clean = line.replace(Regex("""^[-•*\s]+"""), "").trim()
            if (clean.isBlank()) continue
            val lower = clean.lowercase()
            if (ignored.any { lower.startsWith(it) }) continue
            if (Regex("""^\[?\d{1,2}:\d{2}.*\]?$""").matches(clean)) continue
            if (observationWords.any { lower.contains(it) }) {
                notes.add(clean)
            } else if (quantity.matches(clean) || productNames.any { lower.contains(it) }) {
                items.add("• $clean")
            } else {
                notes.add(clean)
            }
        }
        val output = buildString {
            append("PEDIDO\n")
            if (items.isEmpty()) append("• (Confira e inclua os produtos)") else items.forEach { append(it).append('\n') }
            if (notes.isNotEmpty()) {
                append("\nOBSERVAÇÕES\n")
                notes.forEach { append("• ").append(it).append('\n') }
            }
        }.trim()
        result.setText(output)
    }

    private fun openChatGPT() {
        val raw = source.text.toString().trim()
        if (raw.isBlank()) {
            Toast.makeText(this, "Importe as mensagens primeiro.", Toast.LENGTH_SHORT).show()
            return
        }
        val template = getSharedPreferences("sabor_real_assistente", Context.MODE_PRIVATE).getString("custom_prompt", DEFAULT_PROMPT).orEmpty().ifBlank { DEFAULT_PROMPT }
        showChatGPTScreen(template.replace("{PEDIDO}", raw))
    }

    private fun showChatGPTScreen(prompt: String) {
        val root = baseLayout()
        root.addView(title("ChatGPT integrado", 21f))
        root.addView(TextView(this).apply {
            text = "Tela experimental. Entre na sua conta, confira se a mensagem apareceu e toque em enviar no ChatGPT."
            textSize = 13f
            setTextColor(Color.DKGRAY)
        })
        root.addView(button("Abrir ChatGPT no aplicativo (alternativa)") {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, prompt)
                setPackage("com.openai.chatgpt")
            }
            try {
                startActivity(send)
            } catch (_: Exception) {
                Toast.makeText(this, "Não foi possível abrir o app ChatGPT. Use a tela integrada.", Toast.LENGTH_LONG).show()
            }
        })
        val web = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
        }
        CookieManager.getInstance().setAcceptCookie(true)
        val encoded = URLEncoder.encode(prompt, "UTF-8")
        web.loadUrl("https://chatgpt.com/?prompt=$encoded&autosubmit=false")
        root.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(button("Copiar resposta e voltar ao WhatsApp") {
            val extractLatestAnswer = """
                (function() {
                    var messages = document.querySelectorAll('[data-message-author-role="assistant"]');
                    if (!messages || messages.length === 0) return "";
                    var last = messages[messages.length - 1];
                    return (last.innerText || last.textContent || "").trim();
                })();
            """.trimIndent()
            web.evaluateJavascript(extractLatestAnswer) { encodedAnswer ->
                val answer = try {
                    JSONTokener(encodedAnswer ?: "\"\"").nextValue() as? String
                } catch (_: Exception) {
                    null
                }?.trim()
                if (answer.isNullOrBlank()) {
                    Toast.makeText(this, "Ainda não encontrei a resposta. Aguarde o ChatGPT terminar e tente novamente.", Toast.LENGTH_LONG).show()
                } else {
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Pedido organizado", answer))
                    getSharedPreferences("sabor_real_assistente", Context.MODE_PRIVATE).edit()
                        .putBoolean("organized_reply_ready", true)
                        .putBoolean("pending_whatsapp_reply", false)
                        .apply()
                    val whatsappPackage = listOf("com.whatsapp", "com.whatsapp.w4b").firstOrNull { packageManager.getLaunchIntentForPackage(it) != null }
                    val launch = whatsappPackage?.let { packageManager.getLaunchIntentForPackage(it) }
                    if (launch == null) {
                        Toast.makeText(this, "Resposta copiada, mas não encontrei o WhatsApp instalado.", Toast.LENGTH_LONG).show()
                    } else {
                        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        startActivity(launch)
                        Toast.makeText(this, "Voltando ao WhatsApp para preencher a mensagem. Confira antes de enviar.", Toast.LENGTH_LONG).show()
                        finish()
                    }
                }
            }
        })
        root.addView(button("Voltar ao pedido") { showOrganizer() })
        setContentView(root)
    }

    private fun sendToCustomer() {
        val text = source.text.toString().trim()
        if (text.isBlank()) {
            Toast.makeText(this, "Importe o pedido organizado primeiro.", Toast.LENGTH_SHORT).show()
            return
        }
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Pedido organizado para o cliente", text))
        getSharedPreferences("sabor_real_assistente", Context.MODE_PRIVATE).edit()
            .putBoolean("organized_reply_ready", false)
            .putBoolean("pending_whatsapp_reply", true)
            .apply()

        val whatsappPackage = listOf("com.whatsapp", "com.whatsapp.w4b")
            .firstOrNull { packageManager.getLaunchIntentForPackage(it) != null }
        val launch = whatsappPackage?.let { packageManager.getLaunchIntentForPackage(it) }
        if (launch == null) {
            getSharedPreferences("sabor_real_assistente", Context.MODE_PRIVATE).edit()
                .putBoolean("organized_reply_ready", true)
                .putBoolean("pending_whatsapp_reply", false)
                .apply()
            Toast.makeText(this, "Não encontrei o WhatsApp instalado.", Toast.LENGTH_LONG).show()
            return
        }
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        startActivity(launch)
        Toast.makeText(this, "Abrindo o WhatsApp para preencher a mensagem. Confira e toque em Enviar.", Toast.LENGTH_LONG).show()
        finish()
    }

    private fun showSettings() {
        val prefs = getSharedPreferences("sabor_real_assistente", Context.MODE_PRIVATE)
        val root = baseLayout()
        root.addView(title("Configurações do assistente"))
        root.addView(title("Prompt do ChatGPT", 17f))
        val prompt = EditText(this).apply { minLines=6; gravity=Gravity.TOP; setTextColor(Color.BLACK); setBackgroundColor(Color.WHITE); setText(prefs.getString("custom_prompt", DEFAULT_PROMPT)) }
        root.addView(prompt, LinearLayout.LayoutParams(-1, dp(150)))
        root.addView(TextView(this).apply { text="Use {PEDIDO} onde deve entrar a mensagem copiada do WhatsApp."; textSize=12f; setTextColor(Color.GRAY) })
        root.addView(title("Respostas rápidas (uma por linha)", 17f))
        val replies = EditText(this).apply { minLines=7; gravity=Gravity.TOP; setTextColor(Color.BLACK); setBackgroundColor(Color.WHITE); setText(prefs.getString("quick_replies", "Olá! Como posso ajudar?\nObrigado pelo pedido!")) }
        root.addView(replies, LinearLayout.LayoutParams(-1, dp(170)))
        root.addView(button("Salvar configurações") {
            prefs.edit().putString("custom_prompt", prompt.text.toString()).putString("quick_replies", replies.text.toString()).apply()
            Toast.makeText(this, "Configurações salvas neste celular.", Toast.LENGTH_SHORT).show()
        })
        root.addView(button("Abrir respostas rápidas") { showQuickReplies() })
        root.addView(button("Voltar") { showHome() })
        setScreen(root)
    }

    private fun showQuickReplies() {
        val prefs = getSharedPreferences("sabor_real_assistente", Context.MODE_PRIVATE)
        val entries = prefs.getString("quick_replies", "Olá! Como posso ajudar?\nObrigado pelo pedido!").orEmpty().lines().map { it.trim() }.filter { it.isNotBlank() }
        val root = baseLayout()
        root.addView(title("Respostas rápidas"))
        root.addView(TextView(this).apply { text="Toque em uma resposta para copiá-la e abrir o WhatsApp."; textSize=13f; setTextColor(Color.DKGRAY) })
        entries.forEach { reply ->
            root.addView(button(reply) {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Resposta rápida", reply))
                prefs.edit().putBoolean("pending_whatsapp_reply", true).apply()
                val pkg = listOf("com.whatsapp", "com.whatsapp.w4b").firstOrNull { packageManager.getLaunchIntentForPackage(it) != null }
                val launch = pkg?.let { packageManager.getLaunchIntentForPackage(it) }
                if (launch != null) { launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP); startActivity(launch); finish() }
                else Toast.makeText(this, "WhatsApp não encontrado.", Toast.LENGTH_SHORT).show()
            })
        }
        root.addView(button("Editar respostas rápidas") { showSettings() })
        root.addView(button("Voltar") { showHome() })
        setScreen(root)
    }

    private fun copyResult() {
        val text = result.text.toString()
        if (text.isBlank()) {
            Toast.makeText(this, "Organize ou escreva o pedido antes.", Toast.LENGTH_SHORT).show()
            return
        }
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Pedido Sabor Real", text))
        Toast.makeText(this, "Pedido copiado.", Toast.LENGTH_SHORT).show()
    }
}

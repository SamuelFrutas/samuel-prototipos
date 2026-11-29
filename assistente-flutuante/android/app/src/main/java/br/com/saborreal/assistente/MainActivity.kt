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
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var source: EditText
    private lateinit var result: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!handleIncomingIntent(intent)) {
            if (intent.getBooleanExtra("open_organizer", false)) {
                showOrganizer()
                if (intent.getBooleanExtra("import_clipboard", false)) pasteClipboard(showMessage = false)
            } else showHome()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (!handleIncomingIntent(intent) && intent.getBooleanExtra("open_organizer", false)) {
            showOrganizer()
            if (intent.getBooleanExtra("import_clipboard", false)) pasteClipboard(showMessage = false)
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
        root.addView(button("Desativar botão flutuante") {
            stopService(Intent(this@MainActivity, FloatingService::class.java))
            Toast.makeText(this, "Botão flutuante desativado.", Toast.LENGTH_SHORT).show()
        })
        root.addView(button("Abrir organizador de pedido") { showOrganizer() })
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
        root.addView(TextView(this).apply {
            text = "Cole abaixo as mensagens que você copiou no WhatsApp. O organizador funciona sem IA."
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
        root.addView(button("Importar texto copiado") { pasteClipboard() })
        root.addView(button("Organizar mensagens") { organize() })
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

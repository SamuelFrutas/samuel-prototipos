package br.com.saborreal.assistente

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray

class CentralPedidosActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("sabor_real_assistente", Context.MODE_PRIVATE) }
    private lateinit var imports: EditText
    private lateinit var returned: EditText
    private val batchPrompt = """
Você é o assistente de compras do Hortifruti Sabor Real. Analise os pedidos de vários clientes separados por linhas divisórias.
REGRAS:
1) Separe VERDURAS e LEGUMES.
2) VERDURAS: consolide as quantidades de todos os clientes, somando produtos iguais. Gere uma única lista para o fornecedor.
3) LEGUMES: mantenha cada pedido separado por cliente, sem somar clientes diferentes.
4) Não invente produtos nem quantidades. Preserve observações junto ao item.
5) Use títulos 🥦 VERDURAS e 🥕 LEGUMES, marcadores • e UN quando aplicável.
6) Se não houver nome do cliente, identifique como Cliente 1, Cliente 2 etc., na ordem recebida.
7) Responda exatamente com as duas seções, prontas para conferência e envio aos fornecedores.
PEDIDOS IMPORTADOS:
{PEDIDOS}
""".trimIndent()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        show()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun button(label: String, action: () -> Unit) = Button(this).apply {
        text = label; isAllCaps = false; setOnClickListener { action() }
    }
    private fun show() {
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(20))
            setBackgroundColor(Color.rgb(246, 250, 247))
        }
        body.addView(TextView(this).apply {
            text = "Central de Pedidos"; textSize = 24f
            setTextColor(Color.rgb(18, 75, 48)); setPadding(0, 0, 0, dp(8))
        })
        body.addView(TextView(this).apply {
            text = "Importe um pedido por vez. Cada importação será separada e ficará salva neste aparelho."
            textSize = 14f; setTextColor(Color.DKGRAY)
        })
        imports = EditText(this).apply {
            hint = "Os pedidos importados aparecerão aqui..."
            minLines = 9; gravity = Gravity.TOP
            setTextColor(Color.BLACK); setBackgroundColor(Color.WHITE)
            setText(prefs.getString("batch_order_imports", "").orEmpty())
        }
        body.addView(imports, LinearLayout.LayoutParams(-1, dp(230)))
        body.addView(button("＋ Importar texto copiado") { importClipboard() })
        body.addView(button("＋ Adicionar separador entre pedidos") {
            val current = imports.text.toString().trimEnd()
            imports.setText(if (current.isBlank()) "" else "$current\n\n━━━━━━━━━━━━━━━━━━━━\nNOVO CLIENTE\n")
            imports.setSelection(imports.text.length)
            saveImports()
        })
        body.addView(button("Salvar importações") { saveImports(); toast("Importações salvas.") })
        body.addView(button("Enviar pedidos ao ChatGPT") { sendToChatGPT() })
        body.addView(TextView(this).apply {
            text = "RETORNO DO CHATGPT"; textSize = 18f
            setTextColor(Color.rgb(18, 75, 48)); setPadding(0, dp(18), 0, dp(6))
        })
        returned = EditText(this).apply {
            hint = "Depois de copiar a resposta no ChatGPT, volte aqui e importe o retorno."
            minLines = 8; gravity = Gravity.TOP
            setTextColor(Color.BLACK); setBackgroundColor(Color.WHITE)
            setText(prefs.getString("batch_order_result", "").orEmpty())
        }
        body.addView(returned, LinearLayout.LayoutParams(-1, dp(220)))
        body.addView(button("Importar resposta copiada") { importReturn() })
        body.addView(button("Copiar resultado completo") {
            copy(returned.text.toString()); toast("Resultado copiado.")
        })
        body.addView(button("Enviar pedido de VERDURAS ao fornecedor") {
            shareSection("🥦 VERDURAS", "PEDIDO DE VERDURAS")
        })
        body.addView(button("Enviar pedido de LEGUMES ao fornecedor") {
            shareSection("🥕 LEGUMES", "PEDIDOS DE LEGUMES")
        })
        body.addView(button("Limpar central") {
            imports.setText(""); returned.setText("")
            prefs.edit().remove("batch_order_imports").remove("batch_order_result").apply()
            toast("Central limpa.")
        })
        body.addView(button("Voltar ao botão flutuante") { finish() })
        val scroll = ScrollView(this).apply { addView(body, ViewGroup.LayoutParams(-1, -2)) }
        setContentView(scroll)
    }

    private fun importClipboard() {
        val cm = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        val copied = cm.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(this)?.toString()?.trim()
        if (copied.isNullOrBlank()) { toast("Não há texto copiado."); return }
        val current = imports.text.toString().trim()
        imports.setText(if (current.isBlank()) copied else "$current\n\n━━━━━━━━━━━━━━━━━━━━\nNOVO CLIENTE\n$copied")
        imports.setSelection(imports.text.length)
        saveImports()
        toast("Pedido importado e separado.")
    }

    private fun importReturn() {
        val cm = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        val copied = cm.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(this)?.toString()?.trim()
        if (copied.isNullOrBlank()) { toast("Copie primeiro a resposta do ChatGPT."); return }
        returned.setText(copied); saveResult(); toast("Resposta importada para conferência.")
    }

    private fun sendToChatGPT() {
        val raw = imports.text.toString().trim()
        if (raw.isBlank()) { toast("Importe pelo menos um pedido."); return }
        saveImports()
        val prompt = batchPrompt.replace("{PEDIDOS}", raw)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"; putExtra(Intent.EXTRA_TEXT, prompt)
            setPackage("com.openai.chatgpt")
        }
        try { startActivity(send) }
        catch (_: Exception) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"; putExtra(Intent.EXTRA_TEXT, prompt)
            }
            startActivity(Intent.createChooser(fallback, "Enviar pedidos ao ChatGPT"))
        }
    }

    private fun shareSection(heading: String, fallbackTitle: String) {
        val text = returned.text.toString().trim()
        if (text.isBlank()) { toast("Importe primeiro a resposta do ChatGPT."); return }
        val start = text.indexOf(heading, ignoreCase = true)
        if (start < 0) { toast("Não encontrei a seção $heading no retorno. Confira o texto."); return }
        val other = if (heading.contains("VERDURAS")) "🥕 LEGUMES" else "🥦 VERDURAS"
        val end = text.indexOf(other, start + heading.length, ignoreCase = true)
        val section = text.substring(start, if (end >= 0) end else text.length).trim()
        if (section.length <= heading.length + 2) { toast("A seção está vazia."); return }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"; putExtra(Intent.EXTRA_TEXT, section)
        }
        startActivity(Intent.createChooser(intent, "Compartilhar $fallbackTitle"))
    }

    private fun saveImports() { prefs.edit().putString("batch_order_imports", imports.text.toString()).apply() }
    private fun saveResult() { prefs.edit().putString("batch_order_result", returned.text.toString()).apply() }
    private fun copy(text: String) {
        (getSystemService(CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("Pedido Sabor Real", text))
    }
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
}

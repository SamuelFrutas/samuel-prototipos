package br.com.saborreal.assistente

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Teclado numérico do Sabor Real. Envia texto ao campo que está em foco
 * por meio da InputConnection do Android; não interage com a conversa do WhatsApp.
 */
class SaborRealKeyboardService : InputMethodService() {
    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(7), dp(6), dp(7), dp(8))
            setBackgroundColor(Color.rgb(232, 236, 241))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(TextView(this).apply {
            text = "Teclado Sabor Real"
            textSize = 13f
            setTextColor(Color.rgb(45, 55, 70))
            setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
        }, LinearLayout.LayoutParams(0, dp(34), 1f))
        header.addView(keyButton("⌄", compact = true) { requestHideSelf(0) },
            LinearLayout.LayoutParams(dp(48), dp(34)))
        root.addView(header)

        val rows = listOf(
            listOf("7", "8", "9", "⌫"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
            listOf(",", "0", "00", "×"),
            listOf("÷", "(", ")", "✓")
        )
        rows.forEach { values ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            values.forEach { value ->
                val params = LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                    setMargins(dp(3), dp(3), dp(3), dp(3))
                }
                row.addView(keyButton(value) {
                    when (value) {
                        "⌫" -> currentInputConnection?.let {
                            it.deleteSurroundingText(1, 0)
                        }
                        "✓" -> {
                            val action = currentInputEditorInfo?.imeOptions
                                ?.and(EditorInfo.IME_MASK_ACTION)
                                ?: EditorInfo.IME_ACTION_UNSPECIFIED
                            if (action == EditorInfo.IME_ACTION_DONE ||
                                action == EditorInfo.IME_ACTION_GO ||
                                action == EditorInfo.IME_ACTION_SEARCH ||
                                action == EditorInfo.IME_ACTION_SEND) {
                                currentInputConnection?.performEditorAction(action)
                            } else {
                                requestHideSelf(0)
                            }
                        }
                        else -> currentInputConnection?.commitText(value, 1)
                    }
                }, params)
            }
            root.addView(row)
        }
        return root
    }

    private fun keyButton(label: String, compact: Boolean = false, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            textSize = if (compact) 17f else 20f
            isAllCaps = false
            setTextColor(Color.rgb(28, 38, 50))
            typeface = Typeface.DEFAULT_BOLD
            minWidth = 0
            minimumWidth = 0
            minHeight = 0
            minimumHeight = 0
            setPadding(dp(2), 0, dp(2), 0)
            background = GradientDrawable().apply {
                cornerRadius = dp(9).toFloat()
                setColor(if (label == "⌫" || label == "✓") Color.rgb(205, 219, 232) else Color.WHITE)
                setStroke(dp(1), Color.rgb(215, 221, 228))
            }
            setOnClickListener { action() }
        }
}

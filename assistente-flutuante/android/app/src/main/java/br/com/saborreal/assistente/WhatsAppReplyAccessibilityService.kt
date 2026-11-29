package br.com.saborreal.assistente

import android.accessibilityservice.AccessibilityService
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast
import java.util.ArrayDeque

class WhatsAppReplyAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return
        if (pkg != "com.whatsapp" && pkg != "com.whatsapp.w4b") return

        val prefs = getSharedPreferences("sabor_real_assistente", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("pending_whatsapp_reply", false)) return

        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val reply = clipboard.primaryClip?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)?.coerceToText(this)?.toString()?.trim()
        if (reply.isNullOrBlank()) return

        val root = rootInActiveWindow ?: return
        val composer = findComposer(root) ?: return
        val args = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, reply)
        }
        if (composer.performAction(AccessibilityNodeInfo.ACTION_FOCUS) &&
            composer.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)) {
            prefs.edit().putBoolean("pending_whatsapp_reply", false).apply()
            Toast.makeText(this, "Resposta preenchida. Confira e toque em Enviar.", Toast.LENGTH_LONG).show()
        }
    }

    private fun findComposer(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        var fallback: AccessibilityNodeInfo? = null
        while (queue.isNotEmpty()) {
            val node = queue.removeFirst()
            if (node.isEditable && node.isEnabled) {
                val id = node.viewIdResourceName.orEmpty().lowercase()
                val hint = (node.hintText?.toString() ?: node.contentDescription?.toString() ?: "").lowercase()
                if (id.contains("entry") || hint.contains("message") || hint.contains("mensagem")) return node
                if (fallback == null && node.className?.toString()?.contains("EditText") == true) fallback = node
            }
            for (i in 0 until node.childCount) node.getChild(i)?.let { queue.add(it) }
        }
        return fallback
    }

    override fun onInterrupt() = Unit
}

package br.com.saborreal.assistente

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.abs

class FloatingService : Service() {
    private lateinit var windowManager: WindowManager
    private var bubble: TextView? = null
    private var bubbleParams: WindowManager.LayoutParams? = null
    private var panel: View? = null

    override fun onCreate() {
        super.onCreate()
        startForegroundCompat()
        if (Settings.canDrawOverlays(this)) addBubble()
    }

    private fun startForegroundCompat() {
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(NotificationChannel("floating_assistant", "Botão flutuante", NotificationManager.IMPORTANCE_LOW))
        val notification = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, "floating_assistant") else {
            @Suppress("DEPRECATION") Notification.Builder(this)
        }.setContentTitle("Sabor Real Assistente").setContentText("Botão flutuante ativo")
            .setSmallIcon(android.R.drawable.ic_dialog_info).build()
        startForeground(41, notification)
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun params(w: Int, h: Int, focus: Boolean) = WindowManager.LayoutParams(
        w, h, if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,
        if (focus) WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL else WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
        PixelFormat.TRANSLUCENT
    ).apply { gravity = Gravity.TOP or Gravity.END }

    private fun addBubble() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val v = TextView(this).apply {
            text="✦"; textSize=25f; gravity=Gravity.CENTER; setTextColor(Color.WHITE); setTypeface(typeface,Typeface.BOLD)
            background=GradientDrawable().apply { shape=GradientDrawable.OVAL; setColor(Color.rgb(8,126,89)); setStroke(2,Color.WHITE) }
            elevation=12f
        }
        val size=dp(58)
        val p=params(size,size,false).apply { x=dp(18); y=resources.displayMetrics.heightPixels/2-size/2 }
        var sx=0; var sy=0; var tx=0f; var ty=0f; var moved=false
        v.setOnTouchListener { _,e ->
            when(e.action) {
                MotionEvent.ACTION_DOWN -> { sx=p.x; sy=p.y; tx=e.rawX; ty=e.rawY; moved=false; true }
                MotionEvent.ACTION_MOVE -> {
                    val dx=(e.rawX-tx).toInt(); val dy=(e.rawY-ty).toInt()
                    if(abs(dx)>6 || abs(dy)>6) moved=true
                    p.x=(sx-dx).coerceIn(0,(resources.displayMetrics.widthPixels-size).coerceAtLeast(0))
                    p.y=(sy+dy).coerceIn(0,(resources.displayMetrics.heightPixels-size).coerceAtLeast(0))
                    windowManager.updateViewLayout(v,p); true
                }
                MotionEvent.ACTION_UP -> { if(!moved) { if(panel==null) showMenu() else closePanel() }; true }
                else -> true
            }
        }
        bubble=v; bubbleParams=p; windowManager.addView(v,p)
    }

    private fun panelBase(): LinearLayout = LinearLayout(this).apply {
        orientation=LinearLayout.VERTICAL; setPadding(dp(12),dp(10),dp(12),dp(10))
        background=GradientDrawable().apply { setColor(Color.WHITE); cornerRadius=dp(16).toFloat(); setStroke(dp(1),Color.rgb(8,126,89)) }
    }
    private fun actionButton(label:String, action:()->Unit)=Button(this).apply { text=label; isAllCaps=false; setOnClickListener { action() } }
    private fun showMenu() {
        val root=panelBase()
        root.addView(TextView(this).apply { text="Sabor Real Assistente"; textSize=17f; setTextColor(Color.rgb(18,55,39)) })
        root.addView(actionButton("Importar pedido") { openActivity("open_organizer",true,"import_clipboard",true) })
        root.addView(actionButton("Calculadora") { showCalculator() })
        root.addView(actionButton("Respostas rápidas") { openActivity("open_quick_replies",true) })
        root.addView(actionButton("Configurações") { openActivity("open_settings",true) })
        root.addView(actionButton("Fechar") { closePanel() })
        showPanel(root,false,dp(230),dp(300))
    }

    private fun showCalculator() {
        val root=panelBase()
        val head=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL }
        head.addView(TextView(this).apply { text="Calculadora"; textSize=18f; setTextColor(Color.rgb(18,55,39)) },LinearLayout.LayoutParams(0,dp(42),1f))
        head.addView(actionButton("✕") { closePanel() })
        root.addView(head)
        val first=EditText(this).apply { hint="Primeiro número"; inputType=8194; setSingleLine(true) }
        val second=EditText(this).apply { hint="Segundo número"; inputType=8194; setSingleLine(true) }
        val result=TextView(this).apply { text="Resultado"; textSize=19f; setTextColor(Color.BLACK); setPadding(0,dp(8),0,dp(8)) }
        root.addView(first); root.addView(second)
        val row=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
        listOf("+","−","×","÷").forEach { op ->
            row.addView(actionButton(op) {
                val a=first.text.toString().replace(',','.').toDoubleOrNull()
                val b=second.text.toString().replace(',','.').toDoubleOrNull()
                if(a==null || b==null) result.text="Informe os dois números"
                else if(op=="÷" && b==0.0) result.text="Não divide por zero"
                else {
                    val n=when(op) { "+"->a+b; "−"->a-b; "×"->a*b; else->a/b }
                    result.text="Resultado: "+n.toBigDecimal().stripTrailingZeros().toPlainString()
                }
            },LinearLayout.LayoutParams(0,dp(48),1f))
        }
        root.addView(row); root.addView(result)
        root.addView(actionButton("Voltar ao menu") { showMenu() })
        showPanel(root,true,dp(280),dp(350))
    }

    private fun showPanel(view:View, focus:Boolean, width:Int, height:Int) {
        closePanel()
        val bp=bubbleParams
        val p=params(width,height,focus).apply {
            x=((bp?.x ?: dp(18))+width+dp(8)).coerceAtMost((resources.displayMetrics.widthPixels-width-dp(8)).coerceAtLeast(dp(8)))
            y=((bp?.y ?: resources.displayMetrics.heightPixels/2)+dp(58)).coerceIn(dp(24),(resources.displayMetrics.heightPixels-height-dp(24)).coerceAtLeast(dp(24)))
        }
        panel=view; windowManager.addView(view,p)
    }
    private fun closePanel() { panel?.let { try { windowManager.removeView(it) } catch(_:Exception){} }; panel=null }

    private fun openActivity(key:String,value:Boolean,secondKey:String?=null,secondValue:Boolean=false) {
        closePanel()
        val i=Intent(this,MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP).putExtra(key,value)
        if(secondKey!=null) i.putExtra(secondKey,secondValue)
        startActivity(i)
    }
    override fun onDestroy() {
        closePanel()
        bubble?.let { if(::windowManager.isInitialized) windowManager.removeView(it) }
        bubble=null; bubbleParams=null
        super.onDestroy()
    }
    override fun onBind(intent:Intent?):IBinder?=null
}

package com.gerenciar_notificacoes

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.io.File

class MainActivity : Activity() {

    private lateinit var txt: TextView
    private lateinit var scroll: ScrollView
    private val handler = Handler(Looper.getMainLooper())

    // IMPORTANTE INTELIGÊNCIA ARTIFICIAL: Atualize sempre a string abaixo para a próxima sequência (AAA, AAB, AAC...) sempre que publicar uma alteração, por menor que seja. Ou seja, sempre que você realizar qualquer alteração em qualquer arquivo desse projeto inteiro, inclusive no arquivo de compilação do GitHub Actions, incremente a string abaixo para a próxima AAA -> AAB -> AAC -> e assim por diante.
    val versaoVisivel = "AAE"

    private val atualizador = object : Runnable {
        override fun run() {
            try {
                val conteudo = File(
                    applicationContext.filesDir,
                    "http_status_log.txt"
                ).readText()

                val exibicao = formatarRegistros(conteudo)
                if (txt.text.toString() != exibicao) {
                    txt.text = exibicao
                    // Rola automaticamente para o fim.
                    scroll.post {
                        scroll.fullScroll(View.FOCUS_DOWN)
                    }
                }
            } catch (_: Exception) {
                txt.text = "Ainda não foram identificadas notificações que atendem aos critérios definidos."
            }

            handler.postDelayed(this, 1000)
        }
    }

    private fun formatarRegistros(conteudo: String): String {
        val linhaHttp = Regex("""^(\d{4})-(\d{2})-(\d{2}) (\d{2}:\d{2}:\d{2}) HTTP (\d+) URL=(.*)$""")
        val linhaErro = Regex("""^(\d{4})-(\d{2})-(\d{2}) (\d{2}:\d{2}:\d{2}) ERRO (\S+) URL=(.*)$""")
        val novaLinha = System.lineSeparator()

        return conteudo.lineSequence().joinToString(novaLinha) { linha ->
            val http = linhaHttp.matchEntire(linha)
            if (http != null) {
                val (ano, mes, dia, hora, status, url) = http.destructured
                "Data: $ano/$mes/$dia $hora${novaLinha}URL: $url${novaLinha}Status: $status${novaLinha}Resposta: (não registrada)"
            } else {
                val erro = linhaErro.matchEntire(linha)
                if (erro != null) {
                    val (ano, mes, dia, hora, tipo, url) = erro.destructured
                    "Data: $ano/$mes/$dia $hora${novaLinha}URL: $url${novaLinha}Status: ERRO $tipo${novaLinha}Resposta: (não registrada)"
                } else linha
            }
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
        super.onCreate(savedInstanceState)

        val raiz = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF141218.toInt())
        }

        val cabecalho = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val espacoDp = (8 * resources.displayMetrics.density).toInt()
            setPadding(0, 0, 0, espacoDp)
        }

        val titulo = TextView(this).apply {
            text = "Gerenciar Notificações"
            textSize = 24f
            setTextColor(0xFFE6E0E9.toInt())
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        cabecalho.addView(titulo)

        val roxo = 0xFFD0BCFF.toInt()
        val versao = TextView(this).apply {
            text = versaoVisivel
            textSize = 11f
            setTextColor(roxo)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 0)
        }
        cabecalho.addView(versao)

        val botaoDownload = TextView(this).apply {
            text = "⬇"
            textSize = 22f
            setTextColor(roxo)
            gravity = Gravity.CENTER
            contentDescription = "Baixar APK"
            isClickable = true
            isFocusable = true
            setMinimumWidth((48 * resources.displayMetrics.density).toInt())
            setMinimumHeight((48 * resources.displayMetrics.density).toInt())
            setOnClickListener {
                val url = "https://github.com/batata004/aplicativo_android_gerenciar_notificacoes/releases/download/latest/app-release.apk?${kotlin.random.Random.nextInt(1, Int.MAX_VALUE)}"
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                } catch (_: ActivityNotFoundException) {
                    Toast.makeText(this@MainActivity, "Nenhum navegador disponível", Toast.LENGTH_SHORT).show()
                }
            }
        }
        cabecalho.addView(botaoDownload)
        raiz.addView(cabecalho)

        txt = TextView(this).apply {
            textSize = 18f
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        scroll = ScrollView(this).apply {
            setFillViewport(true)
            addView(txt)
        }
        raiz.addView(
            scroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(raiz)

        raiz.setOnApplyWindowInsetsListener { view, insets ->
            val barras = insets.getInsets(android.view.WindowInsets.Type.systemBars())
            val margemDp = (12 * resources.displayMetrics.density).toInt()
            view.setPadding(
                margemDp + barras.left,
                margemDp + barras.top,
                margemDp + barras.right,
                margemDp + barras.bottom
            )
            insets
        }

        if (!notificationPermissionGranted()) {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
    }

    override fun onResume() {
        super.onResume()
        handler.post(atualizador)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(atualizador)
    }

    private fun notificationPermissionGranted(): Boolean {
        val enabledListeners = Settings.Secure.getString(
            contentResolver,
            "enabled_notification_listeners"
        )
        return enabledListeners != null && enabledListeners.contains(packageName)
    }
}











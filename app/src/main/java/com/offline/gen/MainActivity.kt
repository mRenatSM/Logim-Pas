package com.offline.gen

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import java.security.SecureRandom
import kotlin.math.ln

class MainActivity : Activity() {
    private val rng = SecureRandom()

    private val lower = "abcdefghijkmnopqrstuvwxyz"
    private val upper = "ABCDEFGHJKLMNPQRSTUVWXYZ"
    private val digits = "23456789"
    private val symbols = "!@#$%^&*_-+=?"

    private val adjectives = listOf(
        "Silent", "Swift", "Cyber", "Iron", "Shadow", "Solar", "Frost", "Neon",
        "Wild", "Rapid", "Ghost", "Nova", "Storm", "Apex", "Cobalt", "Vortex",
        "Crimson", "Arctic", "Phantom", "Turbo", "Quantum", "Stealth", "Lunar", "Atlas"
    )
    private val nouns = listOf(
        "Wolf", "Falcon", "Viper", "Tiger", "Lynx", "Raven", "Spark", "Ranger",
        "Fox", "Knight", "Rider", "Titan", "Drift", "Cipher", "Pulse", "Hawk",
        "nomad", "Vector", "Blade", "Orbit", "Matrix", "Striker", "Zenith", "Echo"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = ScrollView(this).apply { setBackgroundColor(Color.parseColor("#121418")) }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 64)
        }
        root.addView(layout)

        val title = TextView(this).apply {
            text = "OFFLINE GENERATOR"
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }
        val subtitle = TextView(this).apply {
            text = "100% автономно • Без доступа в интернет"
            textSize = 13f
            setTextColor(Color.parseColor("#9CA3AF"))
            setPadding(0, 4, 0, 24)
        }
        layout.addView(title)
        layout.addView(subtitle)

        // --- БЛОК ПАРОЛЕЙ ---
        val passOut = makeOutputBox("Нажмите «Сгенерировать»")
        val strengthLabel = TextView(this).apply {
            text = "Надёжность: —"
            textSize = 13f
            setTextColor(Color.parseColor("#34D399"))
            setPadding(0, 12, 0, 8)
        }

        val lenLabel = TextView(this).apply {
            text = "Длина пароля: 16"
            setTextColor(Color.LTGRAY)
            setPadding(0, 12, 0, 8)
        }
        val lenBar = SeekBar(this).apply {
            max = 28 // от 4 до 32
            progress = 12
        }

        val cbUpper = makeCheck("Заглавные буквы (A-Z)", true)
        val cbDigits = makeCheck("Цифры (0-9)", true)
        val cbSymbols = makeCheck("Спецсимволы (!@#$...)", true)
        val cbNoAmbiguous = makeCheck("Исключить похожие (l, I, 1, O, 0)", true)

        fun refreshPassword() {
            val len = lenBar.progress + 4
            val pwd = generatePassword(
                len,
                cbUpper.isChecked,
                cbDigits.isChecked,
                cbSymbols.isChecked,
                cbNoAmbiguous.isChecked
            )
            passOut.text = pwd
            updateStrength(strengthLabel, pwd, cbUpper.isChecked, cbDigits.isChecked, cbSymbols.isChecked)
        }

        lenBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                lenLabel.text = "Длина пароля: ${p + 4}"
                if (fromUser) refreshPassword()
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        val btnGenPass = makeButton("Сгенерировать пароль", "#2563EB") { refreshPassword() }
        val btnCopyPass = makeButton("Скопировать пароль", "#1F2937") {
            copyText("Password", passOut.text.toString())
        }

        // --- БЛОК ЛОГИНОВ ---
        val userHeader = TextView(this).apply {
            text = "ГЕНЕРАТОР ЛОГИНОВ"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(0, 48, 0, 12)
        }
        val userOut = makeOutputBox("Логин появится здесь")
        val cbAddNum = makeCheck("Добавить числа к логину", true)
        val cbMailFormat = makeCheck("Формат e-mail алиаса (@mail.local)", false)

        val btnGenUser = makeButton("Сгенерировать логин", "#059669") {
            userOut.text = generateUsername(cbAddNum.isChecked, cbMailFormat.isChecked)
        }
        val btnCopyUser = makeButton("Скопировать логин", "#1F2937") {
            copyText("Username", userOut.text.toString())
        }

        listOf(
            passOut, strengthLabel, lenLabel, lenBar,
            cbUpper, cbDigits, cbSymbols, cbNoAmbiguous,
            btnGenPass, btnCopyPass,
            userHeader, userOut, cbAddNum, cbMailFormat,
            btnGenUser, btnCopyUser
        ).forEach { layout.addView(it) }

        setContentView(root)
        refreshPassword()
        userOut.text = generateUsername(true, false)
    }

    private fun generatePassword(
        len: Int,
        useUpper: Boolean,
        useDigits: Boolean,
        useSym: Boolean,
        excludeAmbig: Boolean
    ): String {
        val pools = mutableListOf(lower + if (excludeAmbig) "" else "l")
        if (useUpper) pools.add(upper + if (excludeAmbig) "" else "IO")
        if (useDigits) pools.add(digits + if (excludeAmbig) "" else "10")
        if (useSym) pools.add(symbols)

        val allChars = pools.joinToString("")
        val result = mutableListOf<Char>()

        for (pool in pools) {
            if (result.size < len) {
                result.add(pool[rng.nextInt(pool.length)])
            }
        }
        while (result.size < len) {
            result.add(allChars[rng.nextInt(allChars.length)])
        }
        for (i in result.size - 1 downTo 1) {
            val j = rng.nextInt(i + 1)
            val tmp = result[i]
            result[i] = result[j]
            result[j] = tmp
        }
        return result.joinToString("")
    }

    private fun updateStrength(label: TextView, pwd: String, u: Boolean, d: Boolean, s: Boolean) {
        var charset = 26
        if (u) charset += 26
        if (d) charset += 10
        if (s) charset += symbols.length
        val bits = (pwd.length * (ln(charset.toDouble()) / ln(2.0))).toInt()

        when {
            bits < 45 -> {
                label.text = "Надёжность: Слабый (~$bits бит)"
                label.setTextColor(Color.parseColor("#F87171"))
            }
            bits < 70 -> {
                label.text = "Надёжность: Средний (~$bits бит)"
                label.setTextColor(Color.parseColor("#FBBF24"))
            }
            else -> {
                label.text = "Надёжность: Высокая (~$bits бит)"
                label.setTextColor(Color.parseColor("#34D399"))
            }
        }
    }

    private fun generateUsername(withNumbers: Boolean, asEmail: Boolean): String {
        val adj = adjectives[rng.nextInt(adjectives.size)]
        val noun = nouns[rng.nextInt(nouns.size)].replaceFirstChar { it.uppercase() }
        val sep = if (rng.nextBoolean()) "_" else ""
        val num = if (withNumbers) (10 + rng.nextInt(990)).toString() else ""
        val base = "$adj$sep$noun$num"
        return if (asEmail) "${base.lowercase()}@mail.local" else base
    }

    private fun makeOutputBox(initial: String) = TextView(this).apply {
        text = initial
        textSize = 18f
        typeface = Typeface.MONOSPACE
        setTextColor(Color.parseColor("#34D399"))
        setBackgroundColor(Color.parseColor("#1E222A"))
        setPadding(32, 36, 32, 36)
        gravity = Gravity.CENTER
        setTextIsSelectable(true)
    }

    private fun makeCheck(label: String, checked: Boolean) = CheckBox(this).apply {
        text = label
        isChecked = checked
        setTextColor(Color.WHITE)
    }

    private fun makeButton(label: String, hexColor: String, onClick: () -> Unit) = Button(this).apply {
        text = label
        setTextColor(Color.WHITE)
        setBackgroundColor(Color.parseColor(hexColor))
        val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        lp.topMargin = 18
        layoutParams = lp
        setOnClickListener { onClick() }
    }

    private fun copyText(label: String, value: String) {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, value))
        Toast.makeText(this, "Скопировано в буфер", Toast.LENGTH_SHORT).show()
    }
}

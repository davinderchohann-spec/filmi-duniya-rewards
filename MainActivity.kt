package com.filmiduniya.rewards

import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private var coins = 0
    private lateinit var root: LinearLayout
    private lateinit var wallet: TextView
    private var category = "Bollywood"
    private var questionIndex = 0
    private var score = 0

    data class Q(val category: String, val question: String, val options: List<String>, val answer: Int)
    private val questions = listOf(
        Q("Bollywood"," फिल्म 'शोले' में जय का किरदार किसने निभाया?", listOf("अमिताभ बच्चन","धर्मेंद्र","संजीव कुमार","अमजद खान"),0),
        Q("Bollywood","'3 Idiots' में रैंचो का असली नाम क्या था?", listOf("राजू","फुंसुख वांगड़ू","फरहान","चतुर"),1),
        Q("Hollywood","Iron Man का असली नाम क्या है?", listOf("Steve Rogers","Tony Stark","Bruce Wayne","Thor"),1),
        Q("Hollywood","Harry Potter किस स्कूल में पढ़ता है?", listOf("Hogwarts","Nevermore","Xavier","Oxford"),0),
        Q("South Indian","'Baahubali' फिल्म के निर्देशक कौन हैं?", listOf("लोकेश कनगराज","एस.एस. राजामौली","प्रशांत नील","शंकर"),1),
        Q("South Indian","'पुष्पा' में मुख्य किरदार किस अभिनेता ने निभाया?", listOf("राम चरण","यश","अल्लू अर्जुन","प्रभास"),2)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        coins = getPreferences(Context.MODE_PRIVATE).getInt("coins", 0)
        showHome()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun text(value: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false): TextView {
        return TextView(this).apply {
            this.text = value; textSize = size; setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }
    }
    private fun button(label: String, action: () -> Unit): Button =
        Button(this).apply { text = label; setOnClickListener { action() } }

    private fun frame(title: String) {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(18))
            setBackgroundColor(Color.rgb(16,19,31))
        }
        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
        root.addView(text("🎬 FILMI DUNIYA REWARDS", 22f, Color.rgb(245,185,66), true))
        root.addView(text(title, 24f, Color.WHITE, true))
        wallet = text("🪙 Coins: $coins", 17f, Color.rgb(245,185,66), true)
        root.addView(wallet)
        root.addView(View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(8)) })
    }

    private fun saveCoins() {
        getPreferences(Context.MODE_PRIVATE).edit().putInt("coins", coins).apply()
        if (::wallet.isInitialized) wallet.text = "🪙 Coins: $coins"
    }

    private fun showHome() {
        frame("आपका मूवी क्विज़ जोन")
        root.addView(text("अपनी पसंद की कैटेगरी चुनें और सही जवाब देकर Coins कमाएँ।", 16f, Color.LTGRAY))
        listOf("Bollywood", "Hollywood", "South Indian").forEach { c ->
            root.addView(button("🎥 $c Quiz", { category = c; questionIndex = 0; score = 0; showQuestion() }))
        }
        root.addView(button("🔥 Daily Challenge", { category = "Bollywood"; questionIndex = 0; score = 0; showQuestion() }))
        root.addView(button("👛 Coins Wallet", { showWallet() }))
        root.addView(text("Coins सिर्फ ऐप के अंदर Hints और Quiz Unlock के लिए हैं। इन्हें नकद में नहीं बदला जा सकता।", 13f, Color.LTGRAY))
    }

    private fun showQuestion() {
        val qs = questions.filter { it.category == category }
        if (questionIndex >= qs.size) { showResult(); return }
        val q = qs[questionIndex]
        frame("$category • सवाल ${questionIndex + 1}/${qs.size}")
        root.addView(text(q.question, 20f, Color.WHITE, true))
        q.options.forEachIndexed { i, option ->
            root.addView(button(option) {
                if (i == q.answer) { coins += 10; score += 1; saveCoins(); Toast.makeText(this, "+10 Coins! सही जवाब", Toast.LENGTH_SHORT).show() }
                else Toast.makeText(this, "गलत जवाब! अगला सवाल", Toast.LENGTH_SHORT).show()
                questionIndex++
                showQuestion()
            })
        }
        root.addView(button("🏠 Home", { showHome() }))
    }

    private fun showResult() {
        frame("Quiz पूरा हुआ!")
        root.addView(text("आपका स्कोर: $score", 24f, Color.rgb(245,185,66), true))
        root.addView(text("सही जवाब पर 10 Coins मिले।", 16f))
        root.addView(button("फिर से खेलें", { questionIndex = 0; score = 0; showQuestion() }))
        root.addView(button("Home", { showHome() }))
    }

    private fun showWallet() {
        frame("Coins Wallet")
        root.addView(text("आपके पास $coins Coins हैं।", 22f, Color.rgb(245,185,66), true))
        root.addView(text("आगे चलकर Coins से Hints और नए Quiz Packs unlock होंगे। Rewarded Ads का विकल्प बाद में AdMob जोड़कर आएगा।", 15f, Color.LTGRAY))
        root.addView(button("Home", { showHome() }))
    }
}

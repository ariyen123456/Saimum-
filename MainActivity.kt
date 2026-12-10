package com.vp.payment

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {

    private val bg = Color.parseColor("#0B1120")
    private val card = Color.parseColor("#151E33")
    private val accent = Color.parseColor("#4F46E5")
    private val green = Color.parseColor("#16A34A")
    private val muted = Color.parseColor("#93A0BD")

    private val prefs by lazy { getSharedPreferences("vp", MODE_PRIVATE) }
    private lateinit var content: LinearLayout
    private var tab = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = card

        val root = column()
        root.setBackgroundColor(bg)

        content = column()
        content.setPadding(dp(16), dp(16), dp(16), dp(16))
        val scroll = ScrollView(this)
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val nav = LinearLayout(this)
        nav.setBackgroundColor(card)
        listOf("হোম", "লেনদেন", "সেটিংস").forEachIndexed { i, name ->
            val b = button(name, card)
            b.setOnClickListener { tab = i; render() }
            nav.addView(b, LinearLayout.LayoutParams(0, dp(56), 1f))
        }
        root.addView(nav)

        setContentView(root)
        render()
    }

    private fun render() {
        content.removeAllViews()
        content.addView(text("VP PAYMENT SYSTEM", 20f, Color.WHITE))
        when (tab) {
            0 -> home()
            1 -> history()
            else -> settings()
        }
    }

    private fun home() {
        val on = prefs.getBoolean("on", false)
        val toggle = button(if (on) "■ বন্ধ করুন" else "▶ চালু করুন", if (on) green else accent)
        toggle.setOnClickListener {
            prefs.edit().putBoolean("on", !on).apply()
            render()
        }
        addCard(
            text(if (on) "অ্যাপ: চালু" else "অ্যাপ: বন্ধ", 18f, Color.WHITE),
            toggle
        )
        addCard(
            text("SMS শনাক্ত: ০", 16f, Color.WHITE),
            text("পেমেন্ট এসেছে: ০", 16f, Color.WHITE),
            text("সফল যাচাই: ০", 16f, Color.WHITE),
            text("অপেক্ষমাণ: ০", 16f, Color.WHITE),
            text("ব্যর্থ যাচাই: ০", 16f, Color.WHITE)
        )
        addCard(
            text("সার্ভার: যুক্ত হয়নি", 15f, muted),
            text("শেষ সিঙ্ক: —", 15f, muted),
            text("SMS শনাক্তকরণ এখনো যোগ করা হয়নি", 13f, muted)
        )
    }

    private fun history() {
        addCard(text("এখনো কোনো লেনদেন নেই", 16f, muted))
    }

    private fun settings() {
        val switches = listOf("bKash", "Nagad", "Rocket").map { name ->
            val s = Switch(this)
            s.text = "$name SMS"
            s.textSize = 16f
            s.setTextColor(Color.WHITE)
            s.isChecked = prefs.getBoolean(name, true)
            s.setPadding(0, dp(10), 0, dp(10))
            s.setOnCheckedChangeListener { _, checked ->
                prefs.edit().putBoolean(name, checked).apply()
            }
            s
        }
        addCard(*switches.toTypedArray())
    }

    private fun addCard(vararg views: View) {
        val box = column()
        box.background = rounded(card)
        box.setPadding(dp(16), dp(14), dp(16), dp(14))
        views.forEach { box.addView(it, LinearLayout.LayoutParams(-1, -2)) }
        val params = LinearLayout.LayoutParams(-1, -2)
        params.topMargin = dp(12)
        content.addView(box, params)
    }

    private fun column(): LinearLayout {
        val l = LinearLayout(this)
        l.orientation = LinearLayout.VERTICAL
        return l
    }

    private fun text(value: String, size: Float, color: Int): TextView {
        val t = TextView(this)
        t.text = value
        t.textSize = size
        t.setTextColor(color)
        t.setPadding(0, dp(5), 0, dp(5))
        return t
    }

    private fun button(label: String, color: Int): Button {
        val b = Button(this)
        b.text = label
        b.isAllCaps = false
        b.gravity = Gravity.CENTER
        b.setTextColor(Color.WHITE)
        b.background = rounded(color)
        return b
    }

    private fun rounded(color: Int): GradientDrawable {
        val g = GradientDrawable()
        g.setColor(color)
        g.cornerRadius = dp(14).toFloat()
        return g
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}

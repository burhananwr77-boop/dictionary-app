package com.burhan.dictionary

import android.app.Activity
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private lateinit var prefs: SharedPreferences
    private lateinit var root: LinearLayout
    private lateinit var header: LinearLayout
    private lateinit var searchBtn: Button
    private lateinit var result: TextView
    private lateinit var input: EditText
    private var words = listOf<Pair<String, String>>()
    private val colors = listOf(0xFF00897B.toInt(), 0xFF6A1B9A.toInt(), 0xFF1565C0.toInt(), 0xFF212121.toInt())
    private val colorNames = listOf("أخضر", "بنفسجي", "أزرق", "أسود")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("settings", MODE_PRIVATE)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(30, 60, 30, 60)
        }
        header.addView(TextView(this).apply {
            text = "📖 قاموسي"
            textSize = 34f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        })
        header.addView(TextView(this).apply {
            text = "إنجليزي ⇄ عربي • يعمل بدون إنترنت"
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        })
        root.addView(header)

        val settingsRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        settingsRow.addView(Button(this).apply {
            text = "🎨 اللون"
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
            setOnClickListener {
                val next = (prefs.getInt("color", 0) + 1) % colors.size
                prefs.edit().putInt("color", next).apply()
                applyColor()
                Toast.makeText(this@MainActivity, colorNames[next], Toast.LENGTH_SHORT).show()
            }
        })
        settingsRow.addView(Button(this).apply {
            text = "🔠 الخط +"
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
            setOnClickListener {
                val size = prefs.getInt("font", 20)
                prefs.edit().putInt("font", if (size >= 30) 18 else size + 2).apply()
                result.textSize = prefs.getInt("font", 20).toFloat()
            }
        })
        root.addView(settingsRow)

        input = EditText(this).apply {
            hint = "اكتب كلمة إنجليزية أو عربية…"
            textSize = 20f
        }
        root.addView(input)
        searchBtn = Button(this).apply {
            text = "🔍 بحث / ترجمة"
            textSize = 18f
            setTextColor(Color.WHITE)
            setOnClickListener { search() }
        }
        root.addView(searchBtn)
        result = TextView(this).apply {
            text = "جاري تحميل القاموس…"
            textSize = prefs.getInt("font", 20).toFloat()
            setPadding(20, 30, 20, 20)
        }
        root.addView(ScrollView(this).apply { addView(result) })
        setContentView(root)
        applyColor()
        loadDictionary()
    }

    private fun applyColor() {
        val c = colors[prefs.getInt("color", 0)]
        header.background = GradientDrawable().apply {
            cornerRadius = 40f
            setColor(c)
        }
        searchBtn.background = GradientDrawable().apply {
            cornerRadius = 30f
            setColor(c)
        }
    }

    private fun loadDictionary() {
        thread {
            val list = mutableListOf<Pair<String, String>>()
            try {
                assets.open("dictionary.tsv").bufferedReader().forEachLine {
                    val p = it.split("\t")
                    if (p.size >= 2) list.add(p[0].trim() to p[1].trim())
                }
            } catch (e: Exception) {
                list.addAll(listOf("hello" to "مرحباً", "book" to "كتاب", "water" to "ماء", "love" to "حب", "school" to "مدرسة"))
            }
            words = list
            runOnUiThread { result.text = "جاهز ✅ عدد الكلمات: ${words.size}\nاكتب كلمة واضغط بحث" }
        }
    }

    private fun search() {
        val q = input.text.toString().trim().lowercase()
        if (q.isEmpty()) return
        val found = words.filter {
            it.first.lowercase() == q || it.second == q ||
            it.first.lowercase().startsWith(q) || it.second.startsWith(q)
        }.take(50)
        result.text = if (found.isEmpty()) "ما لقيت نتيجة لـ: $q"
        else found.joinToString("\n\n") { "${it.first}  =  ${it.second}" }
    }
}

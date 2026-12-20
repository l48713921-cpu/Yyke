package ir.am3n.persian.tts.sample

import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.activity.ComponentActivity
import ir.am3n.persian.tts.PersianTextToSpeech

class MainActivity : ComponentActivity() {
    private var tts: PersianTextToSpeech? = null
    private var ready = false
    private lateinit var input: EditText
    private lateinit var status: TextView
    private var voice = "gyro"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = "متن‌خوان فارسی آفلاین"
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            layoutDirection = LinearLayout.LAYOUT_DIRECTION_RTL
        }
        val heading = TextView(this).apply {
            text = "متن‌خوان فارسی"
            textSize = 25f
            gravity = Gravity.CENTER
        }
        root.addView(heading, LinearLayout.LayoutParams(-1, -2))
        status = TextView(this).apply {
            text = "در حال آماده‌سازی موتور آفلاین..."
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, 18, 0, 18)
        }
        root.addView(status)
        val label = TextView(this).apply { text = "انتخاب صدا"; textSize = 17f }
        root.addView(label)
        val voices = Spinner(this)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
            listOf("Gyro – صدای اول فارسی", "Mana – صدای دوم فارسی"))
        voices.adapter = adapter
        voices.setSelection(0)
        root.addView(voices, LinearLayout.LayoutParams(-1, -2))
        input = EditText(this).apply {
            hint = "متن فارسی را اینجا بنویس..."
            textSize = 18f
            gravity = Gravity.TOP or Gravity.RIGHT
            minLines = 6
            setPadding(12, 12, 12, 12)
        }
        val editParams = LinearLayout.LayoutParams(-1, 0, 1f)
        editParams.setMargins(0, 20, 0, 16)
        root.addView(input, editParams)
        val speak = Button(this).apply { text = "خواندن متن" }
        val stop = Button(this).apply { text = "توقف" }
        root.addView(speak)
        root.addView(stop)
        setContentView(root)

        voices.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                val next = if (position == 0) "gyro" else "mana"
                if (next != voice || tts == null) {
                    voice = next
                    initEngine()
                }
            }
        }
        speak.setOnClickListener {
            val text = input.text.toString().trim()
            if (text.isEmpty()) {
                Toast.makeText(this, "اول متن را وارد کن", Toast.LENGTH_SHORT).show()
            } else if (ready) {
                tts?.speak(text, PersianTextToSpeech.QUEUE_FLUSH, null, "read")
            } else {
                Toast.makeText(this, "موتور هنوز آماده نیست", Toast.LENGTH_SHORT).show()
            }
        }
        stop.setOnClickListener { tts?.stop(); status.text = "متوقف شد" }
        initEngine()
    }

    private fun initEngine() {
        ready = false
        tts?.shutdown()
        status.text = "در حال بارگذاری صدای انتخاب‌شده..."
        tts = PersianTextToSpeech(context = this, voice = voice) { result ->
            ready = result == PersianTextToSpeech.SUCCESS
            status.text = if (ready) "آماده و کاملاً آفلاین" else "بارگذاری موتور ناموفق بود"
        }
    }

    override fun onDestroy() {
        tts?.shutdown()
        super.onDestroy()
    }
}

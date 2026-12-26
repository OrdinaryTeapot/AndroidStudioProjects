package com.example.attributes

import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val editText = findViewById<EditText>(R.id.editText)

        val btnBlackText = findViewById<Button>(R.id.button_black_text)
        val btnRedText = findViewById<Button>(R.id.button_red_text)
        val btnWhiteBg = findViewById<Button>(R.id.button_white_background)
        val btnYellowBg = findViewById<Button>(R.id.button_yellow_background)
        val btnSize8 = findViewById<Button>(R.id.button_size_8)
        val btnSize24 = findViewById<Button>(R.id.button_size_24)

        btnBlackText.setOnClickListener {
            editText.setTextColor(Color.BLACK)
        }

        btnRedText.setOnClickListener {
            editText.setTextColor(Color.RED)
        }

        btnWhiteBg.setOnClickListener {
            editText.setBackgroundColor(Color.WHITE)
        }

        btnYellowBg.setOnClickListener {
            editText.setBackgroundColor(Color.YELLOW)
        }

        btnSize8.setOnClickListener {
            editText.setTextSize(8f)
        }

        btnSize24.setOnClickListener {
            editText.setTextSize(24f)
        }
    }
}
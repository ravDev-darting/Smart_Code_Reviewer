package com.example.smartcodereviewer

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 👇 STRONGER STATUS BAR COLOR SETTING
        setStatusBarColor()

        setTitle("Smart Code Reviewer")

        val input = findViewById<EditText>(R.id.codeInput)
        val button = findViewById<Button>(R.id.reviewButton)
        val result = findViewById<TextView>(R.id.resultView)

        button.setOnClickListener {
            val code = input.text.toString()
            val reviewer = CodeReviewer()
            result.text = reviewer.review(code)
        }
    }

    private fun setStatusBarColor() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            // Method 1: Direct window approach
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
            window.statusBarColor = Color.parseColor("#1B123F")

            // Method 2: Using WindowInsetsController for API 30+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = false // false = light icons
            }
            // Method 3: For Android 6.0 - 10 (API 23-29)
            else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                // Remove any light status bar flags
                val flags = window.decorView.systemUiVisibility
                window.decorView.systemUiVisibility = flags and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
            }
        }

        // Force a layout update
        window.decorView.requestLayout()
    }
}

// 👇 YOUR CODE HERE (DON'T CHANGE)
class CodeReviewer {

    fun review(code: String): String {

        val issues = mutableListOf<String>()
        val suggestions = mutableListOf<String>()
        val positives = mutableListOf<String>()

        val trimmed = code.trim()

        if (trimmed.isEmpty()) {
            return "⚠️ Please enter some code to review."
        }

        val lines = trimmed.lines().size

        val functions = Regex("""fun\s+([a-zA-Z_][a-zA-Z0-9_]*)\s*\(""")
            .findAll(trimmed)
            .toList()

        // ✅ Detect BAD function names properly
        val badNames = functions.filter {
            val name = it.groupValues[1]
            name.length == 1 // only single-letter names like a, b
        }

        if (badNames.isNotEmpty()) {
            issues.add("Function name is too generic or unclear")
            suggestions.add("Use meaningful names like calculateSquare()")
        }

        // ✅ Only check comments IF code is actually meaningful size
        val isRealCode = lines >= 5

        if (isRealCode && !trimmed.contains("//") && !trimmed.contains("/*")) {
            issues.add("Missing comments in code")
            suggestions.add("Add comments for readability")
        }

        // ✅ Formatting check (only real messy single-line code)
        val isOneLiner = lines == 1

        if (isOneLiner && trimmed.length > 40) {
            issues.add("Code is too compressed (poor readability)")
            suggestions.add("Break into multiple lines")
        }

        // ✅ Positive detection (only when valid function exists)
        val hasReturn = trimmed.contains("return")

        if (functions.isNotEmpty() && hasReturn) {
            positives.add("Good function structure with return usage")
        }

        // ✅ Clean code detection (IMPORTANT FIX)
        if (issues.isEmpty()) {
            positives.add("Code looks clean and maintainable 🎉")
        }

        return buildString {

            append("❌ ISSUES:\n")
            if (issues.isEmpty()) append("- No issues found\n")
            else issues.forEach { append("- $it\n") }

            append("\n💡 SUGGESTIONS:\n")
            if (suggestions.isEmpty()) append("- No suggestions\n")
            else suggestions.forEach { append("- $it\n") }

            append("\n✅ POSITIVE:\n")
            if (positives.isEmpty()) append("- Code is valid\n")
            else positives.forEach { append("- $it\n") }
        }
    }
}
package com.banku.ioslauncher.system

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView

class IosKeyboardService : InputMethodService() {

    private var isShifted = true
    private var isSymbolsMode = false
    private var rootLayout: LinearLayout? = null

    private val letterRows = listOf(
        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
        listOf("SHIFT", "z", "x", "c", "v", "b", "n", "m", "DEL")
    )

    private val symbolRows = listOf(
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
        listOf("-", "/", ":", ";", "(", ")", "$", "&", "@", "\""),
        listOf("ABC", ".", ",", "?", "!", "'", "DEL")
    )

    override fun onCreateInputView(): View {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1C1C1E"))
            setPadding(dp(4), dp(8), dp(4), dp(14))
        }
        rootLayout = container
        rebuildKeys()
        return container
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        isSymbolsMode = false
        isShifted = true
        rebuildKeys()
    }

    private fun rebuildKeys() {
        val container = rootLayout ?: return
        container.removeAllViews()

        val rows = if (isSymbolsMode) symbolRows else letterRows
        rows.forEachIndexed { rowIndex, keys ->
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(46)
                ).apply {
                    bottomMargin = dp(8)
                    if (!isSymbolsMode && rowIndex == 1) {
                        marginStart = dp(16)
                        marginEnd = dp(16)
                    }
                }
            }

            keys.forEach { key ->
                val isSpecial = key in listOf("SHIFT", "DEL", "ABC")
                val weight = when (key) {
                    "SHIFT", "DEL", "ABC" -> 1.45f
                    else -> 1f
                }
                val display = when (key) {
                    "SHIFT" -> if (isShifted) "⬆" else "⇧"
                    "DEL" -> "⌫"
                    "ABC" -> "ABC"
                    else -> if (!isSymbolsMode && isShifted) key.uppercase() else key
                }

                rowLayout.addView(
                    createKeyButton(
                        label = display,
                        isActionKey = isSpecial,
                        isPrimaryBlue = false,
                        isHighlighted = (key == "SHIFT" && isShifted),
                        weight = weight
                    ) {
                        handleKeyPress(key)
                    }
                )
            }
            container.addView(rowLayout)
        }

        // Bottom iOS Row: 123/ABC, space, return
        val bottomRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(46)
            )
        }

        bottomRow.addView(
            createKeyButton(
                label = if (isSymbolsMode) "ABC" else "123",
                isActionKey = true,
                isPrimaryBlue = false,
                isHighlighted = false,
                weight = 1.6f
            ) {
                isSymbolsMode = !isSymbolsMode
                rebuildKeys()
            }
        )

        bottomRow.addView(
            createKeyButton(
                label = "space",
                isActionKey = false,
                isPrimaryBlue = false,
                isHighlighted = false,
                weight = 4.8f
            ) {
                currentInputConnection?.commitText(" ", 1)
            }
        )

        bottomRow.addView(
            createKeyButton(
                label = "return",
                isActionKey = true,
                isPrimaryBlue = true,
                isHighlighted = false,
                weight = 2.0f
            ) {
                handleReturnKey()
            }
        )

        container.addView(bottomRow)
    }

    private fun handleKeyPress(key: String) {
        val ic = currentInputConnection ?: return
        when (key) {
            "SHIFT" -> {
                isShifted = !isShifted
                rebuildKeys()
            }
            "ABC" -> {
                isSymbolsMode = false
                rebuildKeys()
            }
            "DEL" -> {
                val selected = ic.getSelectedText(0)
                if (TextUtils.isEmpty(selected)) {
                    ic.deleteSurroundingText(1, 0)
                } else {
                    ic.commitText("", 1)
                }
            }
            else -> {
                val out = if (!isSymbolsMode && isShifted) key.uppercase() else key
                ic.commitText(out, 1)
                if (!isSymbolsMode && isShifted) {
                    isShifted = false
                    rebuildKeys()
                }
            }
        }
    }

    private fun handleReturnKey() {
        val ic = currentInputConnection ?: return
        val editorInfo = currentInputEditorInfo
        val action = editorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        val handled = when (action) {
            EditorInfo.IME_ACTION_SEARCH,
            EditorInfo.IME_ACTION_GO,
            EditorInfo.IME_ACTION_SEND,
            EditorInfo.IME_ACTION_DONE,
            EditorInfo.IME_ACTION_NEXT -> ic.performEditorAction(action)
            else -> false
        }
        if (!handled) {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }
    }

    private fun createKeyButton(
        label: String,
        isActionKey: Boolean,
        isPrimaryBlue: Boolean,
        isHighlighted: Boolean,
        weight: Float,
        onClick: () -> Unit
    ): TextView {
        val bgColor = when {
            isPrimaryBlue -> Color.parseColor("#0A84FF")
            isHighlighted -> Color.parseColor("#E5E5EA")
            isActionKey -> Color.parseColor("#424246")
            else -> Color.parseColor("#636366")
        }
        val textColor = if (isHighlighted) Color.BLACK else Color.WHITE

        return TextView(this).apply {
            text = label
            setTextColor(textColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, if (label.length > 2) 15f else 20f)
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(bgColor)
                cornerRadius = dp(6).toFloat()
            }
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, weight).apply {
                marginStart = dp(3)
                marginEnd = dp(3)
            }
            setOnClickListener { onClick() }
        }
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}

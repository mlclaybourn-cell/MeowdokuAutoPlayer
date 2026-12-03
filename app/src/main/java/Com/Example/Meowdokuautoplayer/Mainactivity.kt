
package com.example.meowdokuautoplayer

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        fun addField(label: String, defaultValue: String): EditText {
            layout.addView(TextView(this).apply {
                text = label
            })

            val field = EditText(this).apply {
                setSingleLine(true)
                setText(defaultValue)
            }

            layout.addView(field)
            return field
        }

        layout.addView(TextView(this).apply {
            text = "Meowdoku Auto-Player"
            textSize = 24f
        })

        layout.addView(TextView(this).apply {
            text = "Enter the board position and solution."
        })

        val boardX = addField("Board left X coordinate", "100")
        val boardY = addField("Board top Y coordinate", "400")
        val cellSize = addField("Cell size in pixels", "60")

        val boardSize = addField("Board size (example: 9 or 10)", "9")

        val columns = addField(
            "Solution columns (one number per row)",
            "1,2,3,4,5,6,7,8,9"
        )

        layout.addView(Button(this).apply {
            text = "Enable tapping permission"

            setOnClickListener {
                startActivity(
                    Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                )
            }
        })

        layout.addView(Button(this).apply {
            text = "Play solution"

            setOnClickListener {
                val count = boardSize.text.toString().toIntOrNull()
                val solution = columns.text.toString()

                if (count == null || count !in 2..15) {
                    Toast.makeText(
                        this@MainActivity,
                        "Board size must be between 2 and 15.",
                        Toast.LENGTH_LONG
                    ).show()
                    return@setOnClickListener
                }

                val values = solution.split(",")
                    .mapNotNull { it.trim().toIntOrNull() }

                if (values.size != count ||
                    values.any { it !in 1..count } ||
                    values.distinct().size != count
                ) {
                    Toast.makeText(
                        this@MainActivity,
                        "Enter exactly $count unique column numbers from 1 to $count.",
                        Toast.LENGTH_LONG
                    ).show()
                    return@setOnClickListener
                }

                val intent = Intent(
                    this@MainActivity,
                    MeowdokuAccessibilityService::class.java
                )

                intent.action = MeowdokuAccessibilityService.ACTION_PLAY

                intent.putExtra(
                    "boardX",
                    boardX.text.toString().toFloatOrNull() ?: 100f
                )

                intent.putExtra(
                    "boardY",
                    boardY.text.toString().toFloatOrNull() ?: 400f
                )

                intent.putExtra(
                    "cellSize",
                    cellSize.text.toString().toFloatOrNull() ?: 60f
                )

                intent.putExtra("columns", solution)

                sendBroadcast(intent)

                Toast.makeText(
                    this@MainActivity,
                    "Play command sent",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })

        layout.addView(Button(this).apply {
            text = "Cancel"

            setOnClickListener {
                sendBroadcast(
                    Intent(MeowdokuAccessibilityService.ACTION_CANCEL)
                )
            }
        })

        setContentView(layout)
    }
}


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
            text = "Enter the board position and the solution columns."
        })

        val boardX = addField("Board left X coordinate", "100")
        val boardY = addField("Board top Y coordinate", "400")
        val cellSize = addField("Cell size in pixels", "60")

        val columns = addField(
            "Solution columns (10 numbers, 1-10, comma separated)",
            "1,2,3,4,5,6,7,8,9,10"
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

                intent.putExtra(
                    "columns",
                    columns.text.toString()
                )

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

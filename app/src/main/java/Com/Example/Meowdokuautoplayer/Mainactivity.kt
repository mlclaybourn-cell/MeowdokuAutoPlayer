
package com.example.meowdokuautoplayer

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.Context
import android.media.projection.MediaProjectionManager
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.os.Build
import android.widget.ImageView
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint

class MainActivity : Activity() {

    companion object {
        private const val CAPTURE_REQUEST = 1001
    }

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
            text = "Screen capture"
        })

        layout.addView(Button(this).apply {
            text = "Capture screen"

            setOnClickListener {
                val manager = getSystemService(
                    Context.MEDIA_PROJECTION_SERVICE
                ) as MediaProjectionManager

                startActivityForResult(
                    manager.createScreenCaptureIntent(),
                    CAPTURE_REQUEST
                )
            }
        })
        
        layout.addView(Button(this).apply {
            text = "STOP SCREEN SHARING"

            setOnClickListener {
                val stopIntent = Intent(
                    this@MainActivity,
                    ScreenCaptureService::class.java
                )

                stopIntent.action = ScreenCaptureService.ACTION_STOP
                startService(stopIntent)

                Toast.makeText(
                    this@MainActivity,
                    "Screen capture stopped.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
        
        
        val capturePreview = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                500
            )
        }

        layout.addView(Button(this).apply {
            text = "Preview captured screen"

            setOnClickListener {
                val frame = ScreenCaptureService.latestFrame

                if (frame == null) {
                    Toast.makeText(
                        this@MainActivity,
                        "No screenshot received yet. Wait a few seconds.",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    capturePreview.setImageBitmap(
                        frame.copy(
                            android.graphics.Bitmap.Config.ARGB_8888,
                            false
                        )
                    )
                }
            }
        })

        layout.addView(capturePreview)

        layout.addView(TextView(this).apply {
            text = "Enter the board information to solve."
        })


        val boardX = addField("Board left X coordinate", "100")
        val boardY = addField("Board top Y coordinate", "400")
        val cellSize = addField("Cell size in pixels", "60")
        val boardSize = addField("Board size (2 to 15)", "9")
        val detectionStatus = TextView(this).apply {
    text = "Board not detected yet."
}
layout.addView(detectionStatus)

layout.addView(Button(this).apply {
    text = "DETECT BOARD"

    setOnClickListener {
        val frame = ScreenCaptureService.latestFrame?.copy(
            Bitmap.Config.ARGB_8888,
            false
        )

        if (frame == null) {
            detectionStatus.text =
                "No screenshot. Start screen capture first."
            return@setOnClickListener
        }

        detectionStatus.text = "Analyzing screen..."

        Thread {
            val diagnostic = BoardDetector.diagnose(frame)
val result = BoardDetector.detect(frame)
        

            runOnUiThread {
                if (result == null) {
                    detectionStatus.text =
                        "Board not found.\n$diagnostic"
                } else {
                    boardSize.setText(result.rows.toString())

                    detectionStatus.text =
                        "Detected ${result.rows} x ${result.columns} board\n" +
                        "Left: ${result.left}, Top: ${result.top}\n" +
                        "Right: ${result.right}, Bottom: ${result.bottom}"
                    val overlay = frame.copy(
    Bitmap.Config.ARGB_8888,
    true
)

val canvas = Canvas(overlay)

val paint = Paint().apply {
    color = android.graphics.Color.RED
    style = Paint.Style.STROKE
    strokeWidth = 8f
}

canvas.drawRect(
    result.left.toFloat(),
    result.top.toFloat(),
    result.right.toFloat(),
    result.bottom.toFloat(),
    paint
)

capturePreview.setImageBitmap(overlay)
frame.recycle()

                }
            }
        }.start()
    }
})

        val regions = addField(
            "Region IDs, row by row, comma separated",
            ""
        )

        val fixedColumns = addField(
            "Fixed cat columns (0 means empty row)",
            ""
        )

        layout.addView(TextView(this).apply {
            text = "Enter one region number per square. " +
                "Use exactly N different region numbers for an N x N board."
        })

        layout.addView(TextView(this).apply {
            text = "Fixed columns: enter one number per row. " +
                "Use 0 for rows without a cat."
        })

        layout.addView(Button(this).apply {
            text = "Enable tapping permission"

            setOnClickListener {
                startActivity(
                    Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                )
            }
        })

        layout.addView(Button(this).apply {
            text = "Solve and play"

            setOnClickListener {
                val count = boardSize.text.toString().toIntOrNull()

                if (count == null || count !in 2..15) {
                    Toast.makeText(
                        this@MainActivity,
                        "Board size must be between 2 and 15.",
                        Toast.LENGTH_LONG
                    ).show()
                    return@setOnClickListener
                }

                val regionValues = regions.text.toString()
                    .split(",")
                    .map { it.trim().toIntOrNull() }

                if (regionValues.size != count * count ||
                    regionValues.any { it == null }
                ) {
                    Toast.makeText(
                        this@MainActivity,
                        "Enter exactly ${count * count} region numbers.",
                        Toast.LENGTH_LONG
                    ).show()
                    return@setOnClickListener
                }

                val regionIds = regionValues.map { it!! }.distinct()

                if (regionIds.size != count) {
                    Toast.makeText(
                        this@MainActivity,
                        "Use exactly $count different region IDs.",
                        Toast.LENGTH_LONG
                    ).show()
                    return@setOnClickListener
                }

                val regionGrid = Array(count) { row ->
                    IntArray(count) { column ->
                        regionValues[row * count + column]!!
                    }
                }

                val fixedValues = fixedColumns.text.toString()
                    .split(",")
                    .map { it.trim().toIntOrNull() }

                if (fixedValues.size != count ||
                    fixedValues.any {
                        it == null || it !in 0..count
                    }
                ) {
                    Toast.makeText(
                        this@MainActivity,
                        "Enter $count fixed columns. Use 0 for empty rows.",
                        Toast.LENGTH_LONG
                    ).show()
                    return@setOnClickListener
                }

                val fixed = fixedValues.map { it!! }

                val solution = PuzzleSolver.solve(
                    count,
                    regionGrid,
                    fixed
                )

                if (solution == null) {
                    Toast.makeText(
                        this@MainActivity,
                        "No valid solution found.",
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

                intent.putExtra(
                    "columns",
                    solution.joinToString(",")
                )

                sendBroadcast(intent)

                Toast.makeText(
                    this@MainActivity,
                    "Solution found: ${solution.joinToString(", ")}",
                    Toast.LENGTH_LONG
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

        val scrollView = android.widget.ScrollView(this)
scrollView.addView(layout)
setContentView(scrollView)
    }

    @Deprecated("Deprecated in Android, but retained for compatibility")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == CAPTURE_REQUEST) {
            if (resultCode == RESULT_OK && data != null) {

                val serviceIntent = Intent(
                    this,
                    ScreenCaptureService::class.java
                )

                serviceIntent.action = ScreenCaptureService.ACTION_START
                serviceIntent.putExtra(
                    ScreenCaptureService.EXTRA_RESULT_CODE,
                    resultCode
                )
                serviceIntent.putExtra(
                    ScreenCaptureService.EXTRA_DATA,
                    data
                )

                if (Build.VERSION.SDK_INT >= 26) {
                    startForegroundService(serviceIntent)
                } else {
                    startService(serviceIntent)
                }

                Toast.makeText(
                    this,
                    "Screen capture permission granted.",
                    Toast.LENGTH_LONG
                ).show()

            } else {
                Toast.makeText(
                    this,
                    "Screen capture was cancelled.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}

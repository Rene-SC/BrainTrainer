package com.example.braintrainer

import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList

data class GameResult(val score: Int, val total: Int, val level: String, val date: String)

class MainActivity : AppCompatActivity() {


    private lateinit var menuLayout: LinearLayout
    private lateinit var gameLayout: ConstraintLayout

    // Variables
    private lateinit var timerTextView: TextView
    private lateinit var scoreTextView: TextView
    private lateinit var operationTextView: TextView
    private lateinit var resultTextView: TextView
    private lateinit var btn1: Button
    private lateinit var btn2: Button
    private lateinit var btn3: Button
    private lateinit var btn4: Button
    private lateinit var playAgainButton: Button
    private lateinit var backToMenuButton: Button

    private var score = 0
    private var totalQuestions = 0
    private var correctAnswer = 0
    private var currentLevel = "Fácil"
    private val history = ArrayList<GameResult>()
    private var gameActive = false
    private var countDownTimer: CountDownTimer? = null


    private var gameTimeMillis: Long = 60000

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        menuLayout = findViewById(R.id.menuLayout)
        gameLayout = findViewById(R.id.gameLayout)


        timerTextView = findViewById(R.id.timerTextView)
        scoreTextView = findViewById(R.id.scoreTextView)
        operationTextView = findViewById(R.id.operationTextView)
        resultTextView = findViewById(R.id.resultTextView)
        btn1 = findViewById(R.id.button0)
        btn2 = findViewById(R.id.button1)
        btn3 = findViewById(R.id.button2)
        btn4 = findViewById(R.id.button3)
        playAgainButton = findViewById(R.id.playAgainButton)
        backToMenuButton = findViewById(R.id.backToMenuButton)


        findViewById<Button>(R.id.btnMenuJugar).setOnClickListener { showLevelSelector() }
        findViewById<Button>(R.id.btnMenuRecords).setOnClickListener { showHistory() }
        findViewById<Button>(R.id.btnMenuAjustes).setOnClickListener { showSettings() }
        findViewById<Button>(R.id.btnMenuSalir).setOnClickListener { finish() }
    }

    private fun showLevelSelector() {
        val levels = arrayOf("Fácil", "Intermedio", "Avanzado")
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Selecciona el nivel")
        builder.setItems(levels) { _, which ->
            // Ocultar menú, mostrar juego
            menuLayout.visibility = View.GONE
            gameLayout.visibility = View.VISIBLE
            setupGame(levels[which])
        }
        builder.show()
    }

    private fun setupGame(level: String) {
        currentLevel = level
        score = 0
        totalQuestions = 0
        scoreTextView.text = "0/0"
        resultTextView.text = "Nivel: $currentLevel"
        gameActive = true
        playAgainButton.visibility = View.INVISIBLE
        backToMenuButton.visibility = View.INVISIBLE
        startTimer()
        newQuestion()
    }

    private fun startTimer() {
        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(gameTimeMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timerTextView.text = "${millisUntilFinished / 1000}s"
            }
            override fun onFinish() {
                gameActive = false
                timerTextView.text = "0s"
                resultTextView.text = "¡Tiempo terminado!"
                playAgainButton.visibility = View.VISIBLE
                backToMenuButton.visibility = View.VISIBLE

                val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                val currentTime = dateFormat.format(Date())
                history.add(GameResult(score, totalQuestions, currentLevel, currentTime))
            }
        }.start()
    }

    private fun newQuestion() {
        val random = Random()
        var a: Int
        var b: Int
        var operator: String

        when (currentLevel) {
            "Fácil" -> {
                a = random.nextInt(11)
                b = random.nextInt(11)
                operator = if (random.nextBoolean()) "+" else "-"
            }
            "Intermedio" -> {
                a = random.nextInt(21)
                b = random.nextInt(21)
                val ops = listOf("+", "-", "*")
                operator = ops[random.nextInt(3)]
            }
            else -> {
                a = random.nextInt(50) + 1
                b = random.nextInt(50) + 1
                val ops = listOf("+", "-", "*", "/")
                operator = ops[random.nextInt(4)]
            }
        }

        correctAnswer = when (operator) {
            "+" -> a + b
            "-" -> a - b
            "*" -> a * b
            else -> if (b != 0) a / b else a
        }

        operationTextView.text = "$a $operator $b"

        val answers = ArrayList<Int>()
        answers.add(correctAnswer)
        while (answers.size < 4) {
            val wrong = correctAnswer + random.nextInt(10) - 5
            if (wrong != correctAnswer && !answers.contains(wrong)) answers.add(wrong)
        }
        answers.shuffle()

        btn1.text = answers[0].toString()
        btn2.text = answers[1].toString()
        btn3.text = answers[2].toString()
        btn4.text = answers[3].toString()
    }

    fun chooseAnswer(view: View) {
        if (!gameActive) return
        val tappedButton = view as Button
        if (tappedButton.text == correctAnswer.toString()) {
            score++
            resultTextView.text = "¡Correcto!"
        } else {
            resultTextView.text = "¡Incorrecto!"
        }
        totalQuestions++
        scoreTextView.text = "$score/$totalQuestions"
        newQuestion()
    }

    fun playAgain(view: View) { showLevelSelector() }
    fun backToMenu(view: View) {
        gameLayout.visibility = View.GONE
        menuLayout.visibility = View.VISIBLE
    }

    private fun showHistory() {
        if (history.isEmpty()) {
            Toast.makeText(this, "Juega una partida para ver los scores", Toast.LENGTH_SHORT).show()
            return
        }


        val dialogView = layoutInflater.inflate(R.layout.dialog_scores, null)
        val builder = AlertDialog.Builder(this)
        builder.setView(dialogView)
        val dialog = builder.create()


        val averagesTextView = dialogView.findViewById<TextView>(R.id.averagesTextView)
        val scoresListContainer = dialogView.findViewById<LinearLayout>(R.id.scoresListContainer)
        val btnOkScores = dialogView.findViewById<Button>(R.id.btnOkScores)


        val generalAvg = history.map { it.score }.average()
        var averagesText = "Promedio General: ${"%.2f".format(generalAvg)} pts\n"

        val levels = listOf("Fácil", "Intermedio", "Avanzado")
        levels.forEach { lvl ->
            val lvlHistory = history.filter { it.level == lvl }
            if (lvlHistory.isNotEmpty()) {
                val avg = lvlHistory.map { it.score }.average()
                averagesText += "Promedio $lvl: ${"%.2f".format(avg)} pts  "
            }
        }
        averagesTextView.text = averagesText


        history.forEach { res ->
            val itemLayout = LinearLayout(this)
            itemLayout.orientation = LinearLayout.HORIZONTAL
            itemLayout.setPadding(0, 16, 0, 16)
            itemLayout.gravity = android.view.Gravity.CENTER_VERTICAL


            val icon = android.widget.ImageView(this)
            icon.setImageResource(android.R.drawable.btn_star) // Estrella nativa de Android
            icon.layoutParams = LinearLayout.LayoutParams(60, 60).apply { setMargins(0, 0, 16, 0) }
            itemLayout.addView(icon)

            // Puntaje 
            val scoreText = TextView(this)
            scoreText.text = "${res.score}/${res.total} "
            scoreText.textSize = 18f
            scoreText.setTypeface(null, android.graphics.Typeface.BOLD)
            scoreText.setTextColor(android.graphics.Color.parseColor("#6B4FA9"))
            itemLayout.addView(scoreText)

            // Nivelez
            val levelText = TextView(this)
            val levelEng = when(res.level) {
                "Fácil" -> "EASY"
                "Intermedio" -> "MEDIUM"
                else -> "HARD"
            }
            levelText.text = "($levelEng)"
            levelText.textSize = 12f
            levelText.setTextColor(android.graphics.Color.parseColor("#56CCF2"))
            levelText.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            itemLayout.addView(levelText)

            // Fecha
            val dateText = TextView(this)
            dateText.text = res.date
            dateText.textSize = 12f
            dateText.setTextColor(android.graphics.Color.parseColor("#6FCF97"))
            itemLayout.addView(dateText)


            scoresListContainer.addView(itemLayout)
        }


        btnOkScores.setOnClickListener { dialog.dismiss() }


        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
    }

    private fun showSettings() {
        val options = arrayOf("30 segundos", "60 segundos", "90 segundos")
        val values = arrayOf(30000L, 60000L, 90000L)

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Configurar tiempo de juego")
        builder.setItems(options) { _, which ->
            gameTimeMillis = values[which]
            Toast.makeText(this, "Tiempo actualizado a ${options[which]}", Toast.LENGTH_SHORT).show()
        }
        builder.show()
    }
}
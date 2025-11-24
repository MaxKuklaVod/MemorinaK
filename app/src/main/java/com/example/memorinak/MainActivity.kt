package com.example.memorinak

import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast // Импортируем для вывода Toast сообщений
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.*

class MainActivity : AppCompatActivity() {

    private val openedCards = mutableListOf<ImageView>()
    private var isClickBlocked = false
    private val allCards = ArrayList<ImageView>()
    private var matchedPairsCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val mainLayout = LinearLayout(applicationContext)
        mainLayout.orientation = LinearLayout.VERTICAL
        mainLayout.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        mainLayout.setBackgroundColor(Color.parseColor("#3F51B5"))
        mainLayout.gravity = Gravity.CENTER_VERTICAL

        val displayMetrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(displayMetrics)
        val screenWidth = displayMetrics.widthPixels

        val cardMarginDp = 8
        val cardMarginPx = dpToPx(cardMarginDp)

        val numCardsInRow = 4
        val finalCardWidth = (screenWidth / numCardsInRow) - (cardMarginPx * 2)

        val cardParams = LinearLayout.LayoutParams(finalCardWidth, finalCardWidth).apply {
            setMargins(cardMarginPx, cardMarginPx, cardMarginPx, cardMarginPx)
        }

        val cardFaceDrawables = mutableListOf(
            R.drawable.card_face_1, R.drawable.card_face_2, R.drawable.card_face_3,
            R.drawable.card_face_4, R.drawable.card_face_5, R.drawable.card_face_6,
            R.drawable.card_face_7, R.drawable.card_face_8
        )

        val shuffledCardFaceIds = (cardFaceDrawables + cardFaceDrawables).toMutableList()
        Collections.shuffle(shuffledCardFaceIds)

        for (i in 0 until 16) {
            val card = ImageView(applicationContext).apply {
                setImageResource(R.drawable.card_back)
                layoutParams = cardParams
                scaleType = ImageView.ScaleType.FIT_CENTER
                setBackgroundColor(Color.WHITE)
                setPadding(dpToPx(4), dpToPx(4), dpToPx(4), dpToPx(4))
                tag = shuffledCardFaceIds[i]
                setOnClickListener(cardClickListener)
            }
            allCards.add(card)
        }

        val rows = Array(4) {
            LinearLayout(applicationContext).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                gravity = Gravity.CENTER_HORIZONTAL
            }
        }

        var count = 0
        for (view in allCards) {
            val rowIdx: Int = count / numCardsInRow
            rows[rowIdx].addView(view)
            count++
        }

        for (row in rows) {
            mainLayout.addView(row)
        }

        setContentView(mainLayout)
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    private val cardClickListener = View.OnClickListener { view ->
        if (view !is ImageView || isClickBlocked) {
            return@OnClickListener
        }

        if (openedCards.contains(view) || view.visibility == View.INVISIBLE) {
            return@OnClickListener
        }

        val faceUpDrawableId = view.tag as Int
        view.setImageResource(faceUpDrawableId)
        openedCards.add(view)

        if (openedCards.size == 2) {
            isClickBlocked = true
            GlobalScope.launch(Dispatchers.Main) {
                checkMatch()
            }
        }
    }

    private suspend fun checkMatch() {
        val card1 = openedCards[0]
        val card2 = openedCards[1]

        if (card1.tag == card2.tag) {
            delay(500)
            card1.visibility = View.INVISIBLE
            card2.visibility = View.INVISIBLE
            matchedPairsCount++
            checkWin()
        } else {
            delay(1000)
            card1.setImageResource(R.drawable.card_back)
            card2.setImageResource(R.drawable.card_back)
        }

        openedCards.clear()
        isClickBlocked = false
    }

    private fun checkWin() {
        if (matchedPairsCount == 8) {
            Toast.makeText(applicationContext, "Вы выиграли!", Toast.LENGTH_LONG).show()
        }
    }
}
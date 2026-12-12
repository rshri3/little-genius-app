package com.example.data.curriculum

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AquaTeal
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BubblegumPink
import com.example.ui.theme.IndigoPlay
import com.example.ui.theme.LimePop
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyCoral
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.TangerineOrange

data class NumberItem(
    val value: Int,
    val devanagariNumeral: String,
    val englishWord: String,
    val hindiWord: String,
    val objectEmoji: String,
    val accentColor: Color
)

data class MultiplicationRow(
    val table: Int,
    val multiplier: Int,
    val product: Int,
    val spokenEnglish: String
)

object NumbersAndTablesCurriculum {

    private val palette = listOf(
        SunnyCoral, SkyBlue, MeadowGreen, TangerineOrange,
        BerryPurple, BubblegumPink, AquaTeal, IndigoPlay,
        SunshineGold, LimePop
    )

    private val countingEmojis = listOf(
        "⭐", "🍎", "🎈", "🦋", "🍓", "🌸", "🐝", "🍒", "🧁", "🚀"
    )

    private val englishOnes = arrayOf(
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
        "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
        "Seventeen", "Eighteen", "Nineteen"
    )

    private val englishTens = arrayOf(
        "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
    )

    private val hindiNumberWords = arrayOf(
        "",
        "एक", "दो", "तीन", "चार", "पाँच", "छह", "सात", "आठ", "नौ", "दस",
        "ग्यारह", "बारह", "तेरह", "चौदह", "पंद्रह", "सोलह", "सत्रह", "अठारह", "उन्नीस", "बीस",
        "इक्कीस", "बाईस", "तेईस", "चौबीस", "पच्चीस", "छब्बीस", "सत्ताईस", "अट्ठाईस", "उनतीस", "तीस",
        "इकतीस", "बत्तीस", "तैंतीस", "चौंतीस", "पैंतीस", "छत्तीस", "सैंतीस", "अड़तीस", "उनतालीस", "चालीस",
        "इकतालीस", "बयालीस", "तैंतालीस", "चौवालीस", "पैंतालीस", "छियालीस", "सैंतालीस", "अड़तालीस", "उनचास", "पचास",
        "इक्यावन", "बावन", "तिरेपन", "चौवन", "पचपन", "छप्पन", "सत्तावन", "अट्ठावन", "उनसठ", "साठ",
        "इकसठ", "बासठ", "तिरसठ", "चौंसठ", "पैंसठ", "छियासठ", "सड़सठ", "अड़सठ", "उनहत्तर", "सत्तर",
        "इकहत्तर", "बहत्तर", "तिहत्तर", "चौहत्तर", "पचहत्तर", "छियत्तर", "सतहत्तर", "अठहत्तर", "उनासी", "अस्सी",
        "इक्यासी", "बयासी", "तिरासी", "चौरासी", "पचासी", "छियासी", "सत्तासी", "अट्ठासी", "नवासी", "नब्बे",
        "इक्यानवे", "बानवे", "तिरानवे", "चौरानवे", "पचानवे", "छियानवे", "सत्तानवे", "अट्ठानवे", "निन्यानवे", "सौ"
    )

    private fun toDevanagariDigits(number: Int): String {
        val map = charArrayOf('०', '१', '२', '३', '४', '५', '६', '७', '८', '९')
        return number.toString().map { ch ->
            if (ch in '0'..'9') map[ch - '0'] else ch
        }.joinToString("")
    }

    fun englishWordFor(n: Int): String = when {
        n == 0 -> "Zero"
        n < 20 -> englishOnes[n]
        n < 100 -> {
            val tens = englishTens[n / 10]
            val ones = n % 10
            if (ones == 0) tens else "$tens ${englishOnes[ones]}"
        }
        n == 100 -> "One Hundred"
        else -> n.toString()
    }

    val numbers1To100: List<NumberItem> = (1..100).map { n ->
        NumberItem(
            value = n,
            devanagariNumeral = toDevanagariDigits(n),
            englishWord = englishWordFor(n),
            hindiWord = hindiNumberWords[n],
            objectEmoji = countingEmojis[(n - 1) % countingEmojis.size],
            accentColor = palette[(n - 1) % palette.size]
        )
    }

    private val multiplierSpokenPlurals = arrayOf(
        "", "ones", "twos", "threes", "fours", "fives",
        "sixes", "sevens", "eights", "nines", "tens"
    )

    fun multiplicationTable(tableNumber: Int): List<MultiplicationRow> {
        val baseWord = englishWordFor(tableNumber)
        return (1..10).map { m ->
            val product = tableNumber * m
            val productWord = englishWordFor(product)
            MultiplicationRow(
                table = tableNumber,
                multiplier = m,
                product = product,
                spokenEnglish = "$baseWord ${multiplierSpokenPlurals[m]} are $productWord."
            )
        }
    }
}

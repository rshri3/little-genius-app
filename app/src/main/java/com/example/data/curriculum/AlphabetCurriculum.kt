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

data class EnglishLetterItem(
    val upper: String,
    val lower: String,
    val word: String,
    val emoji: String,
    val funHint: String,
    val accentColor: Color
)

data class HindiLetterItem(
    val id: String,
    val letter: String,
    val word: String,
    val englishMeaning: String,
    val emoji: String,
    val isSwar: Boolean,
    val accentColor: Color
)

object AlphabetCurriculum {

    private val palette = listOf(
        SunnyCoral, SkyBlue, MeadowGreen, TangerineOrange,
        BerryPurple, BubblegumPink, AquaTeal, IndigoPlay,
        SunshineGold, LimePop
    )

    private fun colorAt(index: Int): Color = palette[index % palette.size]

    val englishAlphabets: List<EnglishLetterItem> = listOf(
        EnglishLetterItem("A", "a", "Apple", "🍎", "Crunchy red fruit", colorAt(0)),
        EnglishLetterItem("B", "b", "Ball", "⚽", "Bounce and kick!", colorAt(1)),
        EnglishLetterItem("C", "c", "Cat", "🐱", "Says meow!", colorAt(2)),
        EnglishLetterItem("D", "d", "Dog", "🐶", "Friendly puppy", colorAt(3)),
        EnglishLetterItem("E", "e", "Elephant", "🐘", "Big gentle trunk", colorAt(4)),
        EnglishLetterItem("F", "f", "Fish", "🐠", "Swims in water", colorAt(5)),
        EnglishLetterItem("G", "g", "Grapes", "🍇", "Sweet juicy bunch", colorAt(6)),
        EnglishLetterItem("H", "h", "House", "🏠", "Cozy sweet home", colorAt(7)),
        EnglishLetterItem("I", "i", "Ice Cream", "🍦", "Yummy cold treat", colorAt(8)),
        EnglishLetterItem("J", "j", "Jug", "🏺", "Pours cool water", colorAt(9)),
        EnglishLetterItem("K", "k", "Kite", "🪁", "Flies high in the sky", colorAt(0)),
        EnglishLetterItem("L", "l", "Lion", "🦁", "King of the jungle", colorAt(1)),
        EnglishLetterItem("M", "m", "Mango", "🥭", "Sweet golden fruit", colorAt(2)),
        EnglishLetterItem("N", "n", "Nest", "🪺", "Little bird's home", colorAt(3)),
        EnglishLetterItem("O", "o", "Orange", "🍊", "Bright citrus fruit", colorAt(4)),
        EnglishLetterItem("P", "p", "Parrot", "🦜", "Green talking bird", colorAt(5)),
        EnglishLetterItem("Q", "q", "Queen", "👑", "Wears a shiny crown", colorAt(6)),
        EnglishLetterItem("R", "r", "Rabbit", "🐰", "Hops with long ears", colorAt(7)),
        EnglishLetterItem("S", "s", "Sun", "☀️", "Bright warm sunshine", colorAt(8)),
        EnglishLetterItem("T", "t", "Tiger", "🐯", "Bold orange stripes", colorAt(9)),
        EnglishLetterItem("U", "u", "Umbrella", "☂️", "Keeps off the rain", colorAt(0)),
        EnglishLetterItem("V", "v", "Van", "🚐", "Goes on road trips", colorAt(1)),
        EnglishLetterItem("W", "w", "Watch", "⌚", "Tells us the time", colorAt(2)),
        EnglishLetterItem("X", "x", "Xylophone", "🎼", "Makes musical notes", colorAt(3)),
        EnglishLetterItem("Y", "y", "Yak", "🐃", "Fluffy mountain friend", colorAt(4)),
        EnglishLetterItem("Z", "z", "Zebra", "🦓", "Black and white stripes", colorAt(5))
    )

    val hindiSwar: List<HindiLetterItem> = listOf(
        HindiLetterItem("swar_01", "अ", "अनार", "Pomegranate", "🍎", true, colorAt(0)),
        HindiLetterItem("swar_02", "आ", "आम", "Mango", "🥭", true, colorAt(3)),
        HindiLetterItem("swar_03", "इ", "इमली", "Tamarind", "🫛", true, colorAt(2)),
        HindiLetterItem("swar_04", "ई", "ईख", "Sugarcane", "🎋", true, colorAt(6)),
        HindiLetterItem("swar_05", "उ", "उल्लू", "Owl", "🦉", true, colorAt(4)),
        HindiLetterItem("swar_06", "ऊ", "ऊन", "Wool", "🧶", true, colorAt(5)),
        HindiLetterItem("swar_07", "ऋ", "ऋषि", "Sage", "🧘", true, colorAt(1)),
        HindiLetterItem("swar_08", "ए", "एड़ी", "Heel", "🦶", true, colorAt(7)),
        HindiLetterItem("swar_09", "ऐ", "ऐनक", "Spectacles", "👓", true, colorAt(8)),
        HindiLetterItem("swar_10", "ओ", "ओखली", "Mortar", "🥣", true, colorAt(9)),
        HindiLetterItem("swar_11", "औ", "औजार", "Tools", "🛠️", true, colorAt(0)),
        HindiLetterItem("swar_12", "अं", "अंगूर", "Grapes", "🍇", true, colorAt(4)),
        HindiLetterItem("swar_13", "अः", "दुःख", "Sorrow / Ah", "😌", true, colorAt(1))
    )

    val hindiVyanjan: List<HindiLetterItem> = listOf(
        HindiLetterItem("vy_01", "क", "कबूतर", "Pigeon", "🕊️", false, colorAt(0)),
        HindiLetterItem("vy_02", "ख", "खरगोश", "Rabbit", "🐰", false, colorAt(1)),
        HindiLetterItem("vy_03", "ग", "गमला", "Flower Pot", "🪴", false, colorAt(2)),
        HindiLetterItem("vy_04", "घ", "घर", "House", "🏠", false, colorAt(3)),
        HindiLetterItem("vy_05", "ङ", "गंगा", "River Ganga", "🌊", false, colorAt(4)),

        HindiLetterItem("vy_06", "च", "चम्मच", "Spoon", "🥄", false, colorAt(5)),
        HindiLetterItem("vy_07", "छ", "छतरी", "Umbrella", "☂️", false, colorAt(6)),
        HindiLetterItem("vy_08", "ज", "जहाज", "Ship", "🚢", false, colorAt(7)),
        HindiLetterItem("vy_09", "झ", "झंडा", "Flag", "🚩", false, colorAt(8)),
        HindiLetterItem("vy_10", "ञ", "पञ्च", "Five", "✋", false, colorAt(9)),

        HindiLetterItem("vy_11", "ट", "टमाटर", "Tomato", "🍅", false, colorAt(0)),
        HindiLetterItem("vy_12", "ठ", "ठेला", "Cart", "🛒", false, colorAt(1)),
        HindiLetterItem("vy_13", "ड", "डमरू", "Drum", "🥁", false, colorAt(2)),
        HindiLetterItem("vy_14", "ढ", "ढोल", "Dholak", "🪘", false, colorAt(3)),
        HindiLetterItem("vy_15", "ण", "बाण", "Arrow", "🏹", false, colorAt(4)),

        HindiLetterItem("vy_16", "त", "तरबूज", "Watermelon", "🍉", false, colorAt(5)),
        HindiLetterItem("vy_17", "थ", "थर्मस", "Thermos", "🧴", false, colorAt(6)),
        HindiLetterItem("vy_18", "द", "दवात", "Inkpot", "🖋️", false, colorAt(7)),
        HindiLetterItem("vy_19", "ध", "धनुष", "Bow", "🏹", false, colorAt(8)),
        HindiLetterItem("vy_20", "न", "नल", "Water Tap", "🚰", false, colorAt(9)),

        HindiLetterItem("vy_21", "प", "पतंग", "Kite", "🪁", false, colorAt(0)),
        HindiLetterItem("vy_22", "फ", "फल", "Fruits", "🍓", false, colorAt(1)),
        HindiLetterItem("vy_23", "ब", "बत्तख", "Duck", "🦆", false, colorAt(2)),
        HindiLetterItem("vy_24", "भ", "भालू", "Bear", "🐻", false, colorAt(3)),
        HindiLetterItem("vy_25", "म", "मछली", "Fish", "🐠", false, colorAt(4)),

        HindiLetterItem("vy_26", "य", "यज्ञ", "Sacred Fire", "🔥", false, colorAt(5)),
        HindiLetterItem("vy_27", "र", "रथ", "Chariot", "🛞", false, colorAt(6)),
        HindiLetterItem("vy_28", "ल", "लट्टू", "Spinning Top", "🪀", false, colorAt(7)),
        HindiLetterItem("vy_29", "व", "वन", "Forest", "🌳", false, colorAt(8)),

        HindiLetterItem("vy_30", "श", "शेर", "Lion", "🦁", false, colorAt(9)),
        HindiLetterItem("vy_31", "ष", "षट्कोण", "Hexagon", "⬡", false, colorAt(0)),
        HindiLetterItem("vy_32", "स", "सूरज", "Sun", "☀️", false, colorAt(1)),
        HindiLetterItem("vy_33", "ह", "हाथी", "Elephant", "🐘", false, colorAt(2)),

        HindiLetterItem("vy_34", "क्ष", "क्षत्रिय", "Warrior", "🛡️", false, colorAt(3)),
        HindiLetterItem("vy_35", "त्र", "त्रिशूल", "Trident", "🔱", false, colorAt(4)),
        HindiLetterItem("vy_36", "ज्ञ", "ज्ञानी", "Wise Scholar", "📚", false, colorAt(5))
    )

    val allHindiLetters: List<HindiLetterItem> = hindiSwar + hindiVyanjan
}

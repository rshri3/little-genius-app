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

enum class ShapeVisual {
    CIRCLE, SQUARE, TRIANGLE, RECTANGLE, STAR, OVAL
}

data class WorldItem(
    val id: String,
    val categoryId: String,
    val englishName: String,
    val hindiName: String,
    val emoji: String,
    val funFact: String,
    val accentColor: Color,
    val swatchColor: Color? = null,
    val shapeVisual: ShapeVisual? = null
)

object WorldCurriculum {

    val fruits: List<WorldItem> = listOf(
        WorldItem("fr_apple", "fruits", "Apple", "सेब", "🍎", "Sweet and crunchy!", SunnyCoral),
        WorldItem("fr_banana", "fruits", "Banana", "केला", "🍌", "Soft yellow fruit!", SunshineGold),
        WorldItem("fr_mango", "fruits", "Mango", "आम", "🥭", "King of fruits!", TangerineOrange),
        WorldItem("fr_orange", "fruits", "Orange", "संतरा", "🍊", "Full of Vitamin C!", TangerineOrange),
        WorldItem("fr_grapes", "fruits", "Grapes", "अंगूर", "🍇", "Juicy little bunch!", BerryPurple),
        WorldItem("fr_pomegranate", "fruits", "Pomegranate", "अनार", "🍒", "Ruby red seeds!", BubblegumPink),
        WorldItem("fr_watermelon", "fruits", "Watermelon", "तरबूज", "🍉", "Cool summer treat!", MeadowGreen),
        WorldItem("fr_pineapple", "fruits", "Pineapple", "अनानास", "🍍", "Spiky sweet crown!", SunshineGold)
    )

    val vegetables: List<WorldItem> = listOf(
        WorldItem("veg_potato", "vegetables", "Potato", "आलू", "🥔", "Grows underground!", TangerineOrange),
        WorldItem("veg_tomato", "vegetables", "Tomato", "टमाटर", "🍅", "Bright red and juicy!", SunnyCoral),
        WorldItem("veg_onion", "vegetables", "Onion", "प्याज़", "🧅", "Has yummy layers!", BerryPurple),
        WorldItem("veg_carrot", "vegetables", "Carrot", "गाजर", "🥕", "Great for our eyes!", TangerineOrange),
        WorldItem("veg_cabbage", "vegetables", "Cabbage", "पत्तागोभी", "🥬", "Crunchy green leaves!", MeadowGreen),
        WorldItem("veg_brinjal", "vegetables", "Brinjal", "बैंगन", "🍆", "Shiny purple veggie!", BerryPurple)
    )

    val animals: List<WorldItem> = listOf(
        WorldItem("ani_lion", "animals", "Lion", "शेर", "🦁", "Roars loudly!", TangerineOrange),
        WorldItem("ani_tiger", "animals", "Tiger", "बाघ", "🐯", "Fast striped cat!", SunnyCoral),
        WorldItem("ani_elephant", "animals", "Elephant", "हाथी", "🐘", "Loves splashing water!", SkyBlue),
        WorldItem("ani_monkey", "animals", "Monkey", "बंदर", "🐒", "Loves climbing trees!", LimePop),
        WorldItem("ani_cow", "animals", "Cow", "गाय", "🐄", "Gives us fresh milk!", AquaTeal),
        WorldItem("ani_dog", "animals", "Dog", "कुत्ता", "🐶", "Wags its happy tail!", IndigoPlay),
        WorldItem("ani_cat", "animals", "Cat", "बिल्ली", "🐱", "Purrs softly!", BubblegumPink)
    )

    val birds: List<WorldItem> = listOf(
        WorldItem("brd_parrot", "birds", "Parrot", "तोता", "🦜", "Loves to mimic words!", MeadowGreen),
        WorldItem("brd_peacock", "birds", "Peacock", "मोर", "🦚", "Dances in the rain!", AquaTeal),
        WorldItem("brd_sparrow", "birds", "Sparrow", "गौरैया", "🐦", "Tiny chirping friend!", SkyBlue),
        WorldItem("brd_crow", "birds", "Crow", "कौआ", "🐦‍⬛", "Very clever bird!", IndigoPlay),
        WorldItem("brd_pigeon", "birds", "Pigeon", "कबूतर", "🕊️", "Gentle cooing bird!", BerryPurple)
    )

    val colors: List<WorldItem> = listOf(
        WorldItem("col_red", "colors", "Red", "लाल", "🔴", "Like a juicy apple!", Color(0xFFE53935), swatchColor = Color(0xFFE53935)),
        WorldItem("col_blue", "colors", "Blue", "नीला", "🔵", "Like the daytime sky!", Color(0xFF1E88E5), swatchColor = Color(0xFF1E88E5)),
        WorldItem("col_green", "colors", "Green", "हरा", "🟢", "Like fresh tree leaves!", Color(0xFF2E9E4F), swatchColor = Color(0xFF2E9E4F)),
        WorldItem("col_yellow", "colors", "Yellow", "पीला", "🟡", "Like the bright sun!", Color(0xFFFBC02D), swatchColor = Color(0xFFFBC02D)),
        WorldItem("col_orange", "colors", "Orange", "नारंगी", "🟠", "Like a sweet orange!", Color(0xFFFB8C00), swatchColor = Color(0xFFFB8C00)),
        WorldItem("col_pink", "colors", "Pink", "गुलाबी", "🩷", "Like a pretty lotus!", Color(0xFFEC407A), swatchColor = Color(0xFFEC407A)),
        WorldItem("col_purple", "colors", "Purple", "बैंगनी", "🟣", "Like sweet grapes!", Color(0xFF8E24AA), swatchColor = Color(0xFF8E24AA)),
        WorldItem("col_black", "colors", "Black", "काला", "⚫", "Like the starry night!", Color(0xFF2C2C34), swatchColor = Color(0xFF2C2C34)),
        WorldItem("col_white", "colors", "White", "सफ़ेद", "⚪", "Like fluffy clouds!", Color(0xFF78909C), swatchColor = Color(0xFFFFFFFF))
    )

    val shapes: List<WorldItem> = listOf(
        WorldItem("shp_circle", "shapes", "Circle", "गोला", "⭕", "Round like a wheel!", SunnyCoral, shapeVisual = ShapeVisual.CIRCLE),
        WorldItem("shp_square", "shapes", "Square", "वर्ग", "🟦", "4 equal sides!", SkyBlue, shapeVisual = ShapeVisual.SQUARE),
        WorldItem("shp_triangle", "shapes", "Triangle", "त्रिभुज", "🔺", "3 pointy corners!", MeadowGreen, shapeVisual = ShapeVisual.TRIANGLE),
        WorldItem("shp_rectangle", "shapes", "Rectangle", "आयत", "▬", "Like a storybook!", BerryPurple, shapeVisual = ShapeVisual.RECTANGLE),
        WorldItem("shp_star", "shapes", "Star", "तारा", "⭐", "Twinkles at night!", SunshineGold, shapeVisual = ShapeVisual.STAR),
        WorldItem("shp_oval", "shapes", "Oval", "अंडाकार", "🥚", "Shaped like an egg!", BubblegumPink, shapeVisual = ShapeVisual.OVAL)
    )

    val bodyParts: List<WorldItem> = listOf(
        WorldItem("bp_eyes", "body_parts", "Eyes", "आँखें", "👀", "Help us see the world!", SkyBlue),
        WorldItem("bp_ears", "body_parts", "Ears", "कान", "👂", "Help us hear music!", TangerineOrange),
        WorldItem("bp_nose", "body_parts", "Nose", "नाक", "👃", "Smells yummy food!", BubblegumPink),
        WorldItem("bp_mouth", "body_parts", "Mouth", "मुँह", "👄", "Helps us speak & smile!", SunnyCoral),
        WorldItem("bp_hands", "body_parts", "Hands", "हाथ", "🙌", "Clap, draw, and wave!", MeadowGreen),
        WorldItem("bp_legs", "body_parts", "Legs", "पैर", "🦵", "Help us run and jump!", BerryPurple),
        WorldItem("bp_head", "body_parts", "Head", "सिर", "🧒", "Holds our clever brain!", AquaTeal)
    )

    val daysOfWeek: List<WorldItem> = listOf(
        WorldItem("day_1", "days", "Monday", "सोमवार", "🌅", "Day 1 — Fresh start!", SunnyCoral),
        WorldItem("day_2", "days", "Tuesday", "मंगलवार", "🌤️", "Day 2 — Time to learn!", TangerineOrange),
        WorldItem("day_3", "days", "Wednesday", "बुधवार", "🌈", "Day 3 — Middle of the week!", MeadowGreen),
        WorldItem("day_4", "days", "Thursday", "गुरुवार", "🌻", "Day 4 — Almost Friday!", SunshineGold),
        WorldItem("day_5", "days", "Friday", "शुक्रवार", "🎨", "Day 5 — Fun day!", SkyBlue),
        WorldItem("day_6", "days", "Saturday", "शनिवार", "🎈", "Day 6 — Weekend play!", BerryPurple),
        WorldItem("day_7", "days", "Sunday", "रविवार", "☀️", "Day 7 — Happy family day!", BubblegumPink)
    )

    val monthsOfYear: List<WorldItem> = listOf(
        WorldItem("mon_01", "months", "January", "जनवरी", "❄️", "Month 1 — New Year!", SkyBlue),
        WorldItem("mon_02", "months", "February", "फ़रवरी", "💐", "Month 2 — Spring begins!", BubblegumPink),
        WorldItem("mon_03", "months", "March", "मार्च", "🎨", "Month 3 — Colorful blooms!", SunnyCoral),
        WorldItem("mon_04", "months", "April", "अप्रैल", "🌷", "Month 4 — Sunny flowers!", MeadowGreen),
        WorldItem("mon_05", "months", "May", "मई", "🥭", "Month 5 — Sweet mangoes!", SunshineGold),
        WorldItem("mon_06", "months", "June", "जून", "☀️", "Month 6 — Bright summer!", TangerineOrange),
        WorldItem("mon_07", "months", "July", "जुलाई", "🌧️", "Month 7 — Rainy puddles!", AquaTeal),
        WorldItem("mon_08", "months", "August", "अगस्त", "🪁", "Month 8 — Flying kites!", IndigoPlay),
        WorldItem("mon_09", "months", "September", "सितंबर", "🍂", "Month 9 — Gentle breeze!", LimePop),
        WorldItem("mon_10", "months", "October", "अक्टूबर", "🪔", "Month 10 — Festive lights!", TangerineOrange),
        WorldItem("mon_11", "months", "November", "नवंबर", "🧣", "Month 11 — Cozy days!", BerryPurple),
        WorldItem("mon_12", "months", "December", "दिसंबर", "⛄", "Month 12 — Winter fun!", SkyBlue)
    )

    val englishEncouragements = listOf(
        "Excellent!",
        "Very Good!",
        "Wow! You did it!",
        "Super Star!",
        "Awesome job, Little Genius!"
    )

    val hindiEncouragements = listOf(
        "शाबाश!",
        "बहुत बढ़िया!",
        "वाह! तुमने कमाल कर दिया!"
    )

    val gentleTryAgainEnglish = listOf(
        "Almost! Let's try another one!",
        "Good try! You can do it!",
        "Let's look closely and try again!"
    )
}

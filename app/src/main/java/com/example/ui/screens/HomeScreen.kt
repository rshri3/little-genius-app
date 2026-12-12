package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.repository.ChildProgressSummary
import com.example.ui.components.BouncyKidCard
import com.example.ui.theme.AquaTeal
import com.example.ui.theme.AquaTealContainer
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BerryPurpleContainer
import com.example.ui.theme.BubblegumPink
import com.example.ui.theme.BubblegumPinkContainer
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.IndigoPlay
import com.example.ui.theme.IndigoPlayContainer
import com.example.ui.theme.LimePop
import com.example.ui.theme.LimePopContainer
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowGreenContainer
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SoftPaper
import com.example.ui.theme.SunnyCoral
import com.example.ui.theme.SunnyCoralContainer
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.SunshineGoldContainer
import com.example.ui.theme.TangerineOrange
import com.example.ui.theme.TangerineOrangeContainer
import com.example.ui.theme.WarmCream

data class HomeModuleItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val badgeText: String,
    val emoji: String,
    val containerColor: Color,
    val accentColor: Color,
    val route: String
)

object AppRoutes {
    const val HOME = "home"
    const val ENGLISH_ALPHABET = "english_alphabet"
    const val HINDI_VARNAMALA = "hindi_varnamala"
    const val NUMBERS_ENGLISH = "numbers_english"
    const val NUMBERS_HINDI = "numbers_hindi"
    const val MULTIPLICATION_TABLES = "multiplication_tables"
    const val FRUITS_VEGETABLES = "world_fruits_vegetables"
    const val ANIMALS_BIRDS = "world_animals_birds"
    const val COLORS_SHAPES = "world_colors_shapes"
    const val BODY_PARTS = "world_body_parts"
    const val DAYS_MONTHS = "world_days_months"
    const val LEARNING_GAMES = "learning_games"
    const val DRAWING_TRACING = "drawing_tracing"
    const val PARENT_SETTINGS = "parent_settings"
}

@Composable
fun HomeScreen(
    progress: ChildProgressSummary,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onMascotTap: () -> Unit,
    onOpenModule: (String) -> Unit,
    onOpenParentSettings: () -> Unit
) {
    val modules = listOf(
        HomeModuleItem(
            id = "english_alphabet",
            title = "English Alphabet",
            subtitle = "${progress.englishAlphabetsCount}/26 A–Z",
            badgeText = "ABC",
            emoji = "🍎",
            containerColor = SunnyCoralContainer,
            accentColor = SunnyCoral,
            route = AppRoutes.ENGLISH_ALPHABET
        ),
        HomeModuleItem(
            id = "hindi_varnamala",
            title = "Hindi Varnamala",
            subtitle = "${progress.hindiTotalCount}/49 अ–ज्ञ",
            badgeText = "अ आ",
            emoji = "🪷",
            containerColor = TangerineOrangeContainer,
            accentColor = TangerineOrange,
            route = AppRoutes.HINDI_VARNAMALA
        ),
        HomeModuleItem(
            id = "numbers_counting",
            title = "Numbers & Counting",
            subtitle = "${progress.numbersCount}/100",
            badgeText = "123",
            emoji = "🔢",
            containerColor = SkyBlueContainer,
            accentColor = SkyBlue,
            route = AppRoutes.NUMBERS_ENGLISH
        ),
        HomeModuleItem(
            id = "hindi_counting",
            title = "Hindi Counting",
            subtitle = "१ से १०० गिनती",
            badgeText = "१२३",
            emoji = "⭐",
            containerColor = SunshineGoldContainer,
            accentColor = SunshineGold,
            route = AppRoutes.NUMBERS_HINDI
        ),
        HomeModuleItem(
            id = "multiplication_tables",
            title = "Multiplication Tables",
            subtitle = "${progress.tablesCount}/10 Tables",
            badgeText = "2×2",
            emoji = "🧮",
            containerColor = BerryPurpleContainer,
            accentColor = BerryPurple,
            route = AppRoutes.MULTIPLICATION_TABLES
        ),
        HomeModuleItem(
            id = "fruits_vegetables",
            title = "Fruits & Vegetables",
            subtitle = "14 Yummy Items",
            badgeText = "Eat",
            emoji = "🥭",
            containerColor = MeadowGreenContainer,
            accentColor = MeadowGreen,
            route = AppRoutes.FRUITS_VEGETABLES
        ),
        HomeModuleItem(
            id = "animals_birds",
            title = "Animals & Birds",
            subtitle = "12 Wild Friends",
            badgeText = "Zoo",
            emoji = "🦁",
            containerColor = LimePopContainer,
            accentColor = LimePop,
            route = AppRoutes.ANIMALS_BIRDS
        ),
        HomeModuleItem(
            id = "colors_shapes",
            title = "Colors & Shapes",
            subtitle = "15 Bright Wonders",
            badgeText = "Art",
            emoji = "🎨",
            containerColor = BubblegumPinkContainer,
            accentColor = BubblegumPink,
            route = AppRoutes.COLORS_SHAPES
        ),
        HomeModuleItem(
            id = "body_parts",
            title = "Body Parts",
            subtitle = "7 Parts of Me",
            badgeText = "Me",
            emoji = "👀",
            containerColor = AquaTealContainer,
            accentColor = AquaTeal,
            route = AppRoutes.BODY_PARTS
        ),
        HomeModuleItem(
            id = "days_months",
            title = "Days & Months",
            subtitle = "Calendar Fun",
            badgeText = "Day",
            emoji = "📅",
            containerColor = IndigoPlayContainer,
            accentColor = IndigoPlay,
            route = AppRoutes.DAYS_MONTHS
        ),
        HomeModuleItem(
            id = "learning_games",
            title = "Learning Games",
            subtitle = "8 Exciting Games",
            badgeText = "Play",
            emoji = "🎮",
            containerColor = SunshineGoldContainer,
            accentColor = SunnyCoral,
            route = AppRoutes.LEARNING_GAMES
        ),
        HomeModuleItem(
            id = "drawing_tracing",
            title = "Drawing & Tracing",
            subtitle = "Finger Practice",
            badgeText = "Draw",
            emoji = "✏️",
            containerColor = BerryPurpleContainer,
            accentColor = AquaTeal,
            route = AppRoutes.DRAWING_TRACING
        )
    )

    val bobbing = rememberInfiniteTransition(label = "mascot_bob")
    val mascotOffsetY by bobbing.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascot_y"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 158.dp),
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Storybook Hero Header with Animated Mascot
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Top Action Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Little Genius",
                                style = MaterialTheme.typography.headlineLarge,
                                color = SunnyCoral
                            )
                            Text(
                                text = stringResource(R.string.home_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = CocoaMuted
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Stars pill
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = SunshineGoldContainer,
                                border = BorderStroke(2.dp, SunshineGold)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = SunshineGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = progress.totalStars.toString(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CocoaInk
                                    )
                                }
                            }

                            // Mute / Unmute Button
                            Surface(
                                onClick = onToggleMute,
                                shape = CircleShape,
                                color = if (isMuted) BubblegumPinkContainer else SoftPaper,
                                shadowElevation = 3.dp,
                                border = BorderStroke(2.dp, if (isMuted) BubblegumPink else SkyBlue.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("home_mute_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = stringResource(if (isMuted) R.string.unmute_button_desc else R.string.mute_button_desc),
                                        tint = if (isMuted) BubblegumPink else SkyBlue
                                    )
                                }
                            }

                            // Parent Settings (Parental Gate)
                            Surface(
                                onClick = onOpenParentSettings,
                                shape = CircleShape,
                                color = SoftPaper,
                                shadowElevation = 3.dp,
                                border = BorderStroke(2.dp, BerryPurple.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("home_parent_settings_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = stringResource(R.string.parent_zone_title),
                                        tint = BerryPurple
                                    )
                                }
                            }
                        }
                    }

                    // Playroom Hero Banner + Interactive Mascot Owl
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(162.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .border(3.dp, SunshineGold.copy(alpha = 0.7f), RoundedCornerShape(28.dp))
                            .clickable(onClick = onMascotTap)
                            .testTag("home_mascot_banner")
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_playroom_1797071202265),
                            contentDescription = stringResource(R.string.hero_banner_desc),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            WarmCream.copy(alpha = 0.92f),
                                            WarmCream.copy(alpha = 0.55f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = SoftPaper.copy(alpha = 0.95f),
                                    border = BorderStroke(1.5.dp, SunnyCoral.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = "Hi! I'm Geno Owl 👋",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SunnyCoral,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Tap any card to hear, see & learn!",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CocoaInk
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = null,
                                        tint = MeadowGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Tap Geno to say hello!",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MeadowGreen
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Box(
                                modifier = Modifier
                                    .size(118.dp)
                                    .offset(y = mascotOffsetY.dp)
                                    .clip(CircleShape)
                                    .background(WarmCream)
                                    .border(3.dp, SoftPaper, CircleShape)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_mascot_owl_1797071202053),
                                    contentDescription = stringResource(R.string.mascot_desc),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            // 12 Colorful Learning Module Cards
            items(modules, key = { it.id }) { module ->
                BouncyKidCard(
                    onClick = { onOpenModule(module.route) },
                    containerColor = module.containerColor,
                    borderColor = module.accentColor,
                    testTag = "home_card_${module.id}"
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = module.accentColor
                            ) {
                                Text(
                                    text = module.badgeText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SoftPaper,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "🔊",
                                fontSize = 15.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(SoftPaper.copy(alpha = 0.92f))
                                .border(2.5.dp, module.accentColor.copy(alpha = 0.45f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = module.emoji,
                                fontSize = 38.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = module.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = CocoaInk,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            minLines = 2
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SoftPaper.copy(alpha = 0.8f)
                        ) {
                            Text(
                                text = module.subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = module.accentColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

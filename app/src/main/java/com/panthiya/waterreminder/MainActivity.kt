package com.panthiya.waterreminder

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.panthiya.waterreminder.ui.BubbleBackground
import com.panthiya.waterreminder.ui.WaterRing
import com.panthiya.waterreminder.ui.theme.Aqua
import com.panthiya.waterreminder.ui.theme.DeepBlue
import com.panthiya.waterreminder.ui.theme.Ice
import com.panthiya.waterreminder.ui.theme.Mint
import com.panthiya.waterreminder.ui.theme.Ocean
import com.panthiya.waterreminder.ui.theme.WaterTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private const val GOAL = 8

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WaterTheme {
                WaterScreen()
            }
        }
    }
}

@Composable
fun WaterScreen() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("water_prefs", Context.MODE_PRIVATE)
    }
    val today = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
    var glasses by rememberSaveable {
        mutableIntStateOf(prefs.getInt("count_$today", 0).coerceIn(0, GOAL))
    }

    fun updateCount(newValue: Int) {
        val clamped = newValue.coerceIn(0, GOAL)
        glasses = clamped
        prefs.edit().putInt("count_$today", clamped).apply()
    }

    val progress by animateFloatAsState(
        targetValue = glasses / GOAL.toFloat(),
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 80f),
        label = "progress"
    )

    val bob = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            bob.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 200f))
            bob.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 200f))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DeepBlue, Ocean, Color(0xFF0B2A4A))))
    ) {
        BubbleBackground(Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = "අද වතුර බොමු 💧",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "දවසකට කෝප්ප 8ක් = ලීටර් 2ක්",
                color = Ice.copy(alpha = 0.7f),
                fontSize = 14.sp
            )

            Spacer(Modifier.height(20.dp))

            Box(
                modifier = Modifier.fillMaxWidth(0.80f),
                contentAlignment = Alignment.Center
            ) {
                WaterRing(progress = progress, modifier = Modifier.fillMaxWidth())
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        painter = painterResource(R.drawable.ic_drop),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier
                            .size(34.dp)
                            .scale(1f + bob.value * 0.15f)
                    )
                    Text(
                        text = "${(progress * 100).roundToInt()}%",
                        color = Color.White,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "$glasses / $GOAL කෝප්ප",
                        color = Ice.copy(alpha = 0.85f),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            GlassRow(count = glasses, goal = GOAL)

            Spacer(Modifier.weight(1f))

            if (glasses >= GOAL) {
                GoalBanner()
                Spacer(Modifier.height(12.dp))
            }

            Button(
                onClick = { updateCount(glasses + 1) },
                enabled = glasses < GOAL,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Aqua,
                    contentColor = DeepBlue,
                    disabledContainerColor = Color.White.copy(alpha = 0.12f),
                    disabledContentColor = Color.White.copy(alpha = 0.4f)
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_drop),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (glasses >= GOAL) "අද ඉලක්කය සම්පූර්ණයි!" else "+ කෝප්පයක් බිව්වා",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { updateCount(glasses - 1) },
                    enabled = glasses > 0,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("අඩු කරන්න", color = Ice)
                }
                TextButton(
                    onClick = { updateCount(0) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("නැවත අරඹන්න", color = Mint)
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun GlassRow(count: Int, goal: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (i in 0 until goal) {
            val filled = i < count
            val tint by animateColorAsState(
                targetValue = if (filled) Aqua else Color.White.copy(alpha = 0.18f),
                label = "glassTint"
            )
            val scale by animateFloatAsState(
                targetValue = if (filled) 1.2f else 0.85f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 300f),
                label = "glassScale"
            )
            Icon(
                painter = painterResource(R.drawable.ic_drop),
                contentDescription = if (filled) "බිව්වා" else "ඉතිරි",
                tint = tint,
                modifier = Modifier
                    .size(22.dp)
                    .scale(scale)
            )
        }
    }
}

@Composable
private fun GoalBanner() {
    val scale = remember { Animatable(0.6f) }
    LaunchedEffect(Unit) {
        scale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 220f))
    }
    Surface(
        color = Mint.copy(alpha = 0.15f),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.scale(scale.value)
    ) {
        Text(
            text = "සුපිරි! අද ඉලක්කය සම්පූර්ණයි 🎉",
            color = Mint,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
        )
    }
}

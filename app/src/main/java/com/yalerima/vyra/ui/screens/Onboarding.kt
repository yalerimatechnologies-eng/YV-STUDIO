package com.yalerima.vyra.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yalerima.vyra.R
import com.yalerima.vyra.ui.components.EmptyState
import com.yalerima.vyra.ui.components.GradientButton
import com.yalerima.vyra.ui.theme.ElectricBlue
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pages = listOf(
        Triple(Icons.Rounded.Movie, "Create Beyond Limits", "A professional video editor built for your phone. Import, trim, merge and export."),
        Triple(Icons.Rounded.CloudOff, "Works offline, as a guest", "No account needed. Your projects are saved on this device and keep working without internet."),
        Triple(Icons.Rounded.Lock, "You stay in control", "An optional account for cloud backup is planned. Nothing will ever be uploaded without your permission.")
    )
    val pager = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().systemBarsPadding().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Image(painterResource(R.drawable.yv_logo), "YV Studio logo", Modifier.height(96.dp), contentScale = ContentScale.Fit)
        HorizontalPager(pager, Modifier.weight(1f)) { i ->
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                EmptyState(pages[i].first, pages[i].second, pages[i].third)
            }
        }
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(pages.size) { i ->
                val on = i == pager.currentPage
                Box(
                    Modifier.padding(4.dp).size(if (on) 20.dp else 8.dp, 8.dp).clip(CircleShape)
                        .background(if (on) ElectricBlue else MaterialTheme.colorScheme.surfaceVariant)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        if (pager.currentPage < pages.lastIndex) {
            GradientButton("Next", Modifier.fillMaxWidth()) { scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } }
            TextButton(onClick = onFinish) { Text("Skip") }
        } else {
            GradientButton("Continue as Guest", Modifier.fillMaxWidth(), onClick = onFinish)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("Sign in with Google (not available yet)") }
            Text(
                "Account sign-in needs backend setup that is not done yet.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center
            )
        }
    }
}

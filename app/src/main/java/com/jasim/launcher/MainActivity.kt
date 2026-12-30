package com.jasim.launcher

import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import java.text.SimpleDateFormat
import java.util.*

data class AppInfo(val label: String, val pkg: String, val icon: Drawable)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LauncherScreen() }
    }
}

@Composable
fun LauncherScreen() {
    val context = LocalContext.current
    val apps = remember {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        context.packageManager.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != context.packageName }
            .map {
                AppInfo(
                    it.loadLabel(context.packageManager).toString(),
                    it.activityInfo.packageName,
                    it.loadIcon(context.packageManager)
                )
            }
            .distinctBy { it.pkg }
            .sortedBy { it.label.lowercase() }
    }
    val time = remember {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }
    val date = remember {
        SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date())
    }

    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                listOf(Color(0xFF1B2A4A), Color(0xFF3A5A8C), Color(0xFF0B1220))
            )
        )
    ) {
        Column(Modifier.fillMaxSize().padding(top = 48.dp)) {
            // ColorOS 17 glass clock widget
            Box(
                Modifier.padding(horizontal = 20.dp).fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White.copy(alpha = 0.18f))
                    .padding(20.dp)
            ) {
                Column {
                    Text(time, color = Color.White, fontSize = 52.sp, fontWeight = FontWeight.Light)
                    Text(date, color = Color.White.copy(alpha = 0.85f), fontSize = 16.sp)
                }
            }

            Spacer(Modifier.height(20.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(apps) { app -> AppIcon(app) }
            }

            // ColorOS 17 frosted glass dock
            Box(
                Modifier.padding(start = 16.dp, end = 16.dp, bottom = 22.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color.White.copy(alpha = 0.22f))
                    .padding(vertical = 12.dp, horizontal = 16.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    apps.take(4).forEach { app -> AppIcon(app, showLabel = false) }
                }
            }
        }
    }
}

@Composable
fun AppIcon(app: AppInfo, showLabel: Boolean = true) {
    val context = LocalContext.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable {
            context.packageManager.getLaunchIntentForPackage(app.pkg)?.let {
                context.startActivity(it)
            }
        }
    ) {
        Image(
            bitmap = app.icon.toBitmap(144, 144).asImageBitmap(),
            contentDescription = app.label,
            modifier = Modifier.size(58.dp).clip(RoundedCornerShape(16.dp))
        )
        if (showLabel) {
            Spacer(Modifier.height(4.dp))
            Text(
                app.label, color = Color.White, fontSize = 11.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
    }
}

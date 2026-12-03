package com.yalerima.vyra.ui.screens

import android.text.format.DateUtils
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yalerima.vyra.R
import com.yalerima.vyra.YVApp
import com.yalerima.vyra.data.ClipCodec
import com.yalerima.vyra.data.ProjectEntity
import com.yalerima.vyra.ui.components.EmptyState
import com.yalerima.vyra.ui.components.GlassCard
import com.yalerima.vyra.ui.components.GradientButton
import com.yalerima.vyra.ui.components.Skeleton
import com.yalerima.vyra.ui.theme.Gold
import com.yalerima.vyra.ui.theme.ThemeMode
import kotlinx.coroutines.launch

@Composable
fun HomeShell(app: YVApp, mode: ThemeMode, onMode: (ThemeMode) -> Unit, onOpen: (Long) -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val projects by app.repo.projects.collectAsState<List<ProjectEntity>?>(initial = null)
    val newProject: () -> Unit = { scope.launch { onOpen(app.repo.create()) } }
    val tabs = listOf(
        "Home" to Icons.Rounded.Home, "Library" to Icons.Rounded.VideoLibrary,
        "AI Studio" to Icons.Rounded.AutoAwesome, "Settings" to Icons.Rounded.Settings
    )
    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            NavigationBar(containerColor = Color.Transparent) {
                tabs.forEachIndexed { i, (label, icon) ->
                    NavigationBarItem(selected = tab == i, onClick = { tab = i }, icon = { Icon(icon, label) }, label = { Text(label) })
                }
            }
        }
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            when (tab) {
                0 -> Dashboard(projects, newProject, onOpen) { tab = 1 }
                1 -> Library(app, projects, onOpen, newProject)
                2 -> EmptyState(
                    Icons.Rounded.AutoAwesome, "AI Studio",
                    "AI tools such as captions, scene detection and scripts need a model or service that is not connected yet. They will appear here once real integrations exist.",
                    Modifier.align(Alignment.Center)
                )
                else -> SettingsTab(mode, onMode)
            }
        }
    }
}

@Composable
fun ProjectRow(p: ProjectEntity, onOpen: (Long) -> Unit, trailing: (@Composable RowScope.() -> Unit)? = null) {
    GlassCard(Modifier.fillMaxWidth(), onClick = { onOpen(p.id) }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(p.name, maxLines = 1, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${ClipCodec.decode(p.clipsJson).size} clips · ${DateUtils.getRelativeTimeSpanString(p.updatedAt)}",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            trailing?.invoke(this)
        }
    }
}

@Composable
private fun SoonTile(title: String, modifier: Modifier) {
    GlassCard(modifier) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text("Coming soon", style = MaterialTheme.typography.labelMedium, color = Gold)
    }
}

@Composable
private fun Dashboard(projects: List<ProjectEntity>?, onNew: () -> Unit, onOpen: (Long) -> Unit, onSeeAll: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.yv_logo), "YV Studio logo", Modifier.height(48.dp), contentScale = ContentScale.Fit)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("YV Studio", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Create Beyond Limits", style = MaterialTheme.typography.labelLarge, color = Gold)
                }
            }
        }
        item { GradientButton("New project", Modifier.fillMaxWidth(), Icons.Rounded.Add, onClick = onNew) }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Recent projects", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onSeeAll) { Text("See all") }
            }
        }
        when {
            projects == null -> items(3) { Skeleton(Modifier.fillMaxWidth().height(72.dp)) }
            projects.isEmpty() -> item {
                EmptyState(Icons.Rounded.Movie, "No projects yet", "Tap New project to import your first video. Everything stays on this device.")
            }
            else -> items(projects.take(5), key = { it.id }) { ProjectRow(it, onOpen) }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SoonTile("AI Studio", Modifier.weight(1f))
                SoonTile("Templates", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun Library(app: YVApp, projects: List<ProjectEntity>?, onOpen: (Long) -> Unit, onNew: () -> Unit) {
    val scope = rememberCoroutineScope()
    var toDelete by remember { mutableStateOf<ProjectEntity?>(null) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Project library", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
        when {
            projects == null -> items(4) { Skeleton(Modifier.fillMaxWidth().height(72.dp)) }
            projects.isEmpty() -> item {
                EmptyState(Icons.Rounded.VideoLibrary, "Your library is empty", "Projects you create are saved here.") {
                    GradientButton("New project", icon = Icons.Rounded.Add, onClick = onNew)
                }
            }
            else -> items(projects, key = { it.id }) { p ->
                ProjectRow(p, onOpen) {
                    IconButton(onClick = { scope.launch { app.repo.duplicate(p) } }) { Icon(Icons.Rounded.ContentCopy, "Duplicate") }
                    IconButton(onClick = { toDelete = p }) { Icon(Icons.Rounded.Delete, "Delete") }
                }
            }
        }
    }
    toDelete?.let { p ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete project?") },
            text = { Text("\"${p.name}\" will be removed from this device. Your original videos are not deleted.") },
            confirmButton = { TextButton(onClick = { scope.launch { app.repo.delete(p) }; toDelete = null }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SettingsTab(mode: ThemeMode, onMode: (ThemeMode) -> Unit) {
    val ctx = LocalContext.current
    val version = remember { runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: "?" }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Appearance", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { m -> FilterChip(selected = mode == m, onClick = { onMode(m) }, label = { Text(m.name) }) }
                }
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Account", style = MaterialTheme.typography.titleMedium)
                Text("You are using YV Studio as a guest. Projects are saved on this device only and nothing is uploaded.", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(6.dp))
                Text("Google sign-in and cloud backup need a Supabase project and Google OAuth setup, which are not configured yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Subscription", style = MaterialTheme.typography.titleMedium)
                Text("Free plan. Paid plans are not available yet.", style = MaterialTheme.typography.bodyMedium)
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.yv_logo), "YV Studio logo", Modifier.height(56.dp), contentScale = ContentScale.Fit)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Yalerima VYRA (YV Studio)", style = MaterialTheme.typography.titleMedium)
                        Text("Version $version", style = MaterialTheme.typography.bodySmall)
                        Text("Yalerima Technologies Limited", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

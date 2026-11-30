package com.nubix.app.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nubix.app.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onDone: () -> Unit) {
    val s = remember { Animatable(0f) }
    LaunchedEffect(Unit) { s.animateTo(1f, tween(1200, easing = FastOutSlowInEasing)); delay(700); onDone() }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF090B12), Color(0xFF14123A), Color(0xFF090B12)))), Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.alpha(s.value)) {
            Box(Modifier.scale(0.6f + 0.4f * s.value)) { NubixLogo(96.dp, s.value) }
            Spacer(Modifier.height(24.dp))
            Text("NUBIX", color = Color.White, style = MaterialTheme.typography.headlineMedium, letterSpacing = (8 * s.value).sp)
            Spacer(Modifier.height(8.dp))
            Text("Your Files. Your Cloud. Your Control.", color = Color(0xFF9BA3B7), style = MaterialTheme.typography.bodySmall)
        }
    }
}
private val Int.sp get() = androidx.compose.ui.unit.TextUnit(this.toFloat(), androidx.compose.ui.unit.TextUnitType.Sp)

@Composable
fun ScreenTitle(title: String, trailing: @Composable RowScope.() -> Unit = {}) =
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f)); trailing() }

@Composable
fun HomeScreen(vm: NubixViewModel, onFile: (FileItem) -> Unit, onSearch: () -> Unit, onMore: (FileItem) -> Unit, onTool: (String) -> Unit, onCategory: (String) -> Unit) {
    val cats = listOf(Triple("Images", Icons.Outlined.Image, FType.IMAGE.tint()), Triple("Videos", Icons.Outlined.Videocam, FType.VIDEO.tint()),
        Triple("Audio", Icons.Outlined.MusicNote, FType.AUDIO.tint()), Triple("Documents", Icons.Outlined.Description, FType.DOC.tint()),
        Triple("Downloads", Icons.Outlined.Download, Color(0xFFF5B754)), Triple("APKs", Icons.Outlined.Android, FType.APK.tint()))
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(22.dp)) {
        item { Row(verticalAlignment = Alignment.CenterVertically) {
            NubixLogo(36.dp); Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) { Text("NUBIX", fontWeight = FontWeight.Bold); Text("Welcome back", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            IconButton(onSearch) { Icon(Icons.Outlined.Search, "Search") }
            Box(Modifier.size(38.dp).clip(CircleShape).background(Brush.linearGradient(Gradient)), Alignment.Center) { Text("A", color = Color.White, fontWeight = FontWeight.Bold) } } }
        item { StorageCard(76, 128, listOf("Images" to .32f, "Videos" to .38f, "Documents" to .18f, "Other" to .12f)) }
        item { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { SectionHeader("Quick Access")
            cats.chunked(3).forEach { row -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { item -> CategoryCard(item.first, item.second, item.third, Modifier.weight(1f)) { onCategory(item.first) } } } } } }
        item { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { SectionHeader("Recent Files", "See all", onSearch)
            vm.recent.forEach { f -> FileCard(f, false, false, { onFile(f) }, {}, { onMore(f) }) } } }
        item { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { SectionHeader("Quick Actions")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NubixButton("Upload", { onTool("Upload to Cloud") }, Modifier.weight(1f), Icons.Outlined.CloudUpload)
                NubixButton("Analyze", { onTool("Storage Analyzer") }, Modifier.weight(1f), Icons.Outlined.Analytics, filled = false)
                NubixButton("Duplicates", { onTool("Duplicate Finder") }, Modifier.weight(1.2f), Icons.Outlined.FileCopy, filled = false) } } }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FilesScreen(vm: NubixViewModel, onMore: (FileItem) -> Unit, onOpen: (FileItem) -> Unit) {
    val grid by vm.grid.collectAsState(); val q by vm.query.collectAsState(); val files by vm.visibleFiles.collectAsState()
    val sel by vm.selected.collectAsState(); val folder by vm.folder.collectAsState(); val sort by vm.sort.collectAsState()
    val typeFilter by vm.typeFilter.collectAsState()
    var menu by remember { mutableStateOf(false) }
    BackHandlerCompat(sel.isNotEmpty() || folder != null || typeFilter != null) { if (sel.isNotEmpty()) vm.clearSelection() else if (folder != null) vm.clearFolder() else vm.typeFilter.value = null }
    val span = { GridItemSpan(if (grid) 2 else 1) }
    val full: LazyGridItemSpanScope.() -> GridItemSpan = { GridItemSpan(maxLineSpan) }
    LazyVerticalGrid(GridCells.Fixed(if (grid) 2 else 1), Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        item(span = full) {
            if (sel.isNotEmpty()) Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton({ vm.clearSelection() }) { Icon(Icons.Outlined.Close, "Cancel") }
                Text("${sel.size} selected", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                IconButton({ vm.selectAll() }) { Icon(Icons.Outlined.SelectAll, "Select all") }
                IconButton({}, enabled = false) { Icon(Icons.Outlined.Share, "Share") }
                IconButton({}, enabled = false) { Icon(Icons.Outlined.Delete, "Delete") }
            } else ScreenTitle(folder ?: "Files") {
                Box { IconButton({ menu = true }) { Icon(Icons.Outlined.Sort, "Sort") }
                    DropdownMenu(menu, { menu = false }) { SortBy.values().forEach { s ->
                        DropdownMenuItem({ Text(s.name.lowercase().replaceFirstChar { it.uppercase() }, color = if (s == sort) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface) },
                            { vm.sort.value = s; menu = false }) } } }
                IconButton({ vm.grid.value = !grid }) { Icon(if (grid) Icons.Outlined.ViewAgenda else Icons.Outlined.GridView, "Toggle view") } } }
        item(span = full) { SearchBar(q, { vm.query.value = it }) }
        item(span = full) {
            val filters = listOf(null to "All", FType.IMAGE to "Images", FType.VIDEO to "Videos", FType.AUDIO to "Audio", FType.DOC to "Documents", FType.APK to "APKs", FType.ARCHIVE to "Archives")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { (type, label) ->
                    FilterChip(selected = typeFilter == type, onClick = { vm.typeFilter.value = type; vm.folder.value = null; vm.clearSelection() }, label = { Text(label) })
                }
            }
        }
        if (folder == null && typeFilter == null) item(span = full) { LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(vm.folders) { FolderCard(it.name, it.items, folder == it.name) { vm.openFolder(it.name) } } } }
        if (files.isEmpty()) item(span = full) { EmptyState(Icons.Outlined.FolderOpen, "Nothing here", "No files match your search or this folder is empty.", Modifier.padding(top = 32.dp)) }
        items(files, key = { it.name }) { f ->
            val on = f.name in sel
            FileCard(f, grid, on, { if (sel.isNotEmpty()) vm.toggle(f.name) else onOpen(f) }, { vm.toggle(f.name) }, { onMore(f) }, Modifier.animateItem()) }
    }
}
@Composable private fun BackHandlerCompat(enabled: Boolean, onBack: () -> Unit) = androidx.activity.compose.BackHandler(enabled, onBack)

@Composable
fun CloudScreen(vm: NubixViewModel, onInfo: (String, String) -> Unit) {
    val icons = listOf(Icons.Outlined.Person, Icons.Outlined.PhotoLibrary, Icons.Outlined.Description, Icons.Outlined.Videocam, Icons.Outlined.Inventory2)
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        item { ScreenTitle("Cloud Storage") }
        item { NCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFF5B754))); Spacer(Modifier.width(8.dp))
                Text("Telegram not connected", fontWeight = FontWeight.SemiBold) }
            Spacer(Modifier.height(6.dp))
            Text("Connect your Telegram account to use it as private cloud storage.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(14.dp))
            NubixButton("Connect Telegram", { onInfo("Connect Telegram", "Telegram sign-in is planned for a later phase. This UI foundation has no real authentication.") }, Modifier.fillMaxWidth(), Icons.Outlined.Send) } }
        item { Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Uploaded Files" to "0", "Cloud Folders" to "5", "Recent Uploads" to "0").forEach { (l, v) ->
                NCard(Modifier.weight(1f)) { Text(v, style = MaterialTheme.typography.headlineMedium); Text(l, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) } } } }
        item { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { SectionHeader("Cloud Folders")
            vm.cloudFolders.chunked(2).forEachIndexed { r, row -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEachIndexed { i, n -> CloudFolderCard(n, icons[r * 2 + i], false, Modifier.weight(1f)) { onInfo(n, "Connect Telegram before using cloud folders. No cloud data has been created.") } }
                if (row.size == 1) Spacer(Modifier.weight(1f)) } } } }
        item { Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NubixButton("Upload Files", {}, Modifier.weight(1f), Icons.Outlined.CloudUpload, enabled = false)
            NubixButton("Create Folder", {}, Modifier.weight(1f), Icons.Outlined.CreateNewFolder, enabled = false, filled = false) } }
        item { Column { SectionHeader("Recent Activity")
            EmptyState(Icons.Outlined.CloudOff, "No activity yet", "Connect Telegram to start uploading. Nothing has been uploaded.") } }
    }
}

private data class Tool(val name: String, val desc: String, val icon: ImageVector, val tint: Color)
@Composable
fun ToolsScreen(onTool: (String, String) -> Unit) {
    val tools = listOf(
        Tool("Storage Analyzer", "See what fills your device", Icons.Outlined.Analytics, Color(0xFF7967FF)),
        Tool("Large Files", "Find the biggest files", Icons.Outlined.Storage, Color(0xFF42C8D9)),
        Tool("Duplicate Finder", "Spot identical files", Icons.Outlined.FileCopy, Color(0xFF5B9CFF)),
        Tool("Recycle Bin", "Restore removed files", Icons.Outlined.Delete, Color(0xFFE879B9)),
        Tool("Hidden Files", "Browse hidden items", Icons.Outlined.VisibilityOff, Color(0xFFF5B754)),
        Tool("Downloads Manager", "Tidy your downloads", Icons.Outlined.Download, Color(0xFF4ADE9A)),
        Tool("Archive Manager", "Open ZIP and RAR", Icons.Outlined.FolderZip, Color(0xFF7967FF)),
        Tool("File Information", "Inspect file metadata", Icons.Outlined.Info, Color(0xFF42C8D9)))
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { ScreenTitle("Tools"); Spacer(Modifier.height(4.dp)) }
        items(tools.chunked(2)) { row -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            row.forEach { t -> NCard(Modifier.weight(1f).heightIn(min = 150.dp), { onTool(t.name, t.desc + ". This tool arrives in a future phase.") }) {
                IconBadge(t.icon, t.tint, 48.dp); Spacer(Modifier.height(14.dp)); Text(t.name, fontWeight = FontWeight.SemiBold)
                Text(t.desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) } } } }
    }
}

@Composable
fun SettingsScreen(vm: NubixViewModel, onInfo: (String, String) -> Unit) {
    val mode by vm.theme.collectAsState(); val hidden by vm.showHidden.collectAsState(); val grid by vm.grid.collectAsState()
    @Composable fun Row3(icon: ImageVector, t: String, sub: String? = null, end: @Composable () -> Unit = { Icon(Icons.Outlined.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }, click: () -> Unit = { onInfo(t, "Available in a later phase.") }) =
        Row(Modifier.fillMaxWidth().clickable(onClick = click).padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon, MaterialTheme.colorScheme.primary, 38.dp); Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) { Text(t); if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }; end() }
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item { ScreenTitle("Settings") }
        item { NCard(Modifier.fillMaxWidth()) { Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(52.dp).clip(CircleShape).background(Brush.linearGradient(Gradient)), Alignment.Center) { Text("A", color = Color.White, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.width(14.dp)); Column { Text("Nubix account", fontWeight = FontWeight.SemiBold); Text("Local profile · not signed in", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) } } } }
        item { NCard(Modifier.fillMaxWidth()) { Text("Appearance", style = MaterialTheme.typography.titleMedium); Spacer(Modifier.height(12.dp))
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) { listOf(ThemeMode.DARK to "Dark", ThemeMode.LIGHT to "Light", ThemeMode.SYSTEM to "System").forEachIndexed { i, (m, l) ->
                SegmentedButton(mode == m, { vm.theme.value = m }, SegmentedButtonDefaults.itemShape(i, 3)) { Text(l) } } } } }
        item { NCard(Modifier.fillMaxWidth()) { Text("File Management", style = MaterialTheme.typography.titleMedium)
            Row3(Icons.Outlined.VisibilityOff, "Show Hidden Files", end = { Switch(hidden, { vm.showHidden.value = it }) }) { vm.showHidden.value = !hidden }
            Row3(Icons.Outlined.GridView, "Default View", if (grid) "Grid" else "List", end = { Switch(grid, { vm.grid.value = it }) }) { vm.grid.value = !grid }
            Row3(Icons.Outlined.Sort, "Sorting Preferences", "Change from the Files screen") } }
        item { NCard(Modifier.fillMaxWidth()) { Text("Cloud", style = MaterialTheme.typography.titleMedium)
            Row3(Icons.Outlined.Send, "Telegram Account", "Not connected"); Row3(Icons.Outlined.Inventory2, "Backup Preferences"); Row3(Icons.Outlined.CloudUpload, "Upload Settings") } }
        item { NCard(Modifier.fillMaxWidth()) { Text("Other", style = MaterialTheme.typography.titleMedium)
            Row3(Icons.Outlined.Notifications, "Notifications"); Row3(Icons.Outlined.Shield, "Privacy Policy"); Row3(Icons.Outlined.Help, "Help & Support")
            Row3(Icons.Outlined.Info, "About Nubix"); Row3(Icons.Outlined.Build, "App Version", "1.0.0 (UI foundation)", end = {}) } }
    }
}

@Composable
fun PreviewScreen(f: FileItem, onBack: () -> Unit) =
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onBack) { Icon(Icons.Outlined.ArrowBack, "Back") }; Text(f.name, style = MaterialTheme.typography.titleMedium, maxLines = 1) }
        Box(Modifier.weight(1f).fillMaxWidth().padding(vertical = 16.dp).clip(MaterialTheme.shapes.large).background(f.type.tint().copy(alpha = .10f)), Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) { Icon(f.type.icon(), null, tint = f.type.tint(), modifier = Modifier.size(88.dp)); Spacer(Modifier.height(12.dp))
                Text("Preview placeholder", color = MaterialTheme.colorScheme.onSurfaceVariant) } }
        Text("${f.size} · ${f.date}", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }

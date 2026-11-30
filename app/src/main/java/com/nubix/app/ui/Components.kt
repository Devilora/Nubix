package com.nubix.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nubix.app.FType
import com.nubix.app.FileItem
import kotlin.math.cos
import kotlin.math.sin

val Gradient get() = listOf(Color(0xFF7967FF), Color(0xFF42C8D9))
fun FType.icon(): ImageVector = when (this) {
    FType.IMAGE -> Icons.Outlined.Image; FType.VIDEO -> Icons.Outlined.Videocam; FType.AUDIO -> Icons.Outlined.MusicNote
    FType.DOC -> Icons.Outlined.Description; FType.APK -> Icons.Outlined.Android; FType.ARCHIVE -> Icons.Outlined.FolderZip }
fun FType.tint(): Color = when (this) {
    FType.IMAGE -> Color(0xFF42C8D9); FType.VIDEO -> Color(0xFF7967FF); FType.AUDIO -> Color(0xFFE879B9)
    FType.DOC -> Color(0xFF5B9CFF); FType.APK -> Color(0xFF4ADE9A); FType.ARCHIVE -> Color(0xFFF5B754) }

@Composable
fun NubixLogo(dp: Dp = 40.dp, reveal: Float = 1f) {
    val brush = Brush.linearGradient(Gradient)
    Canvas(Modifier.size(dp)) {
        val w = size.width; val r = w / 2 * 0.9f
        val hex = Path().apply {
            for (i in 0..5) {
                val a = Math.toRadians(60.0 * i - 90)
                val x = (w / 2 + r * cos(a)).toFloat(); val y = (w / 2 + r * sin(a)).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }; close() }
        val n = Path().apply { moveTo(w * .35f, w * .68f); lineTo(w * .35f, w * .32f); lineTo(w * .65f, w * .68f); lineTo(w * .65f, w * .32f) }
        val st = Stroke(w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawPath(hex, brush, alpha = reveal, style = st)
        drawPath(n, brush, alpha = reveal, style = st)
    }
}

@Composable
fun NubixButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null, enabled: Boolean = true, filled: Boolean = true) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by animateFloatAsState(if (pressed) 0.96f else 1f, label = "btn")
    val shape = RoundedCornerShape(18.dp)
    Row(modifier.scale(sc).clip(shape)
        .then(if (filled && enabled) Modifier.background(Brush.linearGradient(Gradient)) else Modifier.background(MaterialTheme.colorScheme.surfaceVariant))
        .clickable(src, null, enabled = enabled, onClick = onClick).padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        val c = if (filled && enabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        if (icon != null) { Icon(icon, null, tint = c, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
        Text(text, color = c, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun NCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val m = modifier.clip(MaterialTheme.shapes.large).background(MaterialTheme.colorScheme.surface)
        .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
    Column(if (onClick != null) m.clickable(onClick = onClick).padding(16.dp) else m.padding(16.dp), content = content)
}

@Composable
fun IconBadge(icon: ImageVector, tint: Color, size: Dp = 44.dp) =
    Box(Modifier.size(size).clip(RoundedCornerShape(14.dp)).background(tint.copy(alpha = .14f)), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(size / 2)) }

@Composable
fun SectionHeader(title: String, action: String? = null, onAction: () -> Unit = {}) =
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        if (action != null) Text(action, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.clickable(onClick = onAction)) }

@Composable
fun StorageCard(used: Int, total: Int, breakdown: List<Pair<String, Float>>) {
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) { a.animateTo(used / total.toFloat(), tween(1400, easing = FastOutSlowInEasing)) }
    val track = MaterialTheme.colorScheme.surfaceVariant
    NCard(Modifier.fillMaxWidth()) {
        Text("Device Storage", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(124.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val sw = 12.dp.toPx(); val tl = Offset(sw / 2, sw / 2); val sz = Size(size.width - sw, size.height - sw)
                    drawArc(track, 0f, 360f, false, tl, sz, style = Stroke(sw))
                    drawArc(Brush.sweepGradient(Gradient + Gradient.first()), -90f, 360f * a.value, false, tl, sz, style = Stroke(sw, cap = StrokeCap.Round))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${(a.value * 100).toInt()}%", style = MaterialTheme.typography.headlineMedium)
                    Text("used", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            Spacer(Modifier.width(20.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Stat("$used GB", "Used"); Stat("$total GB", "Total"); Stat("${total - used} GB", "Available")
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            val cols = listOf(Color(0xFF42C8D9), Color(0xFF7967FF), Color(0xFF5B9CFF), Color(0xFF9BA3B7))
            breakdown.forEachIndexed { i, b -> Box(Modifier.weight(b.second).fillMaxHeight().background(cols[i])) }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            val cols = listOf(Color(0xFF42C8D9), Color(0xFF7967FF), Color(0xFF5B9CFF), Color(0xFF9BA3B7))
            breakdown.forEachIndexed { i, b -> Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(cols[i])); Spacer(Modifier.width(5.dp))
                Text(b.first, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) } }
        }
    }
}
@Composable private fun Stat(v: String, l: String) = Column {
    Text(v, fontWeight = FontWeight.SemiBold); Text(l, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }

@Composable
fun FileCard(f: FileItem, grid: Boolean, selected: Boolean, onClick: () -> Unit, onLong: () -> Unit, onMore: () -> Unit, modifier: Modifier = Modifier) {
    val bg by animateColorAsState(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = .16f) else MaterialTheme.colorScheme.surface, label = "sel")
    val shape = MaterialTheme.shapes.medium
    val base = modifier.clip(shape).background(bg).border(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, shape)
        .combinedClickable(onClick = onClick, onLongClick = onLong)
    if (grid) Column(base.padding(14.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { IconBadge(f.type.icon(), f.type.tint(), 48.dp)
            if (selected) Icon(Icons.Outlined.Check, null, tint = MaterialTheme.colorScheme.primary) else MoreBtn(onMore) }
        Spacer(Modifier.height(12.dp))
        Text(f.name, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
        Text("${f.size} · ${f.date}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    } else Row(base.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        IconBadge(f.type.icon(), f.type.tint()); Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(f.name, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
            Text("${f.size} · ${f.date}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        if (selected) Icon(Icons.Outlined.Check, null, tint = MaterialTheme.colorScheme.primary) else MoreBtn(onMore)
    }
}
@Composable private fun MoreBtn(onClick: () -> Unit) =
    Icon(Icons.Outlined.MoreVert, "More", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp).clip(CircleShape).clickable(onClick = onClick))

@Composable
fun FolderCard(name: String, count: Int, active: Boolean, onClick: () -> Unit) {
    val c = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    NCard(Modifier.width(128.dp), onClick) {
        Icon(if (active) Icons.Outlined.FolderOpen else Icons.Outlined.Folder, null, tint = c, modifier = Modifier.size(28.dp))
        Spacer(Modifier.height(10.dp)); Text(name, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
        Text("$count items", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
}

@Composable
fun CategoryCard(label: String, icon: ImageVector, tint: Color, modifier: Modifier = Modifier, onClick: () -> Unit = {}) =
    NCard(modifier, onClick) { IconBadge(icon, tint); Spacer(Modifier.height(10.dp)); Text(label, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium) }

@Composable
fun CloudFolderCard(name: String, icon: ImageVector, connected: Boolean, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) =
    NCard(modifier, onClick) {
        IconBadge(icon, MaterialTheme.colorScheme.secondary); Spacer(Modifier.height(10.dp))
        Text(name, fontWeight = FontWeight.SemiBold)
        Text(if (connected) "Empty" else "Locked until connected", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }

@Composable
fun EmptyState(icon: ImageVector, title: String, body: String, modifier: Modifier = Modifier) =
    Column(modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(72.dp).clip(CircleShape).background(Brush.linearGradient(Gradient.map { it.copy(alpha = .16f) })), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp)) }
        Spacer(Modifier.height(14.dp)); Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp)); Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center) }

@Composable
fun SearchBar(value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) =
    Row(modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.surface)
        .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant); Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) Text("Search files", color = MaterialTheme.colorScheme.onSurfaceVariant)
            BasicTextField(value, onChange, singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary), modifier = Modifier.fillMaxWidth()) }
        if (value.isNotEmpty()) Icon(Icons.Outlined.Close, "Clear", modifier = Modifier.size(20.dp).clickable { onChange("") }) }

data class NavTab(val route: String, val label: String, val icon: ImageVector)

@Composable
fun CustomBottomNavigation(tabs: List<NavTab>, current: String?, onSelect: (String) -> Unit) =
    Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).navigationBarsPadding().padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween) {
        tabs.forEach { t ->
            val sel = current == t.route
            val bg by animateColorAsState(if (sel) MaterialTheme.colorScheme.primary.copy(alpha = .16f) else Color.Transparent, label = "nb")
            val fg by animateColorAsState(if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, label = "nf")
            Row(Modifier.clip(RoundedCornerShape(16.dp)).background(bg).clickable { onSelect(t.route) }.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(t.icon, t.label, tint = fg)
                androidx.compose.animation.AnimatedVisibility(sel) { Text(t.label, color = fg, fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 6.dp)) }
            }
        }
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileDetailsSheet(f: FileItem, onDismiss: () -> Unit, onPreview: () -> Unit) =
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.padding(horizontal = 24.dp).padding(bottom = 32.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) { IconBadge(f.type.icon(), f.type.tint(), 56.dp); Spacer(Modifier.width(14.dp))
                Text(f.name, style = MaterialTheme.typography.titleMedium) }
            Spacer(Modifier.height(20.dp))
            listOf("Size" to f.size, "Modified" to f.date, "Location" to "Internal storage/${f.path}", "Type" to f.type.name.lowercase().replaceFirstChar { it.uppercase() }).forEach {
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) { Text(it.first, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant); Text(it.second) } }
            Spacer(Modifier.height(16.dp))
            NubixButton("Open preview", onPreview, Modifier.fillMaxWidth(), Icons.Outlined.Visibility)
        }
    }

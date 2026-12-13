package com.tivi.app.ui.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tivi.app.data.model.AppTab
import com.tivi.app.data.model.Channel
import com.tivi.app.data.model.VodItem
import com.tivi.app.ui.components.GlassPanel
import com.tivi.app.ui.theme.TiViColors

@Composable
fun DashboardScreen(
    channels: List<Channel>,
    vodItems: List<VodItem>,
    favorites: List<Channel>,
    watchlist: List<VodItem>,
    onOpenVod: (VodItem) -> Unit,
    onPlayChannel: (Channel) -> Unit,
    onSelectTab: (AppTab) -> Unit,
    savedOnly: Boolean = false
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            GlassPanel(cornerRadius = 28.dp, backgroundColor = TiViColors.GlassSurfaceSubtle) {
                Column(Modifier.fillMaxWidth().padding(24.dp)) {
                    Text(if (savedOnly) "Deine Merkliste" else "Dein TiVi", color = TiViColors.TextSecondary, fontSize = 14.sp)
                    Text(if (savedOnly) "Favoriten & Vorgemerkt" else "Alles, was du sehen willst.", color = TiViColors.TextPrimary, fontSize = 28.sp)
                    if (!savedOnly) Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 16.dp)) {
                        Text("Live-TV", color = TiViColors.TextPrimary, modifier = Modifier.clickable { onSelectTab(AppTab.LIVE_TV) })
                        Text("Filme", color = TiViColors.TextPrimary, modifier = Modifier.clickable { onSelectTab(AppTab.MOVIES) })
                        Text("Serien", color = TiViColors.TextPrimary, modifier = Modifier.clickable { onSelectTab(AppTab.SERIES) })
                    }
                }
            }
        }
        if (!savedOnly) {
            item { SectionTitle("Weiterschauen") }
            items(vodItems.filter { item -> item.episodes.any { it.progress in 0.01f..0.99f } }) { item ->
                ContentRow(item.title, "${item.genre} · ${item.durationOrSeasons}") { onOpenVod(item) }
            }
            item { SectionTitle("Filme & Serien") }
            items(vodItems.take(12)) { item -> ContentRow(item.title, "${item.type} · ${item.year}") { onOpenVod(item) } }
        }
        item { SectionTitle(if (savedOnly) "Favoriten" else "Live-TV") }
        if (savedOnly) {
            items(favorites) { channel -> ContentRow(channel.name, channel.group) { onPlayChannel(channel) } }
        } else {
            items(channels.take(10)) { channel -> ContentRow(channel.name, channel.group) { onPlayChannel(channel) } }
        }
        item { SectionTitle(if (savedOnly) "Merkliste" else "Deine Favoriten") }
        if (savedOnly) {
            items(watchlist) { item -> ContentRow(item.title, "${item.genre} · ${item.year}") { onOpenVod(item) } }
        } else {
            items(favorites) { channel -> ContentRow(channel.name, channel.group) { onPlayChannel(channel) } }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, color = TiViColors.TextPrimary, fontSize = 20.sp, modifier = Modifier.padding(top = 4.dp))
}

@Composable
private fun ContentRow(title: String, subtitle: String, onClick: () -> Unit) {
    GlassPanel(cornerRadius = 18.dp, backgroundColor = TiViColors.GlassSurfaceSubtle) {
        Column(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp)) {
            Text(title, color = Color.White, fontSize = 16.sp)
            Text(subtitle, color = TiViColors.TextSecondary, fontSize = 12.sp)
        }
    }
}

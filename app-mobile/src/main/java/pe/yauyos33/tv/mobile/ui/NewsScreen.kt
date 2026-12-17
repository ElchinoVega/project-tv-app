package pe.yauyos33.tv.mobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import pe.yauyos33.tv.data.NewsItem
import pe.yauyos33.tv.designsystem.YColors
import pe.yauyos33.tv.designsystem.YRadius
import pe.yauyos33.tv.designsystem.YSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsScreen(news: List<NewsItem>, loading: Boolean, onRefresh: () -> Unit) {
    val context = LocalContext.current
    PullToRefreshBox(isRefreshing = loading, onRefresh = onRefresh, modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        when {
            loading && news.isEmpty() -> SkeletonList()
            news.isEmpty() -> EmptyState(
                Icons.Rounded.Newspaper,
                "Aún no hay noticias",
                "Pronto verás aquí lo último de Yauyos y la región. Desliza hacia abajo para actualizar.",
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(YSpacing.md),
                verticalArrangement = Arrangement.spacedBy(YSpacing.md),
            ) {
                item { Text("Noticias", style = MaterialTheme.typography.headlineLarge) }
                items(news, key = { it.link }) { item -> NewsCard(item) { context.openUrl(item.link) } }
            }
        }
    }
}

@Composable
private fun NewsCard(item: NewsItem, onClick: () -> Unit) {
    Surface(onClick = onClick, color = YColors.Surface, shape = RoundedCornerShape(YRadius.md)) {
        Column {
            item.imageUrl?.let {
                AsyncImage(
                    model = it,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(YColors.SurfaceRaised),
                )
            }
            Column(Modifier.padding(YSpacing.md), verticalArrangement = Arrangement.spacedBy(YSpacing.xs)) {
                Text(
                    listOfNotNull(item.source, item.publishedAt?.take(16)).joinToString(" · "),
                    style = MaterialTheme.typography.labelMedium,
                    color = YColors.Gold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(item.title, style = MaterialTheme.typography.titleMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
                if (item.summary.isNotBlank()) {
                    Text(item.summary, style = MaterialTheme.typography.bodyMedium, color = YColors.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun SkeletonList() {
    Column(Modifier.padding(YSpacing.md), verticalArrangement = Arrangement.spacedBy(YSpacing.md)) {
        repeat(3) {
            Box(Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(YRadius.md)).background(YColors.Surface))
        }
    }
}

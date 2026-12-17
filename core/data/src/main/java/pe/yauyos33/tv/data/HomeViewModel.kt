package pe.yauyos33.tv.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val loading: Boolean = true,
    val config: AppConfig? = null,
    val news: List<NewsItem> = emptyList(),
    val newsLoading: Boolean = false,
)

/** Estado compartido por la app de celular y la de TV. */
class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val configRepo = ConfigRepository(app)
    private val newsRepo = NewsRepository()

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            val config = configRepo.load()
            _state.update { it.copy(loading = false, config = config, newsLoading = config.newsFeeds.isNotEmpty()) }
            val news = newsRepo.load(config.newsFeeds)
            _state.update { it.copy(news = news, newsLoading = false) }
        }
    }
}

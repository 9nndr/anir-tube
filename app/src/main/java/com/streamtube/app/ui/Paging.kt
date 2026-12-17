package com.streamtube.app.ui

import androidx.compose.runtime.Immutable
import com.streamtube.app.data.model.PagedResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.schabi.newpipe.extractor.Page

@Immutable
data class ListState<T>(
    val items: List<T> = emptyList(),
    val loading: Boolean = false,
    val refreshing: Boolean = false,
    val loadingMore: Boolean = false,
    val error: String? = null,
    val moreError: String? = null,
    val endReached: Boolean = false,
    val loaded: Boolean = false,
)

/** First page, more pages and pull-to-refresh for one list from NewPipe. */
class Pager<T>(
    private val scope: CoroutineScope,
    private val first: suspend () -> PagedResult<T>,
    private val more: suspend (Page) -> PagedResult<T>,
    private val dedupeKey: (T) -> Any = { it as Any },
) {
    private val _state = MutableStateFlow(ListState<T>())
    val state: StateFlow<ListState<T>> = _state.asStateFlow()
    private var next: Page? = null
    private var job: Job? = null

    fun load(refresh: Boolean = false) {
        if (!refresh && (_state.value.loaded || _state.value.loading)) return
        job?.cancel()
        _state.update { it.copy(loading = !refresh || it.items.isEmpty(), refreshing = refresh && it.items.isNotEmpty(), error = null, moreError = null) }
        job = scope.launch {
            try {
                val r = first()
                next = r.nextPage
                _state.value = ListState(
                    items = r.items.distinctBy(dedupeKey), loaded = true,
                    endReached = r.nextPage == null || !Page.isValid(r.nextPage),
                )
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, refreshing = false, error = describe(e)) }
            }
        }
    }

    fun loadMore() {
        val s = _state.value
        val page = next
        if (s.loading || s.loadingMore || s.endReached || page == null || s.moreError != null) return
        _state.update { it.copy(loadingMore = true) }
        job = scope.launch {
            try {
                val r = more(page)
                next = r.nextPage
                _state.update {
                    val keys = it.items.map(dedupeKey).toHashSet()
                    it.copy(
                        items = it.items + r.items.filter { x -> keys.add(dedupeKey(x)) },
                        loadingMore = false,
                        endReached = r.nextPage == null || !Page.isValid(r.nextPage),
                    )
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(loadingMore = false, moreError = describe(e)) }
            }
        }
    }

    fun retryMore() {
        _state.update { it.copy(moreError = null) }
        loadMore()
    }
}

fun describe(e: Throwable): String {
    val name = e::class.java.simpleName
    return when {
        e is java.net.UnknownHostException || e is java.net.ConnectException -> "أنت غير متصل. تحقق من اتصالك وحاول مجدداً."
        e is java.net.SocketTimeoutException -> "استغرق يوتيوب وقتاً طويلاً للرد. حاول مجدداً."
        name.contains("ReCaptcha") -> "يطلب يوتيوب التأكد من أنك لست روبوتاً. حاول لاحقاً أو على شبكة أخرى."
        name.contains("ContentNotAvailable") || name.contains("NotAvailable") -> e.message ?: "هذا المحتوى غير متاح."
        e is java.io.IOException -> "تعذّر الوصول إلى يوتيوب. تحقق من اتصالك."
        else -> e.message?.takeIf { it.length < 160 } ?: "حدث خطأ ما."
    }
}

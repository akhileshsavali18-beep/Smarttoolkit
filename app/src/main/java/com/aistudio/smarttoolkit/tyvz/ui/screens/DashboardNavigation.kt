package com.aistudio.smarttoolkit.tyvz.ui.screens

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import com.aistudio.smarttoolkit.tyvz.model.ToolCategory

internal enum class HomePage { MAIN, SEARCH, RECENT }

internal data class DashboardNavigation(
    val tabs: List<NavTab> = listOf(NavTab.HOME),
    val category: ToolCategory = ToolCategory.ALL,
    val homePage: HomePage = HomePage.MAIN
) {
    val activeTab: NavTab get() = tabs.last()
    val canGoBack: Boolean get() = tabs.size > 1 || homePage != HomePage.MAIN
    val stateKey: String get() = if (activeTab == NavTab.CATEGORIES) "categories/${category.name}" else activeTab.name

    // Keep Home at the root and at most one entry per tab, even after repeated taps.
    fun select(tab: NavTab): DashboardNavigation = when (tab) {
        activeTab -> this
        NavTab.HOME -> copy(tabs = listOf(NavTab.HOME), homePage = HomePage.MAIN)
        else -> copy(tabs = (tabs - tab) + tab)
    }

    fun openCategory(filter: ToolCategory) = select(NavTab.CATEGORIES).copy(category = filter)

    fun back(): DashboardNavigation = when {
        tabs.size > 1 -> copy(tabs = tabs.dropLast(1))
        homePage != HomePage.MAIN -> copy(homePage = HomePage.MAIN)
        else -> this
    }

    companion object {
        val Saver = listSaver<DashboardNavigation, String>(
            save = { listOf(it.category.name, it.homePage.name) + it.tabs.map { tab -> tab.name } },
            restore = { values ->
                DashboardNavigation(
                    tabs = values.drop(2).map { NavTab.valueOf(it) },
                    category = ToolCategory.valueOf(values[0]),
                    homePage = HomePage.valueOf(values[1])
                )
            }
        )
    }
}

// History can gain an entry while a tool is open. A favourite or a Home section
// can also disappear. Restore by the first visible row's ID before using its index.
@Composable
internal fun rememberAnchoredListState(keys: List<String>, query: String = ""): LazyListState {
    val saver = listSaver<LazyListState, Any>(
        save = { state ->
            val index = state.firstVisibleItemIndex
            val key = state.layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }?.key as? String
            listOf(key ?: keys.getOrNull(index).orEmpty(), index, state.firstVisibleItemScrollOffset)
        },
        restore = { saved ->
            val index = keys.indexOf(saved[0] as String)
            val fallback = (saved[1] as Int).coerceIn(0, keys.lastIndex.coerceAtLeast(0))
            if (index >= 0) LazyListState(index, saved[2] as Int) else LazyListState(fallback)
        }
    )
    return rememberSaveable(query, saver = saver) { LazyListState() }
}

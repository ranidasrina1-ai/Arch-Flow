package io.github.ranidasrina1.archflow.ui.components.layout.navigation

/**
 * What the navigation bar's long-press menu can do to a tab. The bar itself only knows how to
 * select a tab, so the app supplies the rest; the defaults leave the menu read-only.
 */
data class FlowNavActions(
    val onOpenSettings: () -> Unit = {},
    val onSetDefaultTab: (FlowTab) -> Unit = {},
    val onHideTab: (FlowTab) -> Unit = {},
)

/** Subscriptions and Library cannot be hidden, matching [visibleFlowTabs]. */
val FlowTab.canBeHidden: Boolean
    get() = this != FlowTab.Subscriptions && this != FlowTab.Library

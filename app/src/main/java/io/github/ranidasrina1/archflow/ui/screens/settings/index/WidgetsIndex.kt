package io.github.ranidasrina1.archflow.ui.screens.settings.index

import io.github.ranidasrina1.archflow.R
import io.github.ranidasrina1.archflow.ui.components.settings.SettingEntry
import io.github.ranidasrina1.archflow.ui.components.settings.SettingsDestination
import io.github.ranidasrina1.archflow.widget.core.FlowWidgetEntry
import io.github.ranidasrina1.archflow.widget.core.FlowWidgets

internal object WidgetsIndex {
    fun entryFor(widget: FlowWidgetEntry) =
        SettingEntry(
            key = "widgets.${widget.id}",
            title = widget.label,
            summary = widget.description,
            section = R.string.settings_widgets_add_header,
            keywords = R.string.settings_keywords_widgets,
            destination = SettingsDestination.WIDGETS,
        )

    val all = FlowWidgets.catalog.map(::entryFor)
}

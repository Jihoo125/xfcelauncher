package com.jihoo125.xfcelauncher

import com.jihoo125.xfcelauncher.data.model.AppCategory
import com.jihoo125.xfcelauncher.data.model.PanelConfig
import com.jihoo125.xfcelauncher.data.model.PanelPosition
import com.jihoo125.xfcelauncher.data.model.PanelWidgetType
import com.jihoo125.xfcelauncher.data.model.WhiskerSection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class XfceModelsTest {

    @Test
    fun whiskerSectionsCoverAllTenCategories() {
        val mapped = WhiskerSection.entries.mapNotNull { it.toAppCategoryOrNull() }.toSet()
        assertEquals(AppCategory.entries.toSet(), mapped)
        assertNull(WhiskerSection.FAVORITES.toAppCategoryOrNull())
        assertNull(WhiskerSection.RECENT.toAppCategoryOrNull())
        assertNull(WhiskerSection.ALL.toAppCategoryOrNull())
    }

    @Test
    fun defaultPrimaryPanelContainsExpectedWidgets() {
        val panel = PanelConfig.defaultPrimaryPanel()
        assertEquals(PanelPosition.TOP, panel.position)
        assertFalse(panel.position.isVertical)
        assertTrue(PanelPosition.LEFT.isVertical)
        assertTrue(PanelPosition.RIGHT.isVertical)
        assertTrue(PanelWidgetType.APPLICATIONS_MENU in panel.widgets)
        assertTrue(PanelWidgetType.WINDOW_BUTTONS in panel.widgets)
        assertTrue(PanelWidgetType.CLOCK in panel.widgets)
        assertTrue(PanelWidgetType.WIFI in panel.widgets)
        assertTrue(PanelWidgetType.BATTERY in panel.widgets)
        assertTrue(PanelWidgetType.VOLUME in panel.widgets)
    }
}

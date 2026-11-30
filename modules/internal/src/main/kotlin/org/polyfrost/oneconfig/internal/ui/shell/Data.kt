package org.polyfrost.oneconfig.internal.ui.shell

import org.polyfrost.oneconfig.api.hud.v1.HudManager
import org.polyfrost.oneconfig.api.ui.v1.InternalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.components.SearchShortcut
import org.polyfrost.oneconfig.internal.ui.hud.screens.HudDesignSession
import org.polyfrost.oneconfig.internal.ui.keybind.KeybindRecordingBus

object HudEditorRoute

enum class SearchFocus {
    SelectAll,

    /** Focuses the search field and leaves its text and cursor alone */
    Focus,
    Unfocus,
}

object ShellState {
    var searchQuery: String
        get() = ShellController.shared.search.query
        set(value) {
            ShellController.shared.search.update(value)
        }

    @OptIn(InternalOneConfigUiApi::class)
    @JvmStatic
    fun handleSearchKeybind(pressed: Boolean): Boolean {
        if (KeybindRecordingBus.isRecording) return false
        if (HudDesignSession.handleSearch(pressed)) return true
        if (!pressed) return false
        if (!HudManager.isConfigUiOpen) return SearchShortcut.dispatch()
        ShellController.shared.search.requestFocus(SearchFocus.SelectAll)
        return true
    }

    @JvmStatic
    fun handlePaletteKeybind(pressed: Boolean): Boolean {
        if (KeybindRecordingBus.isRecording) return false
        if (!pressed || !HudManager.isConfigUiOpen || HudManager.isEditorOpen) return false
        val shell = ShellController.shared
        if (shell.layout.minimal) return false
        shell.palette.toggle()
        return true
    }
}

@file:OptIn(ExperimentalOneConfigUiApi::class, InternalOneConfigUiApi::class)

package org.polyfrost.oneconfig.api.ui.v1.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.focus.FocusRequester
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.InternalOneConfigUiApi
import java.util.concurrent.CopyOnWriteArrayList

@InternalOneConfigUiApi
@ExperimentalOneConfigUiApi
public object SearchShortcut {
    private class Target(val screen: Any?, val focus: () -> Unit)

    private val targets = CopyOnWriteArrayList<Target>()

    @JvmStatic
    public fun dispatch(): Boolean {
        val screen = currentScreen() ?: return false
        val target = targets.lastOrNull { it.screen === screen } ?: return false
        target.focus()
        return true
    }

    @Composable
    internal fun Register(focusRequester: FocusRequester) {
        val screen = remember { currentScreen() }
        var requests by remember { mutableIntStateOf(0) }
        LaunchedEffect(requests) {
            if (requests == 0) return@LaunchedEffect
            withFrameNanos { }
            try {
                focusRequester.requestFocus()
            } catch (_: IllegalStateException) {
            }
        }
        DisposableEffect(screen) {
            val target = Target(screen) { requests++ }
            targets += target
            onDispose { targets -= target }
        }
    }
}

@ExperimentalOneConfigUiApi
@Composable
public fun SearchShortcutFocuses(focusRequester: FocusRequester) {
    SearchShortcut.Register(focusRequester)
}

package com.projectdown.stack.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun DownAdaptiveScaffold(
    spec: AdaptiveUiSpec,
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    navigationRail: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    if (spec.screen.useNavigationRail) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = topBar,
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                navigationRail()
                Box(modifier = Modifier.weight(1f)) {
                    content(PaddingValues())
                }
            }
        }
    } else {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = topBar,
            bottomBar = bottomBar,
            contentWindowInsets = WindowInsets.safeDrawing,
            content = content
        )
    }
}

package com.mns.shelf.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.mns.designsystem.component.action.MnsButton
import com.mns.designsystem.component.action.MnsButtonSize
import com.mns.designsystem.theme.MnsTheme
import com.mns.shelf.designsystem.motion.ShelfMotion

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KeyboardStickyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
) {
    val docked = WindowInsets.isImeVisible
    val spacing = MnsTheme.spacing
    val horizontal by animateDpAsState(if (docked) 0.dp else spacing.screenHorizontal, ShelfMotion.gentle(), label = "stickyHorizontal")
    val vertical by animateDpAsState(if (docked) 0.dp else spacing.base, ShelfMotion.gentle(), label = "stickyVertical")
    val corner by animateDpAsState(if (docked) 0.dp else 28.dp, ShelfMotion.gentle(), label = "stickyCorner")
    val container by animateColorAsState(
        if (docked) Color.Transparent else MnsTheme.colors.background,
        label = "stickyContainer",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(container)
            .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
            .padding(horizontal = horizontal, vertical = vertical),
    ) {
        MnsButton(
            text = text,
            onClick = onClick,
            loading = loading,
            leadingIcon = leadingIcon,
            size = MnsButtonSize.LARGE,
            shape = RoundedCornerShape(corner),
            fillMaxWidth = true,
        )
    }
}

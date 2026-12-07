package com.mns.shelf.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mns.designsystem.component.media.MnsIcon
import com.mns.designsystem.theme.MnsTheme
import com.mns.shelf.designsystem.R
import com.mns.shelf.designsystem.effect.sparkBurst
import com.mns.shelf.designsystem.motion.bounceClick

@Composable
fun FavoriteButton(
    isFavorite: Boolean,
    onToggle: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    var burst by remember { mutableIntStateOf(0) }
    val stateOn = stringResource(R.string.shelf_state_on)
    val stateOff = stringResource(R.string.shelf_state_off)
    val scale = remember { Animatable(1f) }
    val tint by animateColorAsState(
        targetValue = if (isFavorite) MnsTheme.colors.danger else MnsTheme.colors.textSecondary,
        label = "favoriteTint",
    )
    LaunchedEffect(burst) {
        if (burst > 0) {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = keyframes {
                    durationMillis = 420
                    0.6f at 80
                    1.3f at 220
                    0.95f at 330
                },
            )
        }
    }
    Box(
        modifier = modifier
            .size(size)
            .sparkBurst(trigger = burst, color = MnsTheme.colors.danger)
            .bounceClick {
                if (!isFavorite) burst++
                onToggle()
            }
            .semantics {
                role = Role.Switch
                this.contentDescription = contentDescription
                stateDescription = if (isFavorite) stateOn else stateOff
            },
        contentAlignment = Alignment.Center,
    ) {
        MnsIcon(
            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            },
        )
    }
}

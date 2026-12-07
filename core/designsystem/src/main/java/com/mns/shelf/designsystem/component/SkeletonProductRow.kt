package com.mns.shelf.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mns.designsystem.component.loading.MnsShimmerBox
import com.mns.designsystem.theme.MnsTheme

@Composable
fun SkeletonProductRow(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = MnsTheme.spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(MnsTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MnsShimmerBox(width = 76.dp, height = 76.dp, shape = MnsTheme.shapes.image)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(MnsTheme.spacing.sm),
        ) {
            MnsShimmerBox(height = 16.dp, modifier = Modifier.fillMaxWidth(0.7f))
            MnsShimmerBox(height = 12.dp, modifier = Modifier.fillMaxWidth(0.4f))
            MnsShimmerBox(height = 18.dp, modifier = Modifier.fillMaxWidth(0.3f))
        }
    }
}

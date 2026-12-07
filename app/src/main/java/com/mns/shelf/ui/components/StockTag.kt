package com.mns.shelf.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.mns.designsystem.component.status.MnsTag
import com.mns.designsystem.token.MnsStatus
import com.mns.shelf.R
import com.mns.shelf.domain.model.Product

@Composable
fun StockTag(product: Product, modifier: Modifier = Modifier) {
    when {
        product.isOutOfStock -> MnsTag(
            text = stringResource(R.string.product_out_of_stock),
            status = MnsStatus.DANGER,
            modifier = modifier,
        )
        product.isLowStock -> MnsTag(
            text = pluralStringResource(R.plurals.product_low_stock, product.stock, product.stock),
            status = MnsStatus.WARNING,
            modifier = modifier,
        )
        else -> MnsTag(
            text = pluralStringResource(R.plurals.product_in_stock, product.stock, product.stock),
            status = MnsStatus.SUCCESS,
            modifier = modifier,
        )
    }
}

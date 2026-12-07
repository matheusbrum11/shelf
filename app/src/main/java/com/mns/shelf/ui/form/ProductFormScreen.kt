package com.mns.shelf.ui.form

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mns.designsystem.component.action.MnsButton
import com.mns.designsystem.component.action.MnsButtonSize
import com.mns.designsystem.component.input.MnsChip
import com.mns.designsystem.component.input.MnsCurrencyField
import com.mns.designsystem.component.input.MnsStepper
import com.mns.designsystem.component.input.MnsTextField
import com.mns.designsystem.component.layout.MnsCard
import com.mns.designsystem.component.layout.MnsCardVariant
import com.mns.designsystem.component.layout.MnsScaffold
import com.mns.designsystem.component.layout.MnsTopBar
import com.mns.designsystem.component.text.MnsCurrencyText
import com.mns.designsystem.component.text.MnsText
import com.mns.designsystem.theme.MnsTheme
import com.mns.shelf.R
import com.mns.shelf.designsystem.component.EmojiTile
import com.mns.shelf.designsystem.component.toColorOr
import com.mns.shelf.designsystem.motion.bounceClick
import com.mns.shelf.designsystem.motion.rememberStaggerState
import com.mns.shelf.designsystem.motion.shake
import com.mns.shelf.designsystem.motion.staggeredEntrance
import com.mns.shelf.domain.model.FieldError
import com.mns.shelf.domain.model.ProductDraft
import com.mns.shelf.domain.usecase.ValidateProductDraftUseCase

private data class EmojiOption(val emoji: String, val tintHex: String)

private val emojiOptions = listOf(
    EmojiOption("📦", "#8C9EFF"),
    EmojiOption("🍉", "#FF8A80"),
    EmojiOption("🥕", "#FFB74D"),
    EmojiOption("🍇", "#B39DDB"),
    EmojiOption("🥖", "#D9A066"),
    EmojiOption("🍯", "#F5C451"),
    EmojiOption("🧃", "#81C784"),
    EmojiOption("🍩", "#F48FB1"),
    EmojiOption("🥫", "#E57373"),
    EmojiOption("🧂", "#B0BEC5"),
)

@Composable
fun ProductFormScreen(
    onBack: () -> Unit,
    onSaved: (String) -> Unit,
    viewModel: ProductFormViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is ProductFormEvent.Saved -> onSaved(event.productId)
            }
        }
    }

    MnsScaffold(
        topBar = {
            MnsTopBar(
                title = stringResource(R.string.form_title),
                onNavigateBack = onBack,
            )
        },
    ) { padding ->
        ProductFormContent(
            state = state,
            name = viewModel.name,
            description = viewModel.description,
            contentPadding = padding,
            onNameChange = viewModel::onNameChange,
            onDescriptionChange = viewModel::onDescriptionChange,
            onCategorySelect = viewModel::onCategorySelect,
            onPriceChange = viewModel::onPriceChange,
            onStockChange = viewModel::onStockChange,
            onEmojiSelect = viewModel::onEmojiSelect,
            onSave = viewModel::onSave,
        )
    }
}

@Composable
private fun ProductFormContent(
    state: ProductFormUiState,
    name: String,
    description: String,
    contentPadding: PaddingValues,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCategorySelect: (String) -> Unit,
    onPriceChange: (Long) -> Unit,
    onStockChange: (Int) -> Unit,
    onEmojiSelect: (String, String) -> Unit,
    onSave: () -> Unit,
) {
    val stagger = rememberStaggerState()
    val spacing = MnsTheme.spacing
    val draft = state.draft
    val errors = state.validation.takeIf { state.showErrors }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
            .padding(horizontal = spacing.screenHorizontal, vertical = spacing.base),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        ProductPreview(draft = draft, modifier = Modifier.staggeredEntrance(stagger, "preview", 0))

        FormSection(
            title = stringResource(R.string.form_icon),
            modifier = Modifier.staggeredEntrance(stagger, "icon", 1),
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                items(emojiOptions, key = { it.emoji }) { option ->
                    EmojiOptionTile(
                        option = option,
                        selected = option.emoji == draft.emoji,
                        onClick = { onEmojiSelect(option.emoji, option.tintHex) },
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .staggeredEntrance(stagger, "fields", 2)
                .shake(state.invalidSubmits),
            verticalArrangement = Arrangement.spacedBy(spacing.base),
        ) {
            MnsTextField(
                value = name,
                onValueChange = onNameChange,
                label = stringResource(R.string.form_name),
                placeholder = stringResource(R.string.form_name_placeholder),
                errorMessage = errors?.name?.message(R.string.form_name),
                maxLength = ValidateProductDraftUseCase.NAME_MAX_LENGTH,
                modifier = Modifier.fillMaxWidth(),
            )

            FormSection(title = stringResource(R.string.form_category)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    items(state.categories, key = { it }) { category ->
                        MnsChip(
                            label = category,
                            selected = category == draft.category,
                            onClick = { onCategorySelect(category) },
                        )
                    }
                }
                errors?.category?.let { ErrorText(it.message(R.string.form_category)) }
            }

            MnsCurrencyField(
                cents = draft.priceCents,
                onCentsChange = onPriceChange,
                label = stringResource(R.string.form_price),
                errorMessage = errors?.price?.message(R.string.form_price),
                modifier = Modifier.fillMaxWidth(),
            )

            MnsStepper(
                value = draft.stock,
                onValueChange = onStockChange,
                range = 0..ValidateProductDraftUseCase.MAX_STOCK,
                label = stringResource(R.string.form_initial_stock),
            )

            MnsTextField(
                value = description,
                onValueChange = onDescriptionChange,
                label = stringResource(R.string.form_description),
                placeholder = stringResource(R.string.form_description_placeholder),
                errorMessage = errors?.description?.message(R.string.form_description),
                singleLine = false,
                maxLength = ValidateProductDraftUseCase.DESCRIPTION_MAX_LENGTH,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        MnsButton(
            text = stringResource(R.string.form_save),
            onClick = onSave,
            loading = state.isSaving,
            leadingIcon = Icons.Filled.Check,
            size = MnsButtonSize.LARGE,
            fillMaxWidth = true,
            modifier = Modifier.staggeredEntrance(stagger, "save", 3),
        )
    }
}

@Composable
private fun ProductPreview(draft: ProductDraft, modifier: Modifier = Modifier) {
    val colors = MnsTheme.colors
    val tint by animateColorAsState(draft.tintHex.toColorOr(colors.primaryContainer), label = "previewTint")
    MnsCard(variant = MnsCardVariant.OUTLINED, modifier = modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(MnsTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EmojiTile(emoji = draft.emoji, tint = tint, emojiSize = 36.sp, modifier = Modifier.size(76.dp))
            Column(verticalArrangement = Arrangement.spacedBy(MnsTheme.spacing.xs)) {
                MnsText(
                    text = draft.name.ifBlank { stringResource(R.string.form_preview_name) },
                    style = MnsTheme.typography.titleMedium,
                    color = if (draft.name.isBlank()) colors.textTertiary else colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                MnsText(
                    text = draft.category ?: stringResource(R.string.form_preview_category),
                    style = MnsTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                MnsCurrencyText(
                    cents = draft.priceCents,
                    style = MnsTheme.typography.titleSmall,
                    color = colors.primary,
                )
            }
        }
    }
}

@Composable
private fun EmojiOptionTile(option: EmojiOption, selected: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(if (selected) 1.08f else 1f, label = "emojiScale")
    val borderColor by animateColorAsState(
        if (selected) MnsTheme.colors.primary else Color.Transparent,
        label = "emojiBorder",
    )
    EmojiTile(
        emoji = option.emoji,
        tint = option.tintHex.toColorOr(MnsTheme.colors.primaryContainer),
        emojiSize = 26.sp,
        modifier = Modifier
            .padding(4.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .border(2.dp, borderColor, MnsTheme.shapes.image)
            .size(56.dp)
            .bounceClick(onClick = onClick),
    )
}

@Composable
private fun FormSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MnsTheme.spacing.sm),
    ) {
        MnsText(
            text = title,
            style = MnsTheme.typography.labelLarge,
            color = MnsTheme.colors.textSecondary,
        )
        content()
    }
}

@Composable
private fun ErrorText(text: String) {
    MnsText(text = text, style = MnsTheme.typography.bodySmall, color = MnsTheme.colors.danger)
}

@Composable
private fun FieldError.message(fieldLabel: Int): String = when (this) {
    FieldError.REQUIRED -> stringResource(R.string.form_error_required, stringResource(fieldLabel))
    FieldError.TOO_SHORT -> stringResource(R.string.form_error_too_short, ValidateProductDraftUseCase.NAME_MIN_LENGTH)
    FieldError.TOO_LONG -> stringResource(R.string.form_error_too_long)
    FieldError.MUST_BE_POSITIVE -> stringResource(R.string.form_error_positive)
}

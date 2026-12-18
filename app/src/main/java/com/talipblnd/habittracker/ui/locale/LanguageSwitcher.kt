package com.talipblnd.habittracker.ui.locale

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.domain.AppLanguageMode
import java.util.Locale

internal object LanguageSwitcherLogic {
    fun isTurkishSelected(languageMode: AppLanguageMode, activeLocale: Locale): Boolean =
        AppLanguage.isTurkish(AppLanguage.resolvedLocale(languageMode, activeLocale))

    fun nextModeOnSelect(
        currentMode: AppLanguageMode,
        targetMode: AppLanguageMode
    ): AppLanguageMode? = targetMode.takeIf { currentMode != targetMode }
}

@Composable
fun LanguageSwitcher(
    languageMode: AppLanguageMode,
    onSelect: (AppLanguageMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeLocale = AppLocale.primaryLocale(LocalConfiguration.current)
    val turkishSelected = LanguageSwitcherLogic.isTurkishSelected(languageMode, activeLocale)

    Row(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(50), clip = false)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f))
            .pointerInput(Unit) { detectTapGestures {} }
            .selectableGroup()
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LanguageChip(
            label = stringResource(R.string.language_switch_tr),
            contentDescription = stringResource(R.string.language_switch_tr_cd),
            selected = turkishSelected,
            onClick = {
                LanguageSwitcherLogic.nextModeOnSelect(languageMode, AppLanguageMode.TURKISH)
                    ?.let(onSelect)
            }
        )
        LanguageChip(
            label = stringResource(R.string.language_switch_en),
            contentDescription = stringResource(R.string.language_switch_en_cd),
            selected = !turkishSelected,
            onClick = {
                LanguageSwitcherLogic.nextModeOnSelect(languageMode, AppLanguageMode.ENGLISH)
                    ?.let(onSelect)
            }
        )
    }
}

@Composable
private fun LanguageChip(
    label: String,
    contentDescription: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val background = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surface
    }
    val content = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .defaultMinSize(minWidth = 44.dp, minHeight = 36.dp)
            .clip(RoundedCornerShape(50))
            .background(background)
            .selectable(
                selected = selected,
                role = Role.Tab,
                onClick = onClick
            )
            .semantics { this.contentDescription = contentDescription }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = content,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

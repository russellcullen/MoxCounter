package dev.russellcullen.moxcounter.utils

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher

internal fun hasOnClickLabel(label: String) =
    SemanticsMatcher("matches onClickLabel") {
        it.config.getOrNull(SemanticsActions.OnClick)?.label == label
    }

internal fun hasRole(role: Role) = SemanticsMatcher.expectValue(SemanticsProperties.Role, role)

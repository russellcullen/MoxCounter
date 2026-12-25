package dev.russellcullen.moxcounter.ui.board.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.window.Dialog
import dev.russellcullen.moxcounter.shared.generated.resources.Res
import dev.russellcullen.moxcounter.shared.generated.resources.reset_subtitle
import dev.russellcullen.moxcounter.shared.generated.resources.reset_title
import dev.russellcullen.moxcounter.ui.common.Grid
import dev.russellcullen.moxcounter.ui.theme.CONTENT_PADDING
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT
import dev.russellcullen.moxcounter.ui.theme.ITEM_SPACING
import org.jetbrains.compose.resources.stringResource

private val defaultLifeOptions = listOf(20, 30, 40, 60)

@Composable
fun ResetGameDialog(
    onDismissRequest: () -> Unit,
    onGameReset: (Int) -> Unit,
    lifeOptions: List<Int> = defaultLifeOptions,
) {
    Dialog(onDismissRequest = onDismissRequest) {
        ElevatedCard {
            Column(
                modifier = Modifier.padding(CONTENT_PADDING),
                verticalArrangement = Arrangement.spacedBy(ITEM_SPACING),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(text = stringResource(Res.string.reset_title), style = MaterialTheme.typography.displaySmall)
                Text(text = stringResource(Res.string.reset_subtitle), style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(ITEM_SPACING * 2))
                Grid(
                    items = lifeOptions,
                    rowLength = 2,
                    gridSpacing = ITEM_SPACING * 2,
                ) { life ->
                    InitialLifeButton(
                        initialLife = life,
                        onClick = {
                            onGameReset(life)
                            onDismissRequest()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun InitialLifeButton(
    initialLife: Int,
    onClick: () -> Unit,
) {
    OutlinedCard(
        modifier = Modifier.size(GRID_UNIT * 12).semantics { role = Role.Button },
        onClick = onClick,
    ) {
        Box(Modifier.fillMaxSize()) {
            Text(
                modifier = Modifier.align(Alignment.Center),
                text = initialLife.toString(),
                style = MaterialTheme.typography.displayMedium,
            )
        }
    }
}

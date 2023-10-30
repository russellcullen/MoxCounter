package dev.russellcullen.moxcounter.ui.board.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import dev.russellcullen.moxcounter.R
import dev.russellcullen.moxcounter.ui.board.LayoutGrid
import dev.russellcullen.moxcounter.ui.board.PlayerLayout
import dev.russellcullen.moxcounter.ui.player.CounterButtonOverlay
import dev.russellcullen.moxcounter.ui.player.PlayerTile
import dev.russellcullen.moxcounter.ui.theme.GRID_UNIT
import dev.russellcullen.moxcounter.ui.theme.ITEM_SPACING

@Composable
fun HeroDamageDialog(
    onDismissRequest: () -> Unit,
    currentPlayer: PlayerTile,
    layout: PlayerLayout,
    players: List<PlayerTile>,
    onPlayerUpdate: (PlayerTile) -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
    ) {
        ElevatedCard(modifier = Modifier.fillMaxWidth(0.9f)) {
            Column(
                modifier = Modifier.padding(GRID_UNIT),
                verticalArrangement = Arrangement.spacedBy(ITEM_SPACING),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.commander_dmg_title),
                    style = MaterialTheme.typography.displaySmall,
                    textAlign = TextAlign.Center,
                )
                LayoutGrid(
                    modifier = Modifier.aspectRatio(0.5f),
                    layout = layout,
                    items = players,
                ) { tile, rotation ->
                    val dmg = currentPlayer.heroDamageMap[tile.id] ?: 0
                    Surface(
                        color = tile.color,
                        shape = RoundedCornerShape(GRID_UNIT * 1.5f),
                        modifier = Modifier.padding(GRID_UNIT),
                    ) {
                        CounterButtonOverlay(
                            rotation = rotation,
                            showNegative = (currentPlayer.heroDamageMap[tile.id] ?: 0) > 0,
                            onPositiveClicked = {
                                onPlayerUpdate(
                                    currentPlayer.assignDamageFrom(
                                        tile.id,
                                        dmg + 1,
                                    ),
                                )
                            },
                            onNegativeClicked = {
                                onPlayerUpdate(
                                    currentPlayer.assignDamageFrom(
                                        tile.id,
                                        dmg - 1,
                                    ),
                                )
                            },
                        )
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = dmg.toString(),
                                style = MaterialTheme.typography.displayMedium.copy(
                                    shadow = Shadow(offset = Offset(1f, 2f), blurRadius = 4f),
                                ),
                                modifier = Modifier.rotate(rotation.rotation),
                            )
                        }
                    }
                }
            }
        }
    }
}

fun PlayerTile.assignDamageFrom(otherId: Int, damage: Int): PlayerTile =
    copy(
        heroDamageMap = heroDamageMap.toMutableMap().apply { put(otherId, damage) },
    )

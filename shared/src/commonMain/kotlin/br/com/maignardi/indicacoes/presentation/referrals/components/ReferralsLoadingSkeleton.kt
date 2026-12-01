package br.com.maignardi.indicacoes.presentation.referrals.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import br.com.maignardi.indicacoes.presentation.preview.ComponentPreviews
import br.com.maignardi.indicacoes.presentation.theme.TonColors
import br.com.maignardi.indicacoes.presentation.theme.TonTheme

@Composable
fun ReferralsLoadingSkeleton(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition()
    val alpha by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800),
            repeatMode = RepeatMode.Reverse,
        ),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("loading_state")
            .graphicsLayer { this.alpha = alpha },
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        repeat(5) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = TonColors.Surface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(TonColors.SurfaceSubtle),
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(110.dp)
                                .height(14.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(TonColors.SurfaceSubtle),
                        )
                        Box(
                            modifier = Modifier
                                .width(85.dp)
                                .height(11.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(TonColors.SurfaceSubtle),
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(64.dp)
                                .height(14.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(TonColors.SurfaceSubtle),
                        )
                        Box(
                            modifier = Modifier
                                .width(52.dp)
                                .height(18.dp)
                                .clip(RoundedCornerShape(50))
                                .background(TonColors.SurfaceSubtle),
                        )
                    }
                }
            }
        }
    }
}

@ComponentPreviews
@Composable
private fun ReferralsLoadingSkeletonPreview() {
    TonTheme {
        Box(
            modifier = Modifier
                .background(TonColors.Background)
                .padding(16.dp),
        ) {
            ReferralsLoadingSkeleton()
        }
    }
}

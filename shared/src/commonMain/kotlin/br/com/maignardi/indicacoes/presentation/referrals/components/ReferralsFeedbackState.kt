package br.com.maignardi.indicacoes.presentation.referrals.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.maignardi.indicacoes.presentation.components.TonIcons
import br.com.maignardi.indicacoes.presentation.preview.ComponentPreviews
import br.com.maignardi.indicacoes.presentation.theme.TonColors
import br.com.maignardi.indicacoes.presentation.theme.TonTheme

@Composable
fun ReferralsFeedbackState(
    title: String,
    description: String,
    actionLabel: String?,
    onActionClick: (() -> Unit)?,
    testTag: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = TonColors.Surface,
        border = BorderStroke(1.dp, TonColors.Border),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isError) TonColors.BadgeErrorBg else TonColors.SurfaceSubtle),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isError) TonIcons.AlertCircle else TonIcons.Filter,
                    contentDescription = null,
                    tint = if (isError) TonColors.BadgeErrorText else TonColors.TextSecondary,
                    modifier = Modifier.size(24.dp),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TonColors.TextPrimary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = TonColors.TextSecondary,
                textAlign = TextAlign.Center,
            )

            if (actionLabel != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onActionClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TonColors.GreenBrand),
                    modifier = Modifier.testTag("${testTag}_action"),
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@ComponentPreviews
@Composable
private fun ReferralsFeedbackStatesPreview() {
    TonTheme {
        Column(
            modifier = Modifier
                .background(TonColors.Background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ReferralsFeedbackState(
                title = "Nenhuma indicação encontrada",
                description = "Não encontramos registros para os filtros selecionados.",
                actionLabel = "Limpar filtros",
                onActionClick = {},
                testTag = "preview_empty",
            )
            ReferralsFeedbackState(
                title = "Erro ao carregar indicações",
                description = "Verifique os dados e tente novamente.",
                actionLabel = "Tentar novamente",
                onActionClick = {},
                testTag = "preview_error",
                isError = true,
            )
        }
    }
}

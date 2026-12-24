package com.contadorsushis.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.contadorsushis.R

/** Píldora con el saldo. Sin [onClick] es solo informativa. [iconModifier] se aplica a la moneda. */
@Composable
fun CoinPill(
    coins: Int,
    modifier: Modifier = Modifier,
    iconModifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val content = @Composable {
        CoinAmount(
            amount = coins,
            iconSize = 28.dp,
            gap = 8.dp,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 10.dp, end = 18.dp),
            iconModifier = iconModifier,
        )
    }
    if (onClick != null) {
        AppButton(onClick = onClick, modifier = modifier.height(48.dp), content = content)
    } else {
        Surface(modifier = modifier.height(48.dp), shape = CircleShape, content = content)
    }
}

/** Moneda y cantidad, sin fondo. */
@Composable
fun CoinAmount(
    amount: Int,
    iconSize: Dp,
    gap: Dp,
    style: TextStyle,
    modifier: Modifier = Modifier,
    iconModifier: Modifier = Modifier,
) {
    val description = pluralStringResource(R.plurals.coins_description, amount, amount)
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_coin),
            contentDescription = null,
            modifier = iconModifier.size(iconSize),
        )
        Text(text = amount.toString(), style = style)
    }
}

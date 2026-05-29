package com.mifos.feature.individualCollectionSheet.paymentDetails

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.mifos.core.designsystem.icon.MifosIcons

enum class PaymentMethod { UPI, CREDIT_CARD, NET_BANKING }

private val SelectedBlue   = Color(0xFF4A90D9)
private val SelectedBlueBg = Color(0xFFEEF5FF)
private val UnselectedBg   = Color(0xFFF5F5F5)
private val UnselectedBorder = Color(0xFFE0E0E0)

@Composable
fun PaymentSelectionDialog(
    onDismiss: () -> Unit,
    onConfirm: (PaymentMethod) -> Unit
) {
    var selected by remember { mutableStateOf(PaymentMethod.UPI) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth().wrapContentHeight()
        ) {
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)) {

                Text(
                    text = "Select payment method",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 20.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PaymentOption(
                        modifier     = Modifier.weight(1f),
                        painter      = PaymentImageProvider.upiPainter(),      // ✅ expect/actual
                        label        = "UPI",
                        isSelected   = selected == PaymentMethod.UPI,
                        onClick      = { selected = PaymentMethod.UPI }
                    )
                    PaymentOption(
                        modifier     = Modifier.weight(1f),
                        painter      = PaymentImageProvider.creditCardPainter(),
                        label        = "Credit card",
                        isSelected   = selected == PaymentMethod.CREDIT_CARD,
                        onClick      = { selected = PaymentMethod.CREDIT_CARD }
                    )
                    PaymentOption(
                        modifier     = Modifier.weight(1f),
                        painter      = PaymentImageProvider.netBankingPainter(),
                        label        = "Net banking",
                        isSelected   = selected == PaymentMethod.NET_BANKING,
                        onClick      = { selected = PaymentMethod.NET_BANKING }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(selected) },
                        shape = RoundedCornerShape(8.dp)
                    ) { Text("Confirm") }
                }
            }
        }
    }
}

@Composable
private fun PaymentOption(
    modifier: Modifier,
    painter: androidx.compose.ui.graphics.painter.Painter,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(100.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) SelectedBlueBg else UnselectedBg)
            .border(
                border = if (isSelected) BorderStroke(2.dp, SelectedBlue)
                else BorderStroke(1.dp, UnselectedBorder),
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 14.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            androidx.compose.foundation.Image(
                painter = painter,
                contentDescription = label,
                modifier = Modifier.size(40.dp),
                contentScale = ContentScale.Fit
            )
            Text(
                text = label,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                color = if (isSelected) SelectedBlue
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 8.dp, y = (-8).dp)
                    .size(22.dp)
                    .background(SelectedBlue, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = MifosIcons.Check,
                    contentDescription = "Selected",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

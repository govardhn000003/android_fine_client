package com.mifos.feature.individualCollectionSheet.paymentDetails


import androidclient.feature.collectionsheet.generated.resources.help2
import androidclient.feature.collectionsheet.generated.resources.payment
import androidclient.feature.collectionsheet.generated.resources.send_black
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import core.designsystem.generated.resources.Res
import org.jetbrains.compose.resources.painterResource

object PaymentImageProvider {
    @Composable
    fun upiPainter(): Painter =
        painterResource(androidclient.feature.collectionsheet.generated.resources.Res.drawable.payment)

    @Composable
    fun scanPainter(): Painter =
        painterResource(androidclient.feature.collectionsheet.generated.resources.Res.drawable.help2)

    @Composable
    fun creditCardPainter(): Painter =
        painterResource(androidclient.feature.collectionsheet.generated.resources.Res.drawable.send_black)

    @Composable
    fun netBankingPainter(): Painter =
        painterResource(androidclient.feature.collectionsheet.generated.resources.Res.drawable.payment)
}
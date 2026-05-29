package com.mifos.feature.client.clientEkycAdd

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@Composable
fun FileChip(
    fileName: String,
    //onClick: () -> Unit,
    onRemove: () -> Unit
) {

    val interactionSource = remember { MutableInteractionSource() }
    Box(modifier = Modifier.wrapContentWidth()) {
        Row(
            modifier = Modifier
                .align(Alignment.CenterStart) // now valid
                .fillMaxWidth()
                .background(
                    color = Color(0xFFF2F7FF),
                    shape = RoundedCornerShape(20.dp)
                )
                .border(1.dp, Color(0xFFB3D4FF), RoundedCornerShape(20.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = fileName,
                color = Color(0xFF1565C0),                 // readable blue
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                //fontFamily = FontFamily(Font(FontWeight.Medium)),
                modifier = Modifier
                    .widthIn(max = 263.dp)
                    .weight(1f)   // Avoid overflow, Takes Remaining SPACE
            )
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .border(1.dp, Color.Red, CircleShape)   // red circular border 1dp
                    .clickable(interactionSource = interactionSource, indication = null) { },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove",
                    tint = Color.Red,
                    modifier = Modifier
                        .size(14.dp)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) { onRemove() }
                )
            }
        }
    }

}

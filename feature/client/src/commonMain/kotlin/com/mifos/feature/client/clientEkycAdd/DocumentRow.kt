package com.mifos.feature.client.clientEkycAdd

import androidclient.feature.client.generated.resources.Res
import androidclient.feature.client.generated.resources.action_add
import androidclient.feature.client.generated.resources.action_view
import androidclient.feature.client.generated.resources.btn_submit
import androidclient.feature.client.generated.resources.no_file_selected
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mifos.core.common.enums.DocumentType
import com.mifos.core.designsystem.component.MifosOutlinedButton
import com.mifos.core.designsystem.icon.MifosIcons
import com.mifos.core.designsystem.theme.DesignToken
import com.mifos.core.ui.components.MifosRowWithTextAndButton
import com.mifos.feature.client.EntityDocumentState
import com.mifos.feature.client.clientAddDocuments.ClientAddDocumentScreenAction
import com.mifos.feature.client.clientAddDocuments.ClientAddDocumentScreenState
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.name
import org.jetbrains.compose.resources.stringResource

@Composable
fun DocumentRow(
    label: String,
    isChecked: Boolean,
    fileName: String?,
    onCheckedChange: (Boolean) -> Unit,
    onRemove: () -> Unit,
    //onChipClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)

    ) {
        Checkbox(
            checked = isChecked, /*|| isPicking*/  // ← Show checked while picking,
            onCheckedChange = onCheckedChange
        )

        Text(label, modifier = Modifier.width(80.dp))
        if (fileName != null) {
            FileChip(
                fileName = fileName,
                //onClick = onChipClick,
                onRemove = onRemove
            )
        }
    }
}

/*
@Composable
fun DocumentRow(
    label: String,
    isChecked: Boolean,
    fileName: String?,
    onCheckedChange: (Boolean) -> Unit,
    onRemove: () -> Unit,
    onChipClick: () -> Unit

) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        // Checkbox
        Checkbox(
            checked = isChecked,
            onCheckedChange = { onCheckedChange(it) }
        )

        // Label
        Text(
            text = label,
            modifier = Modifier.width(72.dp)
        )

        // FileChip on the RIGHT side
        if (fileName != null) {
            FileChip(
                fileName = fileName,
                onClick = onChipClick,   // ← new parameter
                onRemove = onRemove
            )
        }
    }
}
*/

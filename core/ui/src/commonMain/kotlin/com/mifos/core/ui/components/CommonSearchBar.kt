package com.mifos.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mifos.core.designsystem.icon.MifosIcons

@Composable
fun CommonSearchBar(
    modifier: Modifier,
    filterTypes: List<String>,
    searchText: String,
    onSearchTextChanged: (String) -> Unit,
    onSearch: (String) -> Unit,
    onFilterSelected: (String) -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val density = LocalDensity.current

    var buttonWidth by remember { mutableFloatStateOf(0f) }
    var buttonHeight by remember { mutableStateOf(0.dp) } // This Pushes, the Drop down to Button Height.

    Spacer(Modifier.height(8.dp))

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(43.dp)
            .background(Color.White, RoundedCornerShape(8.dp))
            .border(1.dp, Color(0xFFDDDDDD), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            tint = Color.Gray,
            modifier = Modifier.size(18.dp)
        )

        Spacer(Modifier.width(6.dp))

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {

            BasicTextField(
                value = searchText,
                onValueChange = onSearchTextChanged,
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(
                    fontSize = 13.sp,
                    color = Color.Black
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        keyboardController?.hide()
                        onSearch(searchText)
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned {
                        val height = it.size.height - 6f
                        buttonHeight = with(density) { height.toDp() }
                    }
            )

            if (searchText.isEmpty()) {
                Text(
                    text = "Search...",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }

        }

        if (searchText.isNotEmpty()) {
            IconButton(onClick = {
                onSearchTextChanged("")
                onSearch("") // Clears the Previous Results.
            }) {
                Icon(Icons.Default.Close, contentDescription = null)
            }
        }

        Spacer(Modifier.width(8.dp))

        var expanded by remember { mutableStateOf(false) }
            // For Filter.
        Box(
            modifier = Modifier.size(28.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = MifosIcons.Filter, //  KMP-safe
                contentDescription = null,
                modifier = Modifier.clickable { expanded = true }
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                offset = DpOffset(0.dp, buttonHeight - 11.dp)
            ) {
                filterTypes.forEach {
                    DropdownMenuItem(
                        text = { Text(it) },
                        onClick = {
                            expanded = false
                            onFilterSelected(it)
                        }
                    )
                }
            }
        }
    }
}
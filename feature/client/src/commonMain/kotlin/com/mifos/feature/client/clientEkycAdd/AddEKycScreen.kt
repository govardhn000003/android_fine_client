package com.mifos.feature.client.clientEkycAdd

import androidclient.feature.client.generated.resources.Res
import androidclient.feature.client.generated.resources.action_add
import androidclient.feature.client.generated.resources.action_go_back
import androidclient.feature.client.generated.resources.action_view
import androidclient.feature.client.generated.resources.add_document_title
import androidclient.feature.client.generated.resources.btn_back
import androidclient.feature.client.generated.resources.btn_submit
import androidclient.feature.client.generated.resources.document_name
import androidclient.feature.client.generated.resources.feature_client_description
import androidclient.feature.client.generated.resources.hint_description
import androidclient.feature.client.generated.resources.hint_document_name
import androidclient.feature.client.generated.resources.no_file_selected
import androidclient.feature.client.generated.resources.select_documents_title
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontFamily
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.Uri
import com.mifos.core.common.enums.DocumentType
import com.mifos.core.designsystem.component.MifosOutlinedButton
import com.mifos.core.designsystem.component.MifosScaffold
import com.mifos.core.designsystem.component.MifosSweetError
import com.mifos.core.designsystem.icon.MifosIcons
import com.mifos.core.designsystem.theme.DesignToken
import com.mifos.core.designsystem.theme.MifosTypography
import com.mifos.core.ui.components.MifosBreadcrumbNavBar
import com.mifos.core.ui.components.MifosFilePickerBottomSheet
import com.mifos.core.ui.components.MifosProgressIndicator
import com.mifos.core.ui.util.EventsEffect
import com.mifos.feature.client.EntityDocumentState
import com.mifos.feature.client.clientAddDocuments.ClientAddDocumentScreenAction
import com.mifos.feature.client.clientAddDocuments.ClientAddDocumentScreenEvents
import com.mifos.feature.client.clientAddDocuments.ClientAddDocumentScreenState
import com.mifos.feature.client.clientAddDocuments.ClientAddDocumentScreenViewmodel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf


@Composable
fun AddEKycScreen(
    clientId: Int,
    navController: NavController,
    navigateBack: () -> Unit,
    navigateToDocumentPreviewScreen: (Int,Int) -> Unit,
    viewModel: ClientAddDocumentScreenViewmodel = koinViewModel(parameters = { parametersOf(clientId) })
) {
        // Above, ViewModel With Parameters Passing.

    val state by viewModel.stateFlow.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var currentDocumentType by remember { mutableStateOf<DocumentType?>(null) }

    EventsEffect(viewModel.eventFlow) { events ->
        when (events) {
            ClientAddDocumentScreenEvents.OnNavigateBack -> navigateBack()
            is ClientAddDocumentScreenEvents.OnNavigateToPreviewScreen -> navigateToDocumentPreviewScreen(events.clientId,
                events.documentId)

            is ClientAddDocumentScreenEvents.OnShowToast -> {
                /*if(events.message.contains("success")) {

                }*/
                snackbarHostState.showSnackbar(
                    message = events.message,
                    duration = SnackbarDuration.Short
                )
            }
        }
    }

    LaunchedEffect(state.isEkycSuccess) {
        if (state.isEkycSuccess) {

            //  Send result back
            navController.previousBackStackEntry
                ?.savedStateHandle
                ?.set("EKYC_SUCCESS", true)

            //  Navigate back
            navController.popBackStack()
        }
    }


    //  Box wraps everything
        //  Layer 1 — Main screen content
        MultiDocumentSection(
            navController = navController,
            state = state,
            clientId = clientId,
            selectedFileNames = state.selectedFileNames,
            onAction = remember(viewModel) { { viewModel.trySendAction(it) } },
            snackbarHostState = snackbarHostState
        )
}

@Composable
private fun ClientAddDocumentsScreenDialog(
    state: ClientAddDocumentScreenState,
    onAction: (ClientAddDocumentScreenAction) -> Unit,
) {
    when (state.dialogState) {
        is ClientAddDocumentScreenState.DialogState.Error -> {
            MifosSweetError(
                message = state.dialogState.message,
                isRetryEnabled = false,
                buttonText = stringResource(Res.string.action_go_back),
            ) {
                onAction(ClientAddDocumentScreenAction.NavigateBack)
            }
        }

        ClientAddDocumentScreenState.DialogState.Loading -> {
            MifosProgressIndicator()
        }

        else -> {}
    }
}


// Multi- Document Selection UI.
@Composable
fun MultiDocumentSection(
    navController: NavController,
    state: ClientAddDocumentScreenState,
    clientId: Int,
    selectedFileNames: Map<DocumentType, String>,  // ✅ New parameter
    onAction: (ClientAddDocumentScreenAction) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {

    var currentDocumentType by remember { mutableStateOf<DocumentType?>(null) }
    var proofAadhar by remember { mutableStateOf(false) }
    var proofDrivingLicense by remember { mutableStateOf(false) }
    var proofVoterCard by remember { mutableStateOf(false) }
    var proofPan by remember { mutableStateOf(false) }

    var aadharFileName = state.selectedFileNames[DocumentType.AADHAAR]
    var panFileName = state.selectedFileNames[DocumentType.PAN]
    var voterFileName = state.selectedFileNames[DocumentType.VOTER_CARD]
    val dlFineName = state.selectedFileNames[DocumentType.DRIVING_LICENSE]

    var aadharFileUri by remember { mutableStateOf<Uri?>(null) }

    var dlFileName by remember { mutableStateOf<String?>(null) }
    var dlFileUri by remember { mutableStateOf<Uri?>(null) }

    //var voterFileName by remember { mutableStateOf<String?>(null) }
    var voterFileUri by remember { mutableStateOf<Uri?>(null) }

    //var panFileName by remember { mutableStateOf<String?>(null) }
    var panFileUri by remember { mutableStateOf<Uri?>(null) }
    //var currentDocumentType: CommonUtils.DocumentType? by remember { mutableStateOf< CommonUtils.DocumentType?>(null) }


    MifosScaffold(
        title = "",
        onBackPressed = {
            onAction(ClientAddDocumentScreenAction.NavigateBack)
        },
        modifier = modifier
            .background(MaterialTheme.colorScheme.onPrimary),
        snackbarHostState = snackbarHostState
    ) { paddingValues ->
        if (state.dialogState != null) {
            ClientAddDocumentsScreenDialog(
                state,
                onAction = onAction,
            )
        } else {
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize(),
            ) {
                MifosBreadcrumbNavBar(navController)
                Column(
                    Modifier.fillMaxSize()
                        .padding(
                            horizontal = DesignToken.padding.large,
                        ),
                ) {
                    /*fun pick(type: DocumentType) {
                        currentDocumentType = type
                        ClientAddDocumentScreenAction.AddNewDocument
                        //filePickerLauncher.launch()
                    }*/

                    Spacer(Modifier.height(DesignToken.spacing.largeIncreased))

                    Text(
                        stringResource(Res.string.add_document_title),
                        style = MifosTypography.titleMedium,
                    )
                    Spacer(Modifier.height(DesignToken.spacing.largeIncreased))

                    DocumentRow(
                        label = "Aadhar",
                        isChecked = proofAadhar,
                        fileName = selectedFileNames[DocumentType.AADHAAR],
                        onCheckedChange = {
                            proofAadhar = it
                            if (it) {
                                currentDocumentType = DocumentType.AADHAAR
                                onAction(ClientAddDocumentScreenAction.DocType(DocumentType.AADHAAR))
                                onAction(ClientAddDocumentScreenAction.AddNewDocument)
                            } else {
                                aadharFileName = null
                                aadharFileUri = null
                                // ✅ FIX Bug 1 — clear from ViewModel state too
                                onAction(ClientAddDocumentScreenAction.RemovePickedFile(DocumentType.AADHAAR))

                            }
                        },
                        onRemove = {
                            onAction(ClientAddDocumentScreenAction.RemovePickedFile(DocumentType.AADHAAR))

                            aadharFileName = null //  FIX Bug 2 — uncheck the checkbox
                            proofAadhar = false
                            aadharFileUri = null

                            onAction(ClientAddDocumentScreenAction.RemovePickedFile(DocumentType.AADHAAR)) // ✅ FIX Bug 2 — clear ViewModel state
                        }
                    )

                    // DRIVING LICENSE
                    DocumentRow(
                        label = "Driving License",
                        isChecked = proofDrivingLicense,
                        fileName = selectedFileNames[DocumentType.DRIVING_LICENSE],
                        onCheckedChange = {
                            proofDrivingLicense = it
                            if (it) {
                                currentDocumentType = DocumentType.DRIVING_LICENSE
                                //pick(DocumentType.DRIVING_LICENSE)
                                onAction(ClientAddDocumentScreenAction.DocType(DocumentType.DRIVING_LICENSE))
                                onAction(ClientAddDocumentScreenAction.AddNewDocument)
                            } else {
                                dlFileName = null
                                dlFileUri = null
                                //  FIX Bug 1 — clear from ViewModel state too
                                onAction(ClientAddDocumentScreenAction.RemovePickedFile(DocumentType.DRIVING_LICENSE))
                            }
                        },
                        onRemove = {
                            dlFileName = null
                            proofDrivingLicense = false
                            dlFileUri = null
                            onAction(ClientAddDocumentScreenAction.RemovePickedFile(DocumentType.DRIVING_LICENSE))
                        }
                    )

                    // PAN Card
                    DocumentRow(
                        label = "PAN",
                        isChecked = proofPan,
                        fileName = selectedFileNames[DocumentType.PAN],
                        onCheckedChange = {
                            proofPan = it
                            if (it) {
                                currentDocumentType = DocumentType.PAN
                                onAction(ClientAddDocumentScreenAction.DocType(DocumentType.PAN))
                                onAction(ClientAddDocumentScreenAction.AddNewDocument) // ADD this line

                            } else {
                                panFileName = null
                                panFileUri = null
                                //  FIX Bug 1 — clear from ViewModel state too
                                onAction(ClientAddDocumentScreenAction.RemovePickedFile(DocumentType.PAN))
                            }
                        },
                        onRemove = {
                            panFileName = null
                            panFileUri = null
                            proofPan = false  //  FIX Bug 2 — uncheck the checkbox
                            onAction(ClientAddDocumentScreenAction.RemovePickedFile(DocumentType.PAN)) //  FIX Bug 2 — clear ViewModel state
                            //proofRentalAgreement = false
                        }
                    )

                    if (state.showBottomSheet) {
                        MifosFilePickerBottomSheet(
                            onDismiss = {
                                onAction(ClientAddDocumentScreenAction.DismissBottomSheet)
                            },
                            onGalleryClick = {
                                onAction(ClientAddDocumentScreenAction.PickFromGallery)
                            },
                            onFilesClick = {
                                onAction(ClientAddDocumentScreenAction.PickFromFiles)
                            },
                            onMoreClick = {
                                onAction(ClientAddDocumentScreenAction.UseMoreOptions)
                            },
                        )
                    }

                    Spacer(Modifier.height(DesignToken.spacing.mediumSmall))

                    MifosOutlinedButton(
                        onClick = {
                            //.d("EKYC", "Selected files = ${state.selectedFiles.keys}")

                            if (state.submitMode == EntityDocumentState.SubmitMode.UPLOAD) {
                                onAction(
                                    ClientAddDocumentScreenAction.UploadFiles(
                                        files = state.selectedFiles.values.toList(),
                                        name = state.currentDocType.toString(),
                                        description = state.enteredDocumentDescription
                                    )
                                )

                                //onAction(ClientAddDocumentScreenAction.UploadDocument)
                            } else {
                                /*
                                onAction(
                                    ClientAddDocumentScreenAction.UpdateDocument(
                                        files = state.selectedFiles.values.toList(),
                                        name = state.enteredFileName,
                                        description = state.enteredDocumentDescription
                                    )
                                ) */
                                onAction(ClientAddDocumentScreenAction.UpdateDocument)
                            }
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(
                                alpha = .12f,
                            ),
                            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(
                                .5f,
                            ),
                        ),
                        border = BorderStroke(
                            if (state.step == EntityDocumentState.Step.VIEW) {
                                1.dp
                            } else {
                                0.dp
                            },
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ),
                        shape = DesignToken.shapes.medium,
                        modifier = Modifier
                            .height(DesignToken.sizes.iconExtraLarge)
                            .fillMaxWidth(),
                        enabled = state.step == EntityDocumentState.Step.ADD,
                    ) {
                        Icon(
                            imageVector = MifosIcons.RightTick,
                            contentDescription = "submit button",
                            modifier = Modifier.size(DesignToken.sizes.iconSmall),
                        )
                        Spacer(Modifier.width(DesignToken.spacing.small))
                        Text(
                            stringResource(Res.string.btn_submit),
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = FontFamily.SansSerif,
                        )
                    }
                }
            }

        }
    }

    /*
                    DocumentRow(
                        label = "Voter Identity",
                        isChecked = proofVoterCard,
                        fileName = selectedFileNames[DocumentType.VOTER_CARD],
                        onCheckedChange = {
                            proofVoterCard = it
                            if (it) {
                                currentDocumentType = DocumentType.VOTER_CARD
                                onAction(
                                    ClientAddDocumentScreenAction.DocType(DocumentType.VOTER_CARD)
                                )
                                onAction(ClientAddDocumentScreenAction.AddNewDocument)     // Open picker when checkbox checked
                            } else {
                                voterFileName = null
                                voterFileUri = null
                            }
                        },
                        onRemove = {
                            dlFileName = null
                            proofDrivingLicense = false
                            onAction(ClientAddDocumentScreenAction.RemovePickedFile(DocumentType.VOTER_CARD))

                        }
                    )
*/

}



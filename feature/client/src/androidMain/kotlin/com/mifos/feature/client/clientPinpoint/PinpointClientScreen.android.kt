/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.feature.client.clientPinpoint

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.provider.Settings
import android.util.Log
import androidclient.feature.client.generated.resources.Res
import androidclient.feature.client.generated.resources.feature_client_cancel_button
import androidclient.feature.client.generated.resources.feature_client_description_label
import androidclient.feature.client.generated.resources.feature_client_latitude_label
import androidclient.feature.client.generated.resources.feature_client_longitude_label
import androidclient.feature.client.generated.resources.feature_client_pinpoint_location_marker_title
import androidclient.feature.client.generated.resources.feature_client_saved_latitude
import androidclient.feature.client.generated.resources.feature_client_saved_longitude
import androidclient.feature.client.generated.resources.feature_client_select_location_dialog_title
import androidclient.feature.client.generated.resources.feature_client_submit_button
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import com.mifos.core.designsystem.icon.MifosIcons
import com.mifos.core.model.objects.clients.ClientAddressResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource
import java.util.Locale
import kotlin.coroutines.cancellation.CancellationException

// Helper: check if GPS/Network location is enabled
fun isLocationEnabled(context: Context): Boolean {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
}

// Helper: check if location permission is granted
fun isLocationPermissionGranted(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            ) == PackageManager.PERMISSION_GRANTED
}

@Composable
internal actual fun PinpointLocationItem(
    pinpointLocation: ClientAddressResponse,
    onStartUpdateAddress: (ClientAddressResponse) -> Unit,
    onDeleteAddress: (Int, Int) -> Unit,
) {
    val cameraPositionState = rememberCameraPositionState {
        pinpointLocation.latitude?.let { latitude ->
            pinpointLocation.longitude?.let { longitude ->
                position = CameraPosition.fromLatLngZoom(LatLng(latitude, longitude), 15f)
            }
        }
    }

    val uiSettings by remember {
        mutableStateOf(MapUiSettings(zoomControlsEnabled = false))
    }

    var showPinPointDialog by rememberSaveable { mutableStateOf(false) }
    var showViewDialog by rememberSaveable { mutableStateOf(false) }

    if (showPinPointDialog) {
        PinPointSelectDialog(
            onDismissRequest = { showPinPointDialog = false },
            updateAddress = {
                onStartUpdateAddress(pinpointLocation)
                showPinPointDialog = false
            },
            deleteAddress = {
                pinpointLocation.id?.let { id ->
                    pinpointLocation.clientId?.let { clientId ->
                        onDeleteAddress(clientId, id)
                    }
                }
                showPinPointDialog = false
            },
        )
    }

    if (showViewDialog) {
        PinpointLocationViewScreen(
            pinpointLocation = pinpointLocation,
            onDismiss = { showViewDialog = false },
        )
    }

    OutlinedCard(
        modifier = Modifier.padding(8.dp),
        colors = CardDefaults.outlinedCardColors(MaterialTheme.colorScheme.surface),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(150.dp),
        ) {
            GoogleMap(
                modifier = Modifier.matchParentSize(),
                cameraPositionState = cameraPositionState,
                uiSettings = uiSettings,
            ) {
                pinpointLocation.latitude?.let { latitude ->
                    pinpointLocation.longitude?.let { longitude ->
                        Marker(
                            state = MarkerState(position = LatLng(latitude, longitude)),
                            title = stringResource(Res.string.feature_client_pinpoint_location_marker_title),
                        )
                    }
                }
            }

            Box(
                Modifier
                    .matchParentSize()
                    .combinedClickable(
                        onClick = { showViewDialog = true },
                        onLongClick = { showPinPointDialog = true },
                    ),
            )
        }

        Text(
            modifier = Modifier.padding(8.dp),
            text = pinpointLocation.placeAddress.orEmpty(),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
fun PinpointLocationViewScreen(
    pinpointLocation: ClientAddressResponse,
    onDismiss: () -> Unit,
) {
    val lat = pinpointLocation.latitude ?: 0.0
    val lng = pinpointLocation.longitude ?: 0.0
    val position = LatLng(lat, lng)

    val cameraPositionState = rememberCameraPositionState {
        this.position = CameraPosition.fromLatLngZoom(position, 15f)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 4.dp,
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = pinpointLocation.placeAddress ?: "Location",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 8.dp),
                )

                GoogleMap(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp),
                    cameraPositionState = cameraPositionState,
                    uiSettings = MapUiSettings(
                        zoomControlsEnabled = true,
                        scrollGesturesEnabled = true,
                        zoomGesturesEnabled = true,
                    ),
                ) {
                    Marker(
                        state = MarkerState(position = position),
                        title = pinpointLocation.placeAddress ?: "Location",
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Lat: $lat",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Lng: $lng",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End),
                ) {
                    Text("Close")
                }
            }
        }
    }
}

@Composable
actual fun PinpointMapDialogScreen(
    initialLat: Double?,
    initialLng: Double?,
    initialDescription: String?,
    onSubmit: (lat: Double, lng: Double, description: String) -> Unit,
    onCancel: () -> Unit,
) {
    val context = LocalContext.current
    val isUpdate = initialLat != null && initialLng != null

    var locationEnabled by remember { mutableStateOf(isLocationEnabled(context)) }
    var permissionGranted by remember { mutableStateOf(isLocationPermissionGranted(context)) }
    var showLocationOffDialog by remember { mutableStateOf(false) }
    var locationDialogShown by remember { mutableStateOf(false) }

    // Re-check when returning from Settings
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                locationEnabled = isLocationEnabled(context)
                permissionGranted = isLocationPermissionGranted(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Show dialog only once on first load if location is off
    LaunchedEffect(Unit) {
        if (!isUpdate && (!locationEnabled || !permissionGranted) && !locationDialogShown) {
            showLocationOffDialog = true
            locationDialogShown = true
        }
    }

    if (showLocationOffDialog) {
        AlertDialog(
            onDismissRequest = {
                showLocationOffDialog = false
                onCancel()
            },
            title = { Text("Location Required") },
            text = {
                Text(
                    if (!permissionGranted) {
                        "Location permission is required to detect your current position. Please grant location permission in App Settings."
                    } else {
                        "Your GPS is turned off. Please turn on location to pinpoint your current position accurately."
                    },
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLocationOffDialog = false
                        val intent = if (!permissionGranted) {
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = android.net.Uri.parse("package:${context.packageName}")
                            }
                        } else {
                            Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                        }
                        context.startActivity(intent)
                    },
                ) {
                    Text("Turn On")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showLocationOffDialog = false
                        onCancel()
                    },
                ) {
                    Text("Cancel")
                }
            },
        )
        return
    }

    PinpointMapContent(
        initialLat = initialLat,
        initialLng = initialLng,
        initialDescription = initialDescription,
        isUpdate = isUpdate,
        onSubmit = onSubmit,
        onCancel = onCancel,
    )
}

@SuppressLint("MissingPermission")
@Composable
private fun PinpointMapContent(
    initialLat: Double?,
    initialLng: Double?,
    initialDescription: String?,
    isUpdate: Boolean,
    onSubmit: (lat: Double, lng: Double, description: String) -> Unit,
    onCancel: () -> Unit,
) {
    val context = LocalContext.current

    // No wrong default! Use null until GPS gives real position
    var latlng by remember {
        mutableStateOf(
            if (isUpdate && initialLat != null && initialLng != null) {
                LatLng(initialLat, initialLng)
            } else {
                null
            },
        )
    }

    var isDirty by remember { mutableStateOf(false) }
    var isLoadingLocation by remember { mutableStateOf(!isUpdate) }

    val displayLat = latlng?.let {
        if (isDirty) String.format(Locale.US, "%.6f", it.latitude) else it.latitude.toString()
    } ?: "Detecting..."

    val displayLng = latlng?.let {
        if (isDirty) String.format(Locale.US, "%.6f", it.longitude) else it.longitude.toString()
    } ?: "Detecting..."

    var description by remember { mutableStateOf(initialDescription ?: "") }
    val maxDescriptionLength = 255

    val isSubmitEnabled = latlng != null && if (isUpdate) {
        val initLatLng = LatLng(initialLat ?: 0.0, initialLng ?: 0.0)
        (latlng != initLatLng || description != initialDescription) &&
                description.length <= maxDescriptionLength
    } else {
        description.trim().isNotEmpty() && description.length <= maxDescriptionLength
    }

    val roundedLatLng = latlng?.let {
        LatLng(
            "%.2f".format(Locale.US, it.latitude).toDouble(),
            "%.2f".format(Locale.US, it.longitude).toDouble(),
        )
    }

    val markerState = rememberMarkerState(position = latlng ?: LatLng(0.0, 0.0))
    val coroutineScope = rememberCoroutineScope()

    val cameraPositionState = rememberCameraPositionState {
        latlng?.let { position = CameraPosition.fromLatLngZoom(it, 15f) }
    }

    fun fetchLocation() {
        coroutineScope.launch {
            isLoadingLocation = true
            try {
                val location = withContext(Dispatchers.IO) {
                    val fused = LocationServices.getFusedLocationProviderClient(context)
                    val cancellationTokenSource = CancellationTokenSource()
                    try {
                        fused.getCurrentLocation(
                            Priority.PRIORITY_HIGH_ACCURACY,
                            cancellationTokenSource.token,
                        ).await() ?: fused.lastLocation.await()
                    } catch (e: Exception) {
                        fused.lastLocation.await()
                    }
                }

                location?.let {
                    val newLatLng = LatLng(it.latitude, it.longitude)
                    latlng = newLatLng
                    markerState.position = newLatLng
                    isDirty = true
                    try {
                        cameraPositionState.animate(
                            CameraUpdateFactory.newLatLngZoom(newLatLng, 15f),
                        )
                    } catch (e: CancellationException) {
                        Log.w("PinpointClientScreen", "Camera animation cancelled: ${e.message}")
                    }
                } ?: Log.w("PinpointClientScreen", "Location returned null")
            } catch (e: SecurityException) {
                Log.e("PinpointClientScreen", "Permission error: ${e.message}")
            } catch (e: Exception) {
                Log.e("PinpointClientScreen", "Error getting location: ${e.message}")
            } finally {
                isLoadingLocation = false
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!isUpdate) fetchLocation()
    }

    LaunchedEffect(markerState.position) {
        if (latlng != null && markerState.position != latlng) {
            latlng = markerState.position
            isDirty = true
        }
    }

    Dialog(onDismissRequest = onCancel) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 4.dp,
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(Res.string.feature_client_select_location_dialog_title),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f),
                    )

                    IconButton(
                        onClick = { fetchLocation() },
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            imageVector = MifosIcons.MyLocation,
                            contentDescription = "Refresh location",
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }

                if (isLoadingLocation) {
                    Text(
                        text = "Detecting your location...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }

                GoogleMap(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .padding(vertical = 8.dp),
                    cameraPositionState = cameraPositionState,
                    onMapClick = { newLatLng ->
                        latlng = newLatLng
                        isDirty = true
                        markerState.position = newLatLng
                    },
                ) {
                    if (latlng != null) {
                        Marker(
                            state = markerState,
                            draggable = true,
                            title = stringResource(Res.string.feature_client_pinpoint_location_marker_title),
                        )
                    }
                }

                Row {
                    OutlinedTextField(
                        value = displayLat,
                        onValueChange = {},
                        label = { Text(stringResource(Res.string.feature_client_latitude_label)) },
                        enabled = false,
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )

                    OutlinedTextField(
                        value = displayLng,
                        onValueChange = {},
                        label = { Text(stringResource(Res.string.feature_client_longitude_label)) },
                        enabled = false,
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(maxDescriptionLength) },
                    label = { Text(stringResource(Res.string.feature_client_description_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(
                    text = "${description.length} / $maxDescriptionLength",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (description.length >= maxDescriptionLength) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(top = 4.dp),
                )

                roundedLatLng?.let {
                    Text(
                        stringResource(Res.string.feature_client_saved_latitude, it.latitude),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        stringResource(Res.string.feature_client_saved_longitude, it.longitude),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row {
                    Button(
                        onClick = { onCancel() },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(Res.string.feature_client_cancel_button))
                    }

                    Spacer(Modifier.size(8.dp))

                    Button(
                        onClick = {
                            roundedLatLng?.let { latLng ->
                                onSubmit(latLng.latitude, latLng.longitude, description.trim())
                            }
                        },
                        enabled = isSubmitEnabled,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(Res.string.feature_client_submit_button))
                    }
                }
            }
        }
    }
}
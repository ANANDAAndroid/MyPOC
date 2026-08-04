package com.example.mypoc.google_map_auto_complete_new.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.libraries.places.api.Places
import com.example.mypoc.ui.theme.MyPOCTheme
import com.example.mypoc.google_map_auto_complete_new.state.AutocompletePredictionItem
import com.example.mypoc.google_map_auto_complete_new.state.PlaceSearchUiState
import com.example.mypoc.google_map_auto_complete_new.state.SearchState
import com.example.mypoc.google_map_auto_complete_new.viewmodel.PlaceSearchViewModel

@Composable
fun PlaceSearchScreen(
    viewModel: PlaceSearchViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val placesClient = remember { Places.createClient(context) }

    PlaceSearchContent(
        uiState = uiState,
        onQueryChange = {
            viewModel.onQueryChanged(it,placesClient)
        },
        onSearchActiveChange = viewModel::onSearchActiveChanged,
        onPlaceClick = { viewModel.selectPlace(it,placesClient) },
        onClearQuery = { viewModel.onQueryChanged("",placesClient) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceSearchContent(
    uiState: PlaceSearchUiState,
    onQueryChange: (String) -> Unit,
    onSearchActiveChange: (Boolean) -> Unit,
    onPlaceClick: (String) -> Unit,
    onClearQuery: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .padding(16.dp),
    ) {
        // Material 3 DockedSearchBar Component
        DockedSearchBar(
            inputField = {
                SearchBarDefaults.InputField(
                    query = uiState.query,
                    onQueryChange = onQueryChange,
                    onSearch = { onSearchActiveChange(false) },
                    expanded = uiState.isSearching,
                    onExpandedChange = onSearchActiveChange,
                    placeholder = {
                        Text(
                            text = "Search for a location...",
                            color = colorScheme.onSurfaceVariant,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = colorScheme.primary,
                        )
                    },
                    trailingIcon = {
                        if (uiState.query.isNotEmpty()) {
                            IconButton(onClick = onClearQuery) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear",
                                    tint = colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    },
                )
            },
            expanded = uiState.isSearching,
            onExpandedChange = onSearchActiveChange,
            modifier = Modifier.align(Alignment.TopCenter),
            colors = SearchBarDefaults.colors(
                containerColor = colorScheme.surface,
            )
        ) {
            // Autocomplete Results Content Box
            when (val state = uiState.searchState) {
                is SearchState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = colorScheme.primary)
                    }
                }

                is SearchState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(state.predictions) { item ->
                            ListItem(
                                headlineContent = {
                                    Text(
                                        text = item.primaryText,
                                        color = colorScheme.onSurface
                                    )
                                },
                                supportingContent = {
                                    Text(
                                        text = item.secondaryText,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                },
                                leadingContent = {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = colorScheme.primary
                                    )
                                },
                                colors = ListItemDefaults.colors(
                                    containerColor = colorScheme.surface
                                ),
                                modifier = Modifier
                                    .clickable {
                                        onPlaceClick(item.placeId)
                                    }
                                    .fillMaxWidth()
                            )
                            HorizontalDivider(color = colorScheme.outline)
                        }
                    }
                }

                is SearchState.Error -> {
                    Text(
                        text = state.message,
                        color = colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                SearchState.Idle -> {
                    // Show nothing or initial state info
                }
            }
        }

        // Render Selected Location Info below SearchBar
        uiState.selectedPlace?.let { place ->
            Card(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorScheme.surface
                ),
                border = BorderStroke(1.dp, colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = place.displayName ?: "Unknown Name",
                        style = MaterialTheme.typography.titleLarge,
                        color = colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = place.formattedAddress ?: "No address available",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant
                    )
                    place.location?.let { latLng ->
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Lat: ${latLng.latitude}, Lng: ${latLng.longitude}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PlaceSearchContentPreview_Idle() {
    MyPOCTheme {
        PlaceSearchContent(
            uiState = PlaceSearchUiState(
                query = "",
                isSearching = false,
                searchState = SearchState.Idle
            ),
            onQueryChange = {},
            onSearchActiveChange = {},
            onPlaceClick = {},
            onClearQuery = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PlaceSearchContentPreview_Searching() {
    MyPOCTheme {
        PlaceSearchContent(
            uiState = PlaceSearchUiState(
                query = "New York",
                isSearching = true,
                searchState = SearchState.Success(
                    predictions = listOf(
                        AutocompletePredictionItem("1", "Times Square", "Manhattan, NY"),
                        AutocompletePredictionItem("2", "Central Park", "Manhattan, NY"),
                        AutocompletePredictionItem("3", "Empire State Building", "Manhattan, NY")
                    )
                )
            ),
            onQueryChange = {},
            onSearchActiveChange = {},
            onPlaceClick = {},
            onClearQuery = {}
        )
    }
}

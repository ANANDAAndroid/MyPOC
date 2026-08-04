package com.example.mypoc.google_map_auto_complete_new.state

import com.google.android.libraries.places.api.model.Place

data class PlaceSearchUiState(
    val query: String = "",
    val isSearching: Boolean = false,
    val searchState: SearchState = SearchState.Idle,
    val selectedPlace: Place? = null
)

sealed interface SearchState {
    data object Idle : SearchState
    data object Loading : SearchState
    data class Success(val predictions: List<AutocompletePredictionItem>) : SearchState
    data class Error(val message: String) : SearchState
}

data class AutocompletePredictionItem(
    val placeId: String,
    val primaryText: String,
    val secondaryText: String
)

package com.example.mypoc.google_map_auto_complete_new.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.libraries.places.api.model.AutocompleteSessionToken
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.android.libraries.places.api.net.PlacesClient
import com.example.mypoc.google_map_auto_complete_new.state.AutocompletePredictionItem
import com.example.mypoc.google_map_auto_complete_new.state.PlaceSearchUiState
import com.example.mypoc.google_map_auto_complete_new.state.SearchState
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.kotlin.awaitFetchPlace
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

class PlaceSearchViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(PlaceSearchUiState())
    val uiState: StateFlow<PlaceSearchUiState> = _uiState.asStateFlow()

    private var sessionToken: AutocompleteSessionToken = AutocompleteSessionToken.newInstance()
    private var searchJob: Job? = null

    fun onQueryChanged(newQuery: String, placesClient: PlacesClient) {
        _uiState.update { it.copy(query = newQuery) }
        if (newQuery.isBlank()) {
            _uiState.update { it.copy(searchState = SearchState.Idle) }
            return
        }

        searchJob = viewModelScope.launch {
            delay(300.milliseconds)
            fetchAutocompletePredictions(newQuery, placesClient)
        }
    }

    fun onSearchActiveChanged(active: Boolean) {
        _uiState.update { it.copy(isSearching = active) }
    }

    private fun fetchAutocompletePredictions(query: String, placesClient: PlacesClient) {
        _uiState.update { it.copy(searchState = SearchState.Loading) }
        val request = FindAutocompletePredictionsRequest.builder()
            .setSessionToken(sessionToken)
            .setQuery(query)
            .build()

        placesClient.findAutocompletePredictions(request)
            .addOnSuccessListener { response ->
                val items = response.autocompletePredictions.map { prediction ->
                    AutocompletePredictionItem(
                        placeId = prediction.placeId,
                        primaryText = prediction.getPrimaryText(null).toString(),
                        secondaryText = prediction.getSecondaryText(null).toString()
                    )
                }
                _uiState.update { it.copy(searchState = SearchState.Success(items)) }
            }
            .addOnFailureListener { exception ->
                _uiState.update {
                    it.copy(
                        searchState = SearchState.Error(
                            exception.localizedMessage ?: "Unknown Error"
                        )
                    )
                }
            }
    }

    fun selectPlace(placeId: String, placesClient: PlacesClient) {
        _uiState.update { it.copy(isSearching = false) }

        // Required parameters for Place Details
        val placeFields = listOf(
            Place.Field.ID,
            Place.Field.DISPLAY_NAME,
            Place.Field.LOCATION,
            Place.Field.FORMATTED_ADDRESS
        )

        viewModelScope.launch {
            try {
                val response = placesClient.awaitFetchPlace(placeId, placeFields) {
                    setSessionToken(sessionToken)
                }

                _uiState.update {
                    it.copy(
                        selectedPlace = response.place,
                        query = response.place.displayName ?: ""
                    )
                }

                // Reset session token after a selection is made
                sessionToken = AutocompleteSessionToken.newInstance()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

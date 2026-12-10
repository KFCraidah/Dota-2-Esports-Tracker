package com.example.dota2esportstracker.data.api

import kotlinx.serialization.json.Json

/**
 * JSON configuration used for every OpenDota response.
 *
 * Shared between the app and the unit tests so that the tests verify the real
 * parsing behaviour instead of a copy of the settings.
 */
val openDotaJson: Json = Json {
    // OpenDota adds fields over time; unknown ones must not break parsing.
    ignoreUnknownKeys = true
}

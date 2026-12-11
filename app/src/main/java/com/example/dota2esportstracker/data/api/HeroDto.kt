package com.example.dota2esportstracker.data.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One hero from OpenDota `/heroes`. The endpoint returns 128 heroes and is used
 * to turn the `hero_id` of a player into a readable name.
 */
@Serializable
data class HeroDto(
    @SerialName("id") val id: Int,
    @SerialName("localized_name") val localizedName: String = "",
)

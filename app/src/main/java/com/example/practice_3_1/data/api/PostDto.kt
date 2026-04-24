package com.example.practice_3_1.data.api

import com.google.gson.annotations.SerializedName

/** JSON transfer object returned by the remote API. */
data class PostDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("body") val body: String
)

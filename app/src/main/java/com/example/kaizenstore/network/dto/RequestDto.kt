package com.example.kaizenstore.network.dto

import com.google.gson.annotations.SerializedName

data class RequestDto(
    val id: Long? = null,

    val title: String,
    val description: String,

    val kind: String,
    val category: String,
    val status: String = "new",

    @SerializedName("author_id")
    val authorId: String? = null,

    @SerializedName("assignee_id")
    val assigneeId: String? = null,

    @SerializedName("assignee_name")
    val assigneeName: String? = null,

    @SerializedName("expected_effect")
    val expectedEffect: String? = null,

    @SerializedName("resolution_note")
    val resolutionNote: String? = null,

    val rating: Int? = null,

    val feedback: String? = null
)
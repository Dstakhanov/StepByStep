package com.stepbystep.app.model

data class Project(
    val id: Long,
    val name: String,
    val description: String,
    val targetCount: Int,
    val progress: Int
)

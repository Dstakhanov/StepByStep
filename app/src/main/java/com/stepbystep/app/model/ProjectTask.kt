package com.stepbystep.app.model

data class ProjectTask(
    val id: Long,
    val projectId: Long,
    val taskId: Long,
    val taskName: String,
    val effect: Int,
    val addedAt: Long
)

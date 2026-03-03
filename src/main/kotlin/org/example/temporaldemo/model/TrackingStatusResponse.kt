package org.example.temporaldemo.model

import org.example.temporaldemo.database.TrackingStatus
import java.time.Instant
import java.util.UUID

data class TrackingStatusResponse(
    val trackingId: UUID,
    val workflowId: String,
    val status: TrackingStatus,
    val request: ImportRequest,
    val updatedAt: Instant,
)

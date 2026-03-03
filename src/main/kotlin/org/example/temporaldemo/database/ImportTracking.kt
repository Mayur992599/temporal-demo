package org.example.temporaldemo.database

import org.example.temporaldemo.model.ImportRequest
import java.time.Instant
import java.util.UUID

data class ImportTracking(
    val trackingId: UUID = UUID.randomUUID(),
    val workflowId: String,
    var status: TrackingStatus = TrackingStatus.PENDING,
    val request: ImportRequest,
    val createdAt: Instant = Instant.now(),
    var updatedAt: Instant = Instant.now()
)

enum class TrackingStatus {
    PENDING, RUNNING, SUPERSEDED, COMPLETED, FAILED
}

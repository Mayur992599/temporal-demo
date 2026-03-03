package org.example.temporaldemo.receiver

import io.temporal.activity.ActivityInterface
import io.temporal.spring.boot.ActivityImpl
import org.example.temporaldemo.database.InMemoryTrackingStore
import org.example.temporaldemo.database.TrackingStatus
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.*

@ActivityInterface
interface TrackingActivity {
    fun markRunning(trackingId: String)
    fun markSuperseded(trackingId: String)
    fun markCompleted(trackingId: String)
    fun markFailed(trackingId: String, error: String)
}

@Component
@ActivityImpl(workers = ["IMPORT_WORKER"])
class TrackingActivityImpl(
    private val store: InMemoryTrackingStore
) : TrackingActivity {

    override fun markRunning(trackingId: String) = updateStatus(trackingId, TrackingStatus.RUNNING)
    override fun markSuperseded(trackingId: String) = updateStatus(trackingId, TrackingStatus.SUPERSEDED)
    override fun markCompleted(trackingId: String) = updateStatus(trackingId, TrackingStatus.COMPLETED)
    override fun markFailed(trackingId: String, error: String) = updateStatus(trackingId, TrackingStatus.FAILED)

    private fun updateStatus(trackingId: String, status: TrackingStatus) {
        store.findById(UUID.fromString(trackingId))?.let {
            it.status = status
            it.updatedAt = Instant.now()
            store.save(it)
        }
    }
}

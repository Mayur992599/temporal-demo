package org.example.temporaldemo.database

import org.springframework.stereotype.Component
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Component
class InMemoryTrackingStore {
    private val store = ConcurrentHashMap<UUID, ImportTracking>()

    fun save(tracking: ImportTracking) {
        store[tracking.trackingId] = tracking
    }

    fun findById(trackingId: UUID): ImportTracking? = store[trackingId]

    fun findByWorkflowId(workflowId: String): List<ImportTracking> =
        store.values.filter { it.workflowId == workflowId }

    fun findPendingByWorkflowId(workflowId: String): List<ImportTracking> =
        store.values.filter { it.workflowId == workflowId && it.status == TrackingStatus.PENDING }
}

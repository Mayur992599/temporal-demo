package org.example.temporaldemo.controller

import io.temporal.api.enums.v1.WorkflowIdReusePolicy
import io.temporal.client.WorkflowClient
import io.temporal.client.WorkflowOptions
import org.example.temporaldemo.database.ImportTracking
import org.example.temporaldemo.database.InMemoryTrackingStore
import org.example.temporaldemo.model.ImportAcceptedResponse
import org.example.temporaldemo.model.ImportRequest
import org.example.temporaldemo.model.ImportSignal
import org.example.temporaldemo.model.TrackingStatusResponse
import org.example.temporaldemo.service.ImportWorkflow
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import java.util.*

@RestController
class DemoController(
    private val workflowClient: WorkflowClient,
    private val store: InMemoryTrackingStore,
) {

    @PostMapping("/import")
    fun triggerImport(@RequestBody request: ImportRequest): ImportAcceptedResponse {
        val trackingId = UUID.randomUUID()
        val workflowId = request.vendorWorkflowId()

        // Save new tracking entry
        store.save(
            ImportTracking(
                trackingId = trackingId,
                workflowId = workflowId,
                request = request
            )
        )

        // SignalWithStart
        val options = WorkflowOptions.newBuilder()
            .setWorkflowId(workflowId)
            .setTaskQueue("IMPORT_QUEUE")
            // While a run is OPEN, Temporal guarantees only one run per WorkflowId.
            .setWorkflowIdReusePolicy(WorkflowIdReusePolicy.WORKFLOW_ID_REUSE_POLICY_ALLOW_DUPLICATE)
            .build()

        val stub = workflowClient.newWorkflowStub(ImportWorkflow::class.java, options)
        val batch = workflowClient.newSignalWithStartRequest()
        batch.add(stub::execute, request)
        batch.add(stub::updatePayload, ImportSignal(request, trackingId.toString()))
        workflowClient.signalWithStart(batch)

        return ImportAcceptedResponse(
            workflowId = workflowId,
            trackingId = trackingId.toString()
        )
    }

    @GetMapping("/status/{trackingId}")
    fun getStatus(@PathVariable trackingId: UUID): ResponseEntity<TrackingStatusResponse> {
        val tracking = store.findById(trackingId)
            ?: return ResponseEntity.notFound().build()

        return ResponseEntity.ok(
            TrackingStatusResponse(
                trackingId = tracking.trackingId,
                workflowId = tracking.workflowId,
                status = tracking.status,
                request = tracking.request,
                updatedAt = tracking.updatedAt
            )
        )
    }

    @GetMapping("/status/all/{workflowId}")
    fun getAllByWorkflowId(@PathVariable workflowId: String): ResponseEntity<List<TrackingStatusResponse>> {
        val results = store.findByWorkflowId(workflowId)
            .sortedByDescending { it.createdAt }
            .map {
                TrackingStatusResponse(
                    trackingId = it.trackingId,
                    workflowId = it.workflowId,
                    status = it.status,
                    request = it.request,
                    updatedAt = it.updatedAt
                )
            }
        return ResponseEntity.ok(results)
    }
}

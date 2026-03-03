package org.example.temporaldemo.model

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@JsonIgnoreProperties(ignoreUnknown = true)
data class ImportRequest(
    val geId: String,
    val ownerType: String,
    val ownerId: String,
    val s3Url: String
) {
    /**
     * Stable per-vendor key.
     * Using this as Temporal WorkflowId ensures there's only one open Workflow run per vendor at a time.
     */
    fun vendorWorkflowId(): String = "vendor_${geId}_${ownerType}_${ownerId}"

    // Backwards-compatible name (used by controller today).
    fun getTemporalWorkflowId(): String = vendorWorkflowId()
}

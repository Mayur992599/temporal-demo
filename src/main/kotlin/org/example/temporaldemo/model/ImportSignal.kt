package org.example.temporaldemo.model

data class ImportSignal(
    val request: ImportRequest,
    val trackingId: String
)

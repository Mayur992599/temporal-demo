package org.example.temporaldemo.service

import io.temporal.workflow.SignalMethod
import io.temporal.workflow.WorkflowInterface
import io.temporal.workflow.WorkflowMethod
import org.example.temporaldemo.model.ImportRequest
import org.example.temporaldemo.model.ImportSignal

@WorkflowInterface
interface ImportWorkflow {

    /**
     * The main entry point of your workflow. It defines the lifecycle — when it starts and when it ends.
     * Think of it as the main() function of your workflow.
     */
    @WorkflowMethod
    fun execute(initialRequest: ImportRequest)

    /**
     * A way to send data/events to a running workflow from outside.
     * It's fire-and-forget — the caller doesn't wait for a response.
     * Your workflow can receive signals at any point during its execution.
     * so in nutshell if something is changed for same workflow id you will receive update here
     */
    @SignalMethod
    fun updatePayload(newRequest: ImportSignal)

}

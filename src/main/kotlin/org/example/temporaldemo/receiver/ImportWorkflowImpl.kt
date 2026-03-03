package org.example.temporaldemo.receiver

import io.temporal.activity.ActivityOptions
import io.temporal.spring.boot.WorkflowImpl
import io.temporal.workflow.Workflow
import org.example.temporaldemo.model.ImportRequest
import org.example.temporaldemo.model.ImportSignal
import org.example.temporaldemo.service.ImportWorkflow
import java.time.Duration

@WorkflowImpl(taskQueues = ["IMPORT_QUEUE"], workers = ["IMPORT_WORKER"])
class ImportWorkflowImpl : ImportWorkflow {
    private var pending: ImportSignal? = null
    private var status: String = "RUNNING"
    private val toSupersede = mutableListOf<String>()
    private val logger = Workflow.getLogger(ImportWorkflowImpl::class.java)

    private val tracking = Workflow.newActivityStub(
        TrackingActivity::class.java,
        ActivityOptions.newBuilder()
            .setStartToCloseTimeout(Duration.ofSeconds(10))
            .setTaskQueue("IMPORT_QUEUE")
            .build()
    )

    override fun updatePayload(signal: ImportSignal) {

        /**
         * "Last-One-Wins" Logic:
         * If a new signal arrives while another is still waiting in 'pending',
         * the older one is moved to 'toSupersede' (skipped) and the new
         * signal becomes the active 'pending' request.
         */
        pending?.let { toSupersede.add(it.trackingId) }
        pending = signal
    }

    /**
     * the execute method uses Workflow.await { pending != null }. This means:
     *
     * The Worker picks up the task.
     *
     * The Worker sees pending is null.
     *
     * The Worker "shelves" the workflow in the Temporal Server's database (so it uses no memory/CPU).
     *
     * When a Signal arrives, the Temporal Server wakes up the Worker and
     * says: "Hey, pending just changed. Finish the execution!"
     */
    override fun execute(initialRequest: ImportRequest) {

        /**
         * If the workflow starts without data,
         * it "hibernates" efficiently. It doesn't consume CPU cycles;
         * it simply pauses until the pending variable is no longer null (triggered by a signal).
         */
        if (pending == null) {
            Workflow.await { pending != null }
        }

        while (pending != null) {
            val current = pending!!
            pending = null

            //for any IDs that were skipped. This is an external side effect (e.g., updating a DB status)
            toSupersede.forEach { tracking.markSuperseded(it) }
            toSupersede.clear()

            tracking.markRunning(current.trackingId)  // ← activity call
            try {
                // your real work here
                for (i in 1..7) {
                    logger.info("Working for $i seconds with ${current.request.s3Url}")
                    Workflow.sleep(Duration.ofSeconds(i.toLong()))
                }

                tracking.markCompleted(current.trackingId)  // ← activity call
                logger.info("Request is completed for $current")
            } catch (e: Exception) {
                tracking.markFailed(current.trackingId, e.message ?: "unknown")  // ← activity call
                logger.error("Processing failed for trackingId: ${current.trackingId}")
            }
        }

        status = "COMPLETED"
    }

}

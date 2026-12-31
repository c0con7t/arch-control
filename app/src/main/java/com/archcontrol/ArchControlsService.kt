package com.archcontrol

import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import android.service.controls.Control
import android.service.controls.ControlsProviderService
import android.service.controls.actions.ControlAction
import java.util.concurrent.Flow
import java.util.function.Consumer

class ArchControlsService : ControlsProviderService() {

    companion object {
        const val CONTROL_ID = "arch_linux_control"
    }

    private fun openPanelIntent(): PendingIntent =
        PendingIntent.getActivity(
            this, 0,
            Intent(this, LaunchActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

    private fun buildControl(): Control =
        Control.StatelessBuilder(CONTROL_ID, openPanelIntent())
            .setTitle("Arch Linux")
            .setSubtitle("Desktop Environment")
            .setCustomIcon(Icon.createWithResource(this, R.drawable.ic_arch))
            .build()

    private fun once(list: List<Control>): Flow.Publisher<Control> =
        Flow.Publisher { subscriber ->
            subscriber.onSubscribe(object : Flow.Subscription {
                private var sent = false
                override fun request(n: Long) {
                    if (sent) return
                    sent = true
                    list.forEach { subscriber.onNext(it) }
                    subscriber.onComplete()
                }
                override fun cancel() {}
            })
        }

    override fun createPublisherForAllAvailable(): Flow.Publisher<Control> =
        once(listOf(buildControl()))

    override fun createPublisherFor(controlIds: MutableList<String>): Flow.Publisher<Control> =
        once(controlIds.filter { it == CONTROL_ID }.map { buildControl() })

    override fun performControlAction(
        controlId: String,
        action: ControlAction,
        consumer: Consumer<Int>
    ) {
        startActivity(Intent(this, LaunchActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        consumer.accept(ControlAction.RESPONSE_OK)
    }
}

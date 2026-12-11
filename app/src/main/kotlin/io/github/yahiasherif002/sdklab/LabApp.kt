package io.github.yahiasherif002.sdklab

import ai.luciq.library.Luciq
import ai.luciq.library.invocation.LuciqInvocationEvent
import android.app.Application

class LabApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.LUCIQ_TOKEN.isBlank()) return
        Luciq.Builder(this, BuildConfig.LUCIQ_TOKEN)
            .setInvocationEvents(LuciqInvocationEvent.SHAKE, LuciqInvocationEvent.FLOATING_BUTTON)
            .build()
    }
}

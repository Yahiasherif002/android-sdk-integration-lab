package io.github.yahiasherif002.sdklab

import ai.luciq.library.Luciq
import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity() {
    private val cart = Cart(
        listOf(Item("Notebook", 4500), Item("Pen", 1200), Item("Stapler", 8900)),
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        findViewById<TextView>(R.id.sdk_status)
            .setText(if (Luciq.isBuilt()) R.string.sdk_on else R.string.sdk_off)
        findViewById<Button>(R.id.remove_item).setOnClickListener {
            cart.removeLast()
            render()
        }
        render()
    }

    private fun render() {
        findViewById<TextView>(R.id.summary).text = getString(
            R.string.summary,
            cart.size,
            money(cart.totalCents),
            cart.averagePriceCents()?.let(::money) ?: getString(R.string.no_average),
        )
    }

    private fun money(cents: Int): String =
        String.format(Locale.ROOT, "%d.%02d EGP", cents / 100, cents % 100)
}

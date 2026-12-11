package io.github.yahiasherif002.sdklab

data class Item(val name: String, val priceCents: Int)

class Cart(items: List<Item>) {
    private val items = items.toMutableList()

    val size: Int get() = items.size

    val totalCents: Int get() = items.sumOf { it.priceCents }

    fun removeLast() {
        items.removeLastOrNull()
    }

    fun averagePriceCents(): Int? = if (items.isEmpty()) null else totalCents / items.size
}

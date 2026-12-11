package io.github.yahiasherif002.sdklab

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CartTest {
    @Test
    fun totalAndAverageOfThreeItems() {
        val cart = Cart(listOf(Item("Notebook", 4500), Item("Pen", 1200), Item("Stapler", 8900)))

        assertEquals(14600, cart.totalCents)
        assertEquals(4866, cart.averagePriceCents())
    }

    @Test
    fun removingAnItemLowersTheTotal() {
        val cart = Cart(listOf(Item("Notebook", 4500), Item("Pen", 1200)))

        cart.removeLast()

        assertEquals(1, cart.size)
        assertEquals(4500, cart.totalCents)
    }

    @Test
    fun emptyCartHasNoAverage() {
        val cart = Cart(listOf(Item("Pen", 1200)))

        cart.removeLast()

        assertEquals(0, cart.totalCents)
        assertNull(cart.averagePriceCents())
    }
}

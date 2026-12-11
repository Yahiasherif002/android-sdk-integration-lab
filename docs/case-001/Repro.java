import io.github.yahiasherif002.sdklab.Cart;
import io.github.yahiasherif002.sdklab.Item;
import java.util.List;

public class Repro {
    public static void main(String[] args) {
        Cart cart = new Cart(List.of(new Item("Notebook", 4500), new Item("Pen", 1200), new Item("Stapler", 8900)));
        for (int tap = 1; tap <= 3; tap++) {
            cart.removeLast();
            System.out.println("tap " + tap + ": items=" + cart.getSize() + " average=" + cart.averagePriceCents());
        }
    }
}

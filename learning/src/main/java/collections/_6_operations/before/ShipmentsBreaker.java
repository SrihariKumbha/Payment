package collections._6_operations.before;



import collections.common.Product;

import java.util.ArrayList;
import java.util.List;

public class ShipmentsBreaker
{
    public static Product door = new Product("Wooden Door", 35);
    public static Product floorPanel = new Product("Floor Panel", 25);
    public static Product window = new Product("Glass Window", 10);

    public static void main(String[] args)
    {
        var shipment = new Shipment();

        shipment.add(door);
        shipment.add(window);
        shipment.add(door);
        shipment.add(window);
        shipment.add(floorPanel);

        shipment.prepare();

        List<Product> lightVanProducts = shipment.getLightVanProducts();
        System.out.println("lightVanProducts = ");
        lightVanProducts.forEach(System.out::println);
    }
}

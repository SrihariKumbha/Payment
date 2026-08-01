package collections._4_maps.before;

import java.util.HashMap;

public class AdvancedOperations
{
    public static void main(String[] args)
    {
        var defaultProduct = new Product(-1, "Whatever the customer wants", 100);

        var idToProduct = new HashMap<Integer, Product>();
        idToProduct.put(1, ProductFixtures.door);
        idToProduct.put(2, ProductFixtures.floorPanel);
        idToProduct.put(3, ProductFixtures.window);

        System.out.println(idToProduct.getOrDefault(5, defaultProduct));
        idToProduct.putIfAbsent(2, defaultProduct);
        System.out.println(idToProduct.getOrDefault(2, defaultProduct));

        idToProduct.replaceAll((key, oldProduct) -> {
            return new Product(
                   oldProduct.getId(),
                   oldProduct.getName(),
                   oldProduct.getWeight()+10);
        });
        System.out.println("product after the replaceAll -> "+idToProduct);

        var result = idToProduct.computeIfAbsent(10, key -> new Product(10, "Unown product", 100));
        System.out.println("product after the compute -> "+result);
    }
}

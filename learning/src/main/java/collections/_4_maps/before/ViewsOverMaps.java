package collections._4_maps.before;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;


//Put update the map, if the key is present, if no key then it'll create new object
//remove if it has only value then only it will remove
public class ViewsOverMaps
{
    public static void main(String[] args)
    {
        var idToProduct = new HashMap<Integer, Product>();
        idToProduct.put(1, ProductFixtures.door);
        idToProduct.put(2, ProductFixtures.floorPanel);
        idToProduct.put(3, ProductFixtures.window);
        System.out.println(idToProduct);

        System.out.println(idToProduct.containsValue(ProductFixtures.door));

        var ids=idToProduct.keySet();
        var products= idToProduct.values();

        //remove
        ids.remove(1); //best practice
        idToProduct.remove(products.remove(ProductFixtures.floorPanel));

        System.out.println("After removal : "+idToProduct);

        idToProduct.put(2, ProductFixtures.floorPanel);
        System.out.println("Put method result : "+idToProduct);
        idToProduct.putAll(idToProduct);
        System.out.println("Put All method result : "+idToProduct);

        var entries = idToProduct.entrySet();
        //you can add duplicate elemets to entry object
        System.out.println("After entries :"+entries);

    }
}

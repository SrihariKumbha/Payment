package collections._4_maps.before;

import java.util.HashMap;
import java.util.Map;

public class MapProductLookupTable implements ProductLookupTable
{
    Map <Integer, Product> products = new HashMap<>();
    @Override
    public void addProduct(final Product productToAdd)
    {
        products.putIfAbsent(productToAdd.getId(), productToAdd);
    }

    @Override
    public Product lookupById(final int id) {
        return products.computeIfPresent(id, (k, product) -> product);
    }

    @Override
    public void clear()
    {
    }
}

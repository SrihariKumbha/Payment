package collections._3_lists.before;



import collections.common.Product;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

public class Shipment implements Iterable<Product>
{
    private static final int LIGHT_VAN_MAX_WEIGHT = 20;
    List<Product> products= new ArrayList<>();
    List<Product> lightVanProducts= new ArrayList<>();
    List<Product> HeavyVanProducts= new ArrayList<>();

    public void add(Product product)
    {
        products.add(product);
    }

    public boolean replace(Product oldProduct, Product newProduct)
    {
        int index = products.indexOf(oldProduct);
        if(index==-1){
            return false;
        }
        products.add(index, newProduct);
        return true;
    }

    public  Product lookUById(int id)
    {
       return Optional.of(id)
               .filter(index -> index >= 0 && index < products.size())
               .map(products::get)
               .orElse(null);
    }

    public int prepare()
    {
        products.sort(Product.BY_WEIGHT);
        return IntStream.range(0, products.size())
                .filter(i -> products.get(i).weight() > LIGHT_VAN_MAX_WEIGHT)
                .findFirst()
                .orElse(0);
    }

    public List<Product> getHeavyVanProducts()
    {
        int heavy= this.prepare();
        lightVanProducts.clear();
        IntStream.range(heavy, products.size())
                .mapToObj(products::get)
                .forEach(lightVanProducts::add);
        return lightVanProducts;
    }

    public List<Product> getLightVanProducts()
    {
        int light = this.prepare();
        HeavyVanProducts.clear();
        IntStream.range(0, light)
                .mapToObj(products::get)
                .forEach(HeavyVanProducts::add);
        return HeavyVanProducts;
    }

    public Iterator<Product> iterator()
    {
        return null;
    }

    public boolean stripHeavyProducts()
    {
        return false;
    }
}

package collections._6_operations.before;

import java.util.*;

public class UnmodifiableVsImmutable
{
    public static void main(String[] args)
    {
        var mutableCountryToPopulation = new HashMap<>();
        mutableCountryToPopulation.put("UK", 67);
        mutableCountryToPopulation.put("USA", 328);
        /*mutableCountryToPopulation.put("IN", null); //copyof will trow error*/

        var unmodifiableCountryToPopulation = Collections.unmodifiableMap(mutableCountryToPopulation);
        var copied=Map.copyOf(mutableCountryToPopulation);

        //If you want to create modifible then below
        var mutableCopy=new HashMap<>(mutableCountryToPopulation);

        System.out.println("mutable country population: , unmodifiableCountryToPopulation keeps track "+unmodifiableCountryToPopulation);
        System.out.println("mutable country population: , Copy of doesn't keeps track "+unmodifiableCountryToPopulation);
        mutableCountryToPopulation.putIfAbsent("JP",22);
        System.out.println("mutable country population: "+unmodifiableCountryToPopulation);
        mutableCopy.putIfAbsent("DE",55);
        System.out.println("mutable country population: "+mutableCopy);


        //Map

        var Countries = Map.ofEntries(Map.entry("UK",67),Map.entry("USA",328),Map.entry("DE",null)); //null not allowed
        var countriesToPop=Map.of("UK", 22,"US",23,"DE",null); //null not allowed
        System.out.println("Countries: "+Countries);
        System.out.println("CountriesToPop: "+countriesToPop);
    }
}

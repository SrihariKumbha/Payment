package tutorial;

import java.io.FileNotFoundException;
import java.io.PrintStream;

public class Properties {
    public static void main(String[] args) {
        String a="Srihari";
        String b="Srihari"; //String pool
        String c=new String("Srihari"); // explicitly telling that we need separate object.
        String d=new String("Srihari");

            System.out.println(a==b);
        System.out.println(a.equals(b));
        System.out.println(c.equals(d));
        System.out.println(c==d);
        System.out.println(a.charAt(0));
/*        PrintStream p=new PrintStream("sssss");
        p.println();*/

}}

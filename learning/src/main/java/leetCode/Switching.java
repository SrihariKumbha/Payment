package leetCode;

import java.util.Scanner;

public class Switching {
    public static void main(String[] args) {
        try(Scanner sc=new Scanner(System.in)){
            String fruit=sc.next();
            String name=sc.next();

            switch (fruit) {
                case "mango":
                    System.out.println("mangoo " + name);
                    break;
                case "apple":
                    System.out.println("apple");
                    break;
                case "orange":
                    System.out.println("orange");
                    break;
                case "goa":
                    System.out.println("goa");
                    break;
                default:
                    System.out.println("non mango");
                    break;
            }

            /*better way to write
            switch (fruit) {
                case "mango" -> System.out.println("mangoo "+name);
                case "apple" -> System.out.println("apple");
                case "orange" -> System.out.println("orange");
                case "goa" -> System.out.println("goa");
                default -> System.out.println("non mango");
            }*/
        }

    }
}

import java.util.ArrayList;
import java.util.Scanner;

public class Listwork {
    public static void main(String[] args) {
        System.out.println("Working");
        Listwork l = new Listwork();
        l.listOfLists();
    }

    public void listOfLists() {
        ArrayList<ArrayList<Integer>> list = new ArrayList<>();
        Scanner in = new Scanner(System.in);

        for (int i = 0; i < 3; i++) {
            list.add(new ArrayList<>());
        }

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                list.get(i).add(in.nextInt());
            }
        }
        System.out.println("List " + list);
    }
}


class Solution {
    public void whichWeekDay(int day) {
        switch(day){
            case 1:
                System.out.print("Monday");
                break;
        }
        int[] arr= new int[7];

    }
}

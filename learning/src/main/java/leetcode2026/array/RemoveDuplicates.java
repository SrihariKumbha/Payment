package leetcode2026.array;

import java.util.HashSet;
import java.util.Set;

public class RemoveDuplicates {
    public static void main(String[] args) {
        int [] arr = {1,1,1,1,1,1,1,1,1};
        removeDuplicates(arr);
    }

    private static void removeDuplicates(int[] arr) {
        Set<Integer> set = new HashSet<>();
        for(int a: arr){
            set.add(a);
        }
        System.out.println("After remove Duplicates : "+set);
    }
}
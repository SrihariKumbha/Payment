package leetcode2026.array;

import java.util.HashMap;
import java.util.Map;

public class Threesum {
    public static void main(String[] args) {
        int[] arr={1,2,3,5,7,9,5};
        int target=21;
        threeSum(arr,target);

    }

    private static void threeSum(int[] arr, int target) {
        Map<Integer, Integer> map = new HashMap<>();
        for (int i = 0; i < arr.length-1; i++) {
            if(map.containsKey(target-(arr[i]+arr[i+1]))){
                System.out.println(map.get(arr[i]+" "+arr[i+1]+" "+i));

            }
            else {
                map.put(arr[i],i);
                map.put(arr[i+1],i+1);
        }}
    }
}

package leetcode2026.array;

import java.util.HashMap;
import java.util.Map;

public class TwoSum {
    public static void main(String[] args) {
        int[] arr = {1,2,3,4,5};
        int target = 7;
        twoSum(arr,target);
    }

    private static void twoSum(int[] arr, int target) {
        Map<Integer, Integer> map = new HashMap<>();
        for(int i=0;i<arr.length;i++){
            if(map.containsKey(target-arr[i])){
                map.get(target-arr[i]);
                System.out.println(map.get(target-arr[i])+ " and "+i);

            }
            map.put(arr[i],i);
        }
        System.out.println("Not found");
    }
}

package leetcode2026.array;

import java.util.Arrays;

public class LargestAndSmalest {
    public static void main(String[] args) {
        int[] arr={-1,1,3,8,2,18,4,2,200};
        int [] largeAndsmall = findLargestAndSmallest(arr);
        System.out.println(Arrays.toString(largeAndsmall));
    }

    private static int[] findLargestAndSmallest(int[] arr) {
        int max=arr[0];
        int min=arr[0];
        for(int i=0;i<arr.length;i++){
            if(arr[i]>max){
                max=arr[i];
            }
            if(arr[i]<min){
                min=arr[i];
            }
        }
        System.out.println(max);
        return new  int[]{max,min};
    }
}

package leetCode.Arrays;

import java.util.Arrays;

public class ShuffletheArray {
    public static void main(String[] args) {
        int[] nums={2,5,1,3,4,7};
        int n=nums.length/2;
        System.out.println(Arrays.toString(shuffletheArrya(nums,n)));

    }

    private static int[] shuffletheArrya(int[] nums, int n) {
        int[] targetArray=new int[nums.length];
        for(int i=0;i<n;i++){
            targetArray[2*i]=nums[i];
            targetArray[(2*i)+1]=nums[i+n];
        }
        return targetArray;
    }
}

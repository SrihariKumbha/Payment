package leetCode.Arrays;

import java.util.Arrays;

class ArraysZeroPermutation {
    public static void main(String[] args) {
        int[] nums = {5,0,1,2,3,4};
        int[] ans=buildArray(nums);
        System.out.println("Looping ans :"+ Arrays.toString(ans));
        System.out.println("Using stream  :"+ Arrays.toString(ans));

    }

    public static int[] buildArray(int[] nums) {

        int[] ans=new int[nums.length];
        for(int i=0;i<=nums.length-1;i++){
            ans[i]=nums[i];

        }
    return ans;
    }


}

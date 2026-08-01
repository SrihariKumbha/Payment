package leetCode.Arrays;


import java.util.Arrays;

public class RunningSum {
    public static void main(String[] args) {
        int[] nums = {1,2,3,4};
        System.out.println(Arrays.toString(runningSum2(nums)));
    }

    //In-place Modification (Optimized Space)
    static int[] runningSum2(int[] arr){
        for(int i=1;i<arr.length;i++){
            arr[i]=arr[i]+arr[i-1];
        }
        return arr;
    }

    //

    public static int[] runningSum(int[] nums) {
        int[] result = new int[nums.length];
        result[0]=nums[0];
        for (int i = 1; i < nums.length; i++) {
            result[i]=result[i-1]+nums[i];
        }
        System.out.println("List :: "+ Arrays.toString(result));
        return result;
    }
}
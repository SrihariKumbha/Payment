package leetCode.Arrays;

import java.util.Arrays;

//solving patter : just aim on array length....once the length reached it has to repeat....

public class ConcatenationofArray {
    public static void main(String[] args) {
        int[] nums = {1,2,1,7,3,2,6,8};
        int[] ans=getConcatenation(nums);
        System.out.println(Arrays.toString(ans));

    }
    public static int[] getConcatenation(int[] nums) {
        int[] ans=new int[nums.length*2];
        for(int i=0;i<nums.length;i++){
            ans[i]=nums[i];
            ans[i+ nums.length]=nums[i]; //formula add length +i since after length of the original array it has to repeat
        }
        System.out.println("nums "+Arrays.toString(nums));
        return ans;

    }
}

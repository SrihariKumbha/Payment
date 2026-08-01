package leetCode.Arrays;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

//solution pattern.......ith number in ith index....answer is there in question itself

public class TargetArray {
    public static void main(String[] args) {

        int[] nums = {0,1,2,3,4};
        int[] index = {0,1,2,2,1};
        System.out.println(Arrays.toString(targetArray(nums,index)));
    }
    private static int[] targetArray(int[] nums, int[] index){
        int[] result=new int[nums.length];
        List<Integer> target=new ArrayList<>();
        for(int i=0; i<nums.length;i++){
            target.add(index[i],nums[i]);
        }
        for(int i=0;i<nums.length;i++){
            result[i]=target.get(i);
        }
        return result;
    }
}
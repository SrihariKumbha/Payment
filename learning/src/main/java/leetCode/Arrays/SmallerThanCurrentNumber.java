package leetCode.Arrays;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;


/*S1 : create a duplicate list*
s2 : loop all the elements
s3 : loop one element with all
s4 : if element is smaller than corresponding element from the above loop then increase the count/
 */


//crete a map like value and index,
//now the values has thier numner occurences and value are keys and occurences are values
//get the values using array values(array values are keys for maps)

public class SmallerThanCurrentNumber {
    public static void main(String[] args) {
        int [] nums={8,1,2,2,3};
        int[] finalResult=OptimalApproch(nums);
        System.out.println(Arrays.toString(finalResult));

    }

    //O(n log n)

    private static int[] OptimalApproch(int[] nums) {
        int[] sortedarrray =nums.clone();
        Arrays.sort(sortedarrray);
        Map<Integer, Integer> map=new HashMap<>();
        for(int i=0;i<sortedarrray.length;i++){
            map.putIfAbsent(sortedarrray[i],i);
        }
        System.out.println(map);
        int[] result = new int[nums.length];
        for(int i=0;i<result.length;i++){
            result[i]=map.get(nums[i]);
        }
        return result;
    }


    //	O(n²)
    private static int[] smallerThanCurrentNumber(int[] nums) {
        int[] result = new int[nums.length];
        for (int i = 0; i < result.length; i++) {
            int c = 0;
            for (int j = 0; j < result.length; j++) {
                if (nums[i] > nums[j])
                    c++;
            }
            result[i] = c;
        }
        return result;
    }
}

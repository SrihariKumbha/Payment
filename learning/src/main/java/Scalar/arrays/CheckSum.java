package Scalar.arrays;


// Logic : Given an array of integers and a sum, check if any two numbers in the array add up to the given sum.
// Example: Input: arr = [1, 2, 3, 4, 5], sum = 9
// Output: true (4 + 5 = 9)

// Logic1 : I != J and arr[i] + arr[j] = sum
// Brute Force : O(n^2) time complexity and O(1) space complexity
// Check all pairs of elements in the array and check if their sum is equal to the given sum. there will be a reputation of pairs so we can start j from i+1

// Logic2 : instead of upper half we can use lower half of the pairs


public class CheckSum {
    public static void main(String[] args) {
        int[] arr = {1, 2, 3, 4, 5};
        int sum = 9;
        System.out.println(checkSumLogic1(arr, sum));
        System.out.println(checkSumLogic2(arr, sum));
}

    private static boolean checkSumLogic2(int[] arr, int sum) {
        int c=0;
        for(int i=0;i<arr.length;i++){
            c++;
            for(int j=0;j<i;j++){
                if(arr[i]+arr[j]==sum){
                    System.out.println("count is "+c);
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean checkSumLogic1(int[] arr, int sum) {
        int c=0;
        for(int i=0;i<arr.length;i++){
            c++;
            for(int j=i+1;j<arr.length;j++){
                if(arr[i]+arr[j]==sum){
                    System.out.println("count is "+c);
                    return true;
                }
            }
        }
        return false;
    }
    }

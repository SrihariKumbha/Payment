package leetCode.binarySearch;

import java.util.Arrays;
//smallest element in an array that is greater and equal to target
//s1 : same as it is like binery search
//s2 : if the target found then as it is...
// if not we have to print the very next small element of the target
//logic....if the taget not found, just return start value instead of -1
// since that is where the loops breaks...
// loop will break when start is bigger than end..why loop breaks...
// since the element is not present in array the start will get increse till greater than end

//aim It will return the index of that number in an array

public class BinarySearch {
    public static void main(String[] args) {
        int[] arr = {1,5,6,7,10,20,30,40};
        int target = 11;
        System.out.println(binarySearchMethod(arr, target));
    }

    private static int binarySearchMethod(int[] arr, int target) {
        Arrays.sort(arr);
        int start = 0;
        int end = arr.length-1;
        while (start <= end) {
            int mid = start + (end - start) / 2;
            if (target > arr[mid]) {
                start = mid + 1;
            } else if (target < arr[mid]) {
                end = mid - 1;

            } else
                return arr[mid+1];

        }
        return arr[start];
    }
}

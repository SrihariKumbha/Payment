package Scalar.arrays;
import java.util.Arrays;

public class RotationOfArray {
    public static void main(String[] args) {
        int[] arr = {1, 2, 3, 4, 5};
        int k = 2;  // rotate right by 2
        rotateOfArray(arr, k);
        System.out.println(Arrays.toString(arr)); // [4, 5, 1, 2, 3]
    }

    private static void rotateOfArray(int[] A, int B) {
        int n = A.length;
        B = B % n; // handle B > n

        // Step 1: reverse whole array
        reverse(A, 0, n - 1);

        // Step 2: reverse first B elements
        reverse(A, 0, B - 1);

        // Step 3: reverse remaining n-B elements
        reverse(A, B, n - 1);
    }

    private static void reverse(int[] arr, int start, int end) {
        while (start < end) {
            int temp = arr[start];
            arr[start] = arr[end];
            arr[end] = temp;
            start++;
            end--;
        }
    }
}

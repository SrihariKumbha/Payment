package leetCode.Arrays;

import java.util.Arrays;
public class FirstMissingPositive {
    public static void main(String[] args) {
        int[] nums = {1, 2, 0,99,3};
        System.out.println(firstMissingPositive(nums)); // Should print 3
    }

    private static int firstMissingPositive(int[] nums) {
        Arrays.sort(nums); // O(n log n) time

        int expected = 1;
        for (int num : nums) {
            if (num < expected) continue; // skip negatives and 0
            if (num == expected) {
                expected++; // move to next expected number
            } else if (num > expected) {
                break; // gap found
            }
        }
        return expected;
    }
}


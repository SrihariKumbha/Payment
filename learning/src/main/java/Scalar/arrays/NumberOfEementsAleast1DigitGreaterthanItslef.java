package Scalar.arrays;

import java.util.Arrays;

public class NumberOfEementsAleast1DigitGreaterthanItslef {
    public static void main(String[] args) {
        int[] arr = {123, 456, 789, 12, 34, 56, 7, 789};
        System.out.println(numberOfEementsAleast1DigitGreaterthanItslef(arr));
    }

    private static int numberOfEementsAleast1DigitGreaterthanItslef(int[] arr) {
        Arrays.stream(arr).sorted().toArray();

        return 0;
    }
}

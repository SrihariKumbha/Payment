package leetCode.leanierSearch;

public class EvenNumOfDigits {
    public static void main(String[] args) {
        int[] arr = {11, 333, 5666, 7777};
        System.out.println(evenNumOfDigits(arr));

    }


    private static int evenNumOfDigits(int[] arr) {
        int count = 0;
        for (int a : arr) { //a=11
            if (even(a)) {
                count++;
            }
        }
        return count;
    }

    private static boolean even(int a) {
        a = Math.abs(a); // make sure negative numbers are treated the same
        int c = 0;
        while (a > 0) {
            c++; //a=333, c=1
            a = a / 10; //33
        }
        return c % 2 == 0;
    }

    private static boolean even2(int a) {
        return String.valueOf(Math.abs(a)).length() % 2 == 0;
    }
}

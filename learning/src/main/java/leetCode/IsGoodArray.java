package leetCode;

public class IsGoodArray{
    public static void main(String[] args) {
        int[] A={1,2,3,4,5};
        isGoodArray(A);
    }
public static boolean isGoodArray(int[] A) {
    int x = A[0], y;
    for (int a: A) {
        while (a > 0) {
            y = x % a;
            x = a;
            a = y;
            System.out.println(y);
        }

    }
    return x == 1;
}}

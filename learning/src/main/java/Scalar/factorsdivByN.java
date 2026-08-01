package Scalar;


//problem : Number of iteration to reduce n to 1 by dividing by N
//eg: n=50
//50/2=25
//25/2=12
//12/2=6
//6/2=3
//3/2=1
//so ans is 5
//formula is log2(n) for N= 2 and log3(n) for N=3

public class factorsdivByN {
    public static void main(String[] args) {
        int n = 50;
        System.out.println(countFactors2(n));
        System.out.println(countFactors3(n));
    }

    private static int countFactors2(int n) {
        int i = 0;
        while (n > 1) {
            n = n / 2;
            i++;
        }
        return i;
    }

    private static int countFactors3(int n) {
        int i = 0;
        while (n > 1) {
            n = n / 3;
            i++;
        }
        return i;
    }


}
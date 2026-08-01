package Scalar;

public class timComplexity {

    public static void main(String[] args) {
        int n=10;
        checkLoop(n);
    }

    private static void checkLoop(int n) {
        for(int i=0;i<n;i++){
            for(int j=i-1;j>n && j>i;j++){
                System.out.print("* ");
            }
    }

}}

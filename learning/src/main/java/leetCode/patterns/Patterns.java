package leetCode.patterns;

import static java.lang.System.*;

public class Patterns {
    static int n=7;
    static String s="1234567812!@#$%^&78923q567";
    public static void main(String[] args) {
        pattern2(n);
        /*pattern2(n);
        out.println();
        pattern3(n);
        out.println();
        pattern4(n);
        pattern5(n);
        pattern7(n);
        out.println(pattern8(s));*/

    }

    private static boolean pattern8(String value) {
        return value.matches("\\d+"); // Matches one or more digits
    }

    private static void pattern7(int n) {
        int i, j, k;
        for (i = 1; i <= n; i++) {
            for (j = 1; j < n; j++) {
                out.print(" ");
            }
            for(j=1; j<=i; j++) {
                out.print("* ");
            }
            out.println();
        }


    }

    private static void pattern6(int n) {
        int i, j, k;
        for (i = 0; i <= n; i++) {
            for (j = n - i; j > 0; j--) {
                out.print("* ");
            }
            out.println();
        }


    }

    private static void pattern5(int n) {
        int i,j;
        for(i=0;i<n;i++){
            for(j=n-i;j>1;j--){
                out.print(" ");
            }
            for(j=1;j<=i;j++){
                out.print("*");
            }
            out.println();
        }}

    private static void pattern4(int n) {
        int i,j;
        for(i=0;i<n;i++){
            for(j=n-i;j>1;j--){
                out.print(" ");
            }
            for(j=0;j<n;j++){
            out.print("* ");
        }
            out.println();
    }}

    private static void pattern3(int n) {
        {
            int i, j;
            // outer loop to handle rows
            for (i = 0; i < n-1; i++) {
                // inner loop to print spaces.
                for (j = n - i; j > 1; j--) {
                    System.out.print(" ");
                }
                for (j = 0; j <= i; j++) {
                    System.out.print("* ");
                }
                // printing new line for each row
                System.out.println();
            }
            for (i = n-1; i>=0; i--) {
                for (j = n - i; j > 1; j--) {
                    System.out.print(" ");
                }
                for (j = 0; j <= i; j++) {
                    System.out.print("* ");
                }
                // inner loop to print spaces.
                // printing new line for each row
                System.out.println();
            }
        }
    }

    private static void pattern2(int n) {
        for (int i = 1; i <=n; i++) {
            for (int j = 1; j <=n; j++){
                if(i==1 || i==n || j==1 || j==n){
                    out.print("*");
                }
                else out.print(" ");
            }
            out.println(" ");
        }
    }

    private static void pattern1(int n) {
        for (int i = 1; i <=n; i++) {
            for (int j = 1; j <=i; j++)
                out.print("*");
            out.println(" ");
        }
    }

}

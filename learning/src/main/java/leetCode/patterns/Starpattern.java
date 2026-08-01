package leetCode.patterns;


// find the relation between rows and columns
// all you need is how manu columns for that rows

public class Starpattern {
    public static void main(String[] args) {
        pattern6(5);
    }

    static void pattern8(int n){
        for(int row=1;row<2*n-1;row++){
            int atEveryIndex=11111;
            for(int col=0;col<2*n-1;col++){
                System.out.println(atEveryIndex);
            }
        }
    }


    static void pattern6(int n) {
        for (int row = 1; row < n * 2; row++) {
            int numOfSpaces = row <= n ? n - row + 1 : row - n + 1;
            int numberOfColumns = row <= n ? row : 2 * n - row;
            for (int space = 0; space < numOfSpaces; space++) {
                System.out.print("  ");
            }
            for (int col = numberOfColumns; col >= 1; col--) {
                System.out.print(col + " ");
            }
            for (int col = 2; col <= numberOfColumns; col++) {
                System.out.print(col + " ");
            }
            System.out.println();
        }

    }

    static void pattern7(int n){
        for(int row=1;row<=n;row++){
            for(int space=0;space<n-row;space++){
                System.out.print("  ");
            }
            for(int col=row;col>=1;col--){
                System.out.print(col+" ");
            }
            for(int col=2;col<=row;col++){
                System.out.print(col+" ");
            }

            System.out.println();
        }

    }

    private static void pattern5(int number) {
        for(int row=0;row<2*number;row++){

            int totalColumnsForRow=row>number?2*number-row:row;
            int numOfSpaces = row<=number?number-row+1:row-number+1;
            int spaces=number-totalColumnsForRow;
            for(int space=0;space<spaces;space++){
                System.out.print(" ");
            }
            for(int col=0;col<totalColumnsForRow;col++){
                System.out.print("* ");
            }
            System.out.println(" ");
        }

    }

    //*
    //* *
    //* * *
    //* * * *
    //* * * * *
    //* * * *
    //* * *
    //* *
    //*
    private static void pattern3(int number) {
        /*for (int row = 1; row <= 2 * number - 1; row++) {
            if (row <= number) {
                for (int col = 1; col <= row; col++) {
                    System.out.print("* ");
                }
            }
            else {
                for(int col=number;col>=row-number+1;col--){
                    System.out.print("* ");
                }
            }
            System.out.println(" ");
        }*/
        //optimal formula : 2*number-row

        for(int row=0;row<2*number;row++){
            int totalColumnsForRow=row>number?2*number-row:row;
            for(int col=0;col<totalColumnsForRow;col++){
                System.out.print("* ");
            }
            System.out.println(" ");
        }
    }

    //columns are decreasing according to row
    //row = 1, column = 5
    //row = 2, column = 4
    private static void pattern2(int number) {
        for (int row = 1; row <= number; row++) {
            for (int col = number; col >= row; col--) {
                System.out.print("* ");
            }
            /*one more logic
            for(int col= 1; col<=number-row+1;col++){
                System.out.print("* ");
            }*/
            System.out.println(" ");
        }
    }

    private static void pattern1(int number) {
        for(int row=1;row<=number;row++){
            for(int col=1;col<=row;col++){
                System.out.print("* ");
            }
            System.out.println(" ");
        }
    }
}

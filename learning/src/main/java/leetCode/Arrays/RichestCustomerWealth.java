package leetCode.Arrays;

import java.util.Arrays;
import java.util.stream.IntStream;
/*Solving patter :
 when it is multi dimentinal array...just loop for rows and columns....
 row length = number of columns
{
{2,8,7}, number of clumns = that particuar row length
{7,1},
{1,9,5}
}*/


public class RichestCustomerWealth {
    public static void main(String[] args) {


        int[][] accounts = {{2,8,7},{7,1,3},{1,9,5}};
        System.out.println(" RichestCustomerWealth "+richestWealth(accounts));
    }

    private static int richestWealth(int[][] accounts) {
        int arr[]=new int[accounts.length];
        for (int row = 0; row < accounts.length;row++){
            int sum=0;
            for(int col=0; col<accounts[row].length;col++){
                sum=sum+accounts[row][col];
            }
          arr[row]=sum;
        }
        System.out.println("sum of arrays "+Arrays.toString(arr));
        return IntStream.of(arr).max().getAsInt();
    }
}
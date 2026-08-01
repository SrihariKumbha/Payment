package Scalar.arrays;
//Logic : here we need even number from l to r for q queries, so we have to create a prefix even array
//prefixEven[i] will store the count of even numbers from index 0 to i in the original array.
//For each query (l, r), the count of even numbers in the range can be found using:
//If l is 0, the count is simply prefixEven[r].
//If l is greater than 0, the count is prefixEven[r] - prefixEven[l - 1].
//This allows each query to be answered in O(1) time after an initial O(n) preprocessing step to create the prefix even array.
//Example : arr=[1,2,3,4,5,6]
//prefixEven=[0,1,1,2,2,3]
//query1 : l=1,r=4 => prefixEven[4]-prefixEven[0]=2-0=2 (even numbers are 2,4)
//query2 : l=0,r=5 => prefixEven[5]=3 (even numbers are 2,4,6)
//query3 : l=2,r=3 => prefixEven[3]-prefixEven[1]=2-1=1 (even number is 4)
//input
/*int[] arr = {1, 2, 3, 4, 5, 6};
int[][] queries = {
        {1, 4},
        {0, 5},
        {2, 3}
};*/


//O(Q+N) time complexity
//O(N) space complexity
public class findEvennumberFromforQueries {
    public static void main(String[] args) {
        int[] arr = {1, 2, 3, 4, 5, 6};
        int[][] queries = {
                {1, 4},
                {0, 5},
                {2, 3}
        };
        evenNumbersBetweenQueries(arr, queries);
    }

    private static void evenNumbersBetweenQueries(int[] arr, int[][] queries) {
        int[] prefixEven = new int[arr.length];
        prefixEven[0] = (arr[0] % 2 == 0) ? 1 : 0;
        for (int i = 1; i < arr.length; i++) {
            prefixEven[i] = prefixEven[i - 1] + ((arr[i] % 2 == 0) ? 1 : 0);
        }
        System.out.println("prefix even array is " + java.util.Arrays.toString(prefixEven));
        for(int i=0; i<queries.length;i++){
            int l=queries[i][0];
            int r=queries[i][1];
            if(l==0)
                System.out.println("even numbers between "+l+" and "+r+" is "+prefixEven[r]);
            else{
                System.out.println("even numbers between "+l+" and "+r+" is "+(prefixEven[r]-prefixEven[l-1]));
            }
    }
}}

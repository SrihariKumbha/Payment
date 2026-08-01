package Scalar.arrays;


// Queries : take array, start and end as inputs and find the sum between start and end index
//we have mutiple queries in same array, how


// Logic : you have an array, Create a prefix sum array such that each index contains the sum of all previous elements including itself.
// For each query, if start is 0, the sum is simply prefixSum[end].
// If start is greater than 0, the sum is prefixSum[end] - prefixSum[start - 1].
// This approach allows each query to be answered in O(1) time after an initial O(n) preprocessing step to create the prefix sum array.

/*example : arr=[1,2,3,4,5]
prefixSum=[1,3,6,10,15]
query1 : start=1,end=3 => prefixSum[3]-prefixSum[0]=10-1=9
query2 : start=0,end=4 => prefixSum[4]=15
query3 : start=2,end=4 => prefixSum[4]-prefixSum[1]=15-3=12*/


//input

/*int[] arr = {1, 2, 3, 4, 5};
int[][] queries = {
        {1, 3},
        {0, 4},
        {2, 4}
};*/



//Note : whenever you are asked to find sum between two indices in an array and there are multiple queries, use prefix sum array to optimize the solution.
public class Queries {
    public static void main(String[] args) {
        int[] arr = {1, 2, 3, 4, 5};
        int[][] queries = {
                {1, 3},
                {0, 4},
                {2, 4}
    };
        sumBetweenQueries(arr, queries);
}

    private static void sumBetweenQueries(int[] arr, int[][] queries) {
        int[] prefixSum=new int[arr.length];
        prefixSum[0]=arr[0];
        for(int i=1;i<arr.length;i++){
            prefixSum[i]=prefixSum[i-1]+arr[i];
        }
        System.out.println("prefix sum array is "+ java.util.Arrays.toString(prefixSum));
        for(int i=0; i<queries.length;i++){
            int start=queries[i][0];
            int end=queries[i][1];
            if(start==0)
                System.out.println("sum between "+start+" and "+end+" is "+prefixSum[end]);

            
            else{
                System.out.println("sum between "+start+" and "+end+" is "+(prefixSum[end]-prefixSum[start-1]));
            }
    }}
    }

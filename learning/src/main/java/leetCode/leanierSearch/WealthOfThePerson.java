package leetCode.leanierSearch;

public class WealthOfThePerson {
    public static void main(String[] args) {

    int[][] arr = {{1, 2, 3}, {2, 3, 4}, {1, 2, 3}};
    wealthOfThePerson(arr);

}

    private static void wealthOfThePerson(int[][] arr) {
        int max=Integer.MIN_VALUE;
        for(int i=0;i<arr.length;i++){
            int[] welath=new int[arr.length];
            int sum=0;
            for(int j=0;j<i;i++){
                sum=arr[i][j];
            }
            if(sum>max){
                max=sum;
            }
        }


        }
    }


package leetCode.Arrays;

public class NumberofGoodPairs {
    public static void main(String[] args) {
        int[] arr={1,1,1,1,1};
        System.out.println(numberofGoodPairs(arr));
    }

    private static int numberofGoodPairs(int[] arr) {
        int count=0;
        for(int i=0;i<arr.length;i++){
            for(int j=i+1;j<arr.length;j++){
                if(arr[i]==arr[j]){
                    count++;
                }
            }
        }
        return count;
    }
}

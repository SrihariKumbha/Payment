package leetcode2026.array;

public class FindingMissingN {
    public static void main(String[] args) {
        int arr[]={1,2,3,5,6,7,8};
        System.out.println(findMissingNumber(arr));
    }

    private static int findMissingNumber(int[] arr) {
        int missingNumber=arr[0];
        for(int i=0;i<arr.length;i++){
            if(arr[i]==missingNumber)  missingNumber++;
            else return missingNumber;
        }
        return missingNumber;
    }
}

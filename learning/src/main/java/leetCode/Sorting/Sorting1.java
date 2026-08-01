package leetCode.Sorting;

public class Sorting1 {
    public static void main(String[] args) {
        int[] arr={1,5,2,4,7};
        System.out.println(sorting1(arr));
    }

    private static int[] sorting1(int[] arr) {
        int[] targetArray = new int[arr.length];
        for(int i=0;i< arr.length-1;i++){
            if(arr[i]>arr[i+1]){
                swap1(arr[i],arr[i+1]);
            }
        }
        return targetArray;
    }

    private static void swap1(int i, int i1) {

    }
}

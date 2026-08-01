package leetCode.binarySearch;

import java.util.Arrays;

public class InfiniteArray {
    public static void main(String[] args) {
        int[] arr={1,2,3,5,6,78,90,0,5,5,5,5,5,5,5,5,5,5,5,5,5,5,5,5,5,5,5,5,5,0,5,5,5,5,5,5,5,5,0,5,5,5,5,5,5,5,5};
        int target=78;
        System.out.println(ans(arr,target));
    }

    private static int ans(int[] arr, int target) {
        Arrays.sort(arr);
        int start=0;
        int end=1;
        while (target>arr[end]){
            int temp=end+1;
            end=end+(end-start+1)*2;
            start=temp;
            if(end>arr.length)
                break;
        }
        return binarySearch(arr,target,start,end);

    }


    private static int binarySearch(int[] arr, int target, int start, int end) {
        int ans=-1;
        while (start <= end) {
            int mid = start + (end - start) / 2;
            if (target < arr[mid]) {
                end = mid - 1;
            } else if (target > arr[mid]) {
                start = mid + 1;
            } else
                return mid;
        }
        return ans;
    }
}

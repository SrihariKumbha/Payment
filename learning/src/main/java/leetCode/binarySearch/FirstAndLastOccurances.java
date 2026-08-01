package leetCode.binarySearch;

import java.util.Arrays;

//In Binary search...concentrate.start and end need to be updated...that's all
public class FirstAndLastOccurances {
    public static void main(String[] args) {
        int[] arr={1,2,4,5,6,6,6,6,6,6,7};
        int target=6;
        System.out.println(Arrays.toString(method1(arr,target)));
    }

    private static int[] method1(int[] arr, int target) {
        int[] ans={-1,-1};
        ans[0]=binarySearch(arr,target,true);
        ans[1]=binarySearch(arr,target,false);
        return ans;
    }

    private static int binarySearch(int[] arr, int target, boolean isStart) {
        Arrays.sort(arr);
        int start = 0;
        int end = arr.length - 1;
        int ans = -1;
        while (start <= end) {
            int mid = start + (end - start) / 2;
            if (target < arr[mid]) {
                end = mid - 1;
            } else if (target > arr[mid]) {
                start = mid + 1;
            } else {
                ans = mid;
                System.out.println("mid value "+mid);
                if (isStart) {
                    end = mid - 1;
                } else
                    start = mid + 1;

            }
        }
        return ans;
    }
}

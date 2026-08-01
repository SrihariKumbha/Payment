package leetCode.binarySearch;

import java.util.Arrays;

public class SmalletLetterGreaterThanTarget {
    public static void main(String [] args){
        char[] arr={'c','f','g'};
        char taget='f';
        System.out.println(smallestLetterGreaterThanTarget(arr,taget));
    }

    private static int smallestLetterGreaterThanTarget(char[] arr, char taget) {
        Arrays.sort(arr);
        int start=0;
        int end=arr.length-1;
        while(start<=end){
            int mid=start+(end-start)/2;
            if(taget>arr[mid]){
                start=mid+1;
            } else if (taget<arr[mid]) {
                end=mid-1;

            }
        }
        return arr[start % arr.length]; //in this case start will bacome array length,
        // since that target is greater than end...start will go till end
    }
}

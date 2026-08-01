package leetcode2026.array;

import java.util.Arrays;

public class Secondlargest {
    public static void main(String[] args) {
        int[] arr={-1,1,3,8,2,18,4,2,199,200};
        int  secondLarges = findSecondLarges(arr);
        System.out.println(secondLarges);
    }

    private static int findSecondLarges(int[] arr) {
        int max=arr[0];
        int secondLargest=arr[0];
        for(int i=0;i<arr.length;i++){
            if(arr[i]>max){
                max=arr[i];
            }
            else {
                secondLargest=arr[i];
            }

        }
        return secondLargest;
    }
}

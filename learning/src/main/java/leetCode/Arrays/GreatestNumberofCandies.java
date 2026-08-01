package leetCode.Arrays;

import java.util.Arrays;

public class GreatestNumberofCandies {


    public static void main(String[] args) {
        int [] candies={1,3,4,5,11,6,0,10};
        int extrasCandies=5;
        /*String[] finalResult=greatestNumberofCandies(candies,extrasCandies);*/
        boolean[] greatestNumberofCandiesArray=greatestNumberofCandies2(candies,extrasCandies);
        System.out.println(Arrays.toString(greatestNumberofCandiesArray));

    }

    static boolean[] greatestNumberofCandies2(int arr[], int n) {
        int max = Arrays.stream(arr).max().getAsInt();
        boolean[] result = new boolean[arr.length];
        for (int i = 0; i < arr.length; i++) {
            result[i] = arr[i] + n >= max;
        }
        return result;
    }


    private static String[] greatestNumberofCandies(int[] a, int extrasCandies) {
        String[] result=new String[a.length];
        int l=largetNumber(a);
        for(int i=0;i<a.length;i++){
            if(a[i]+extrasCandies>=l)
                result[i]= "true";
            else
                result[i]="false";


        }
        return result;
    }

    private static int largetNumber(int[] a) {
        int largestNumber = a[0];
        for(int i=1;i<a.length;i++){
            if(a[i]>largestNumber){
                largestNumber=a[i];
            }
        }
        System.out.println("largest number : "+largestNumber+" array "+Arrays.toString(a));
        return largestNumber;
    }

}

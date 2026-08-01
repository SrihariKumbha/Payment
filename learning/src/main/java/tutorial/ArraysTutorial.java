package tutorial;

public class ArraysTutorial {
    public static void main(String[] args) {
        int[] a={110000,2,100,5,6,100000000};
        int maxNum=max(a,0,5);
        System.out.println(maxNum);
    }

    private static int max(int[] arr,int start, int end) {
        int max=arr[start];
        int index=0;
       /* for(int i=start;i<=end;i++){
            if(arr[i]>max){
                max=arr[i];
            }
        }*/
        for (int a : arr) {
            if (index > start && index <= end) {
                if (a > max) {
                    max = a;
                }
            }
            index++;
        }
        return max;
    }
}

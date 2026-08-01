import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SwapWork {

    public static void main(String[] args) {
        int[] a={1,2,3,5,6,77};
        List l=reverse(a);
        reverseUsingSwap(a);
        System.out.println("final list "+ Arrays.toString(a));
        System.out.println("reverse list using creating new list approch"+ l);
        System.out.println("reverse list using Swap"+ l);

    }
    public static void reverseUsingSwap(int[] a){
        int start=0;
        int end=a.length-1;
        while(start<end){
            Swap(a,start,end);
            start++;
            end--;
        }

    }
    public static void Swap(int[] a, int start, int end){
            int temp=a[start];
            a[start]=a[end];
            a[end]=temp;

    }
    //using creating new list approch
    public static List reverse(int[] a){
        List l=new ArrayList<>();
        for(int i=0;i<a.length;i++){
            l.add(a[a.length-i-1] );

        }
        return l;
    }
}

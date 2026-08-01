package leetCode.Arrays;

import java.util.Arrays;
import java.util.HashSet;
//s0 = don't create new array
//s1 = loop with all the elements
//s2 = if the number is already there then don't add
//s3 = finally get the length of the array and return

public class RemoveDuplicates {
    public static void main(String[] args) {
        int[] a={1,1,1,1,2,3};
        System.out.println(removeduplicates(a));
        System.out.println(removeduplicatesStreams(a));
        System.out.println(removeduplicateslogic3(a));
    }

    private static int removeduplicateslogic3(int[] a) {
        HashSet k = new HashSet();
        int index = 0;
        for (int i : a) {
            if (!k.contains(a[i])) {
                k.add(i);
                a[index++]=i; //just updating a, index value start from 0, just updating array without duplicates
            }
        }
        /*System.out.println(Arrays.toString(a));*/
        return index;
    }

    private static int removeduplicatesStreams(int[] a) {
        return Arrays.stream(a).distinct().toArray().length;
    }

    //think perspective
    // first element is already unique , so no need to bother
    // we have to add and make the count if at all of  both are mactching

    private static int removeduplicates(int[] a) {
        int i = 0;
        for (int j = 1; j < a.length; j++) {
            if (a[i] != a[j]) {
                i++;
                a[i] = a[j];
            }
        }
        return i + 1;

    }
}

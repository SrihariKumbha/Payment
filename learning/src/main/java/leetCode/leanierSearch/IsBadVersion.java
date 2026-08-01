package leetCode.leanierSearch;


//here we have to update start only...

public class IsBadVersion {
    public static void main(String[] args) {
        int n = 5;
        int bad = 4;
        System.out.println(isBadVersion(n, bad));
    }

    public static int isBadVersion(int n, int bad) {
        int start = 0;
        int end = n;
        while (start <= end) {
            int mid = start + (end - start) / 2;
            if (bad > mid) {
                end = mid;

            } else if (bad < mid) {
                start = mid + 1;
            }

        }
        return start;


    }

}

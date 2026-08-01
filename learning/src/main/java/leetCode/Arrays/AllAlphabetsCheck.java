package leetCode.Arrays;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class AllAlphabetsCheck {
    public static void main(String[] args) {
        String a="abcdefghijklmnopqrstuvwxyz";
        System.out.println(allAlphabetsCheck2(a));
    }

    private static boolean allAlphabetsCheck(String a) {
        if(a.length()<26){
            return false;
        }
        Set<Character> result=new HashSet<>();
        for(char ch:a.toCharArray()){
            if(ch>='a' && ch<='z'){
                result.add(ch);

            }
        }
        System.out.println("result :: "+result);
        return result.size()==26;
    }


    public static boolean allAlphabetsCheck2(String input) {
        if (input.length() < 26) return false;

        boolean[] seen = new boolean[26];

        for (char ch : input.toCharArray()) {
            System.out.println(ch-'a');
            if (ch >= 'a' && ch <= 'z') {
                seen[ch - 'a'] = true;
            } else if (ch >= 'A' && ch <= 'Z') {
                seen[ch - 'A'] = true;
            }
        }
        System.out.println(Arrays.toString(seen));

        for (boolean b : seen) {
            if (!b) return false;
        }

        return true;
    }

}

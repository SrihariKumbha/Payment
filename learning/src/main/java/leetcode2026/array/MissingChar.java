package leetcode2026.array;

public class MissingChar {

    public static void main(String[] args) {
        String a="abcdf";
        missingChar(a);
    }

    private static void missingChar(String a) {
      for(int i=0;i<a.length()-1;i++) {
          if(a.charAt(i+1)-a.charAt(i)>1){
              System.out.println((char)(a.charAt(i)+1));
          }
      }

    }
}
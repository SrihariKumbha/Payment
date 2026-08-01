package leetCode.Arrays;

import tutorial.ArraysTutorial;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SpiralMatrixII {

    public static void main(String[] args) {
        int[][] n = {{1, 2, 3}, {4, 5, 6}, {7, 8, 9}};
        System.out.println(spiralMatrixII(n));
    }

    private static List spiralMatrixII(int[][] n) {
        List<Integer> result = new ArrayList<>();
        int top = 0;
        int bottom = n.length - 1; //2
        int left = 0;
        int right = n[0].length - 1; //2 first row
        while (top <= bottom && left <= right) {
            for (int i = left; i <= right; i++) {
                result.add(n[top][i]);
            }
            top++;

            //wherever u r incrementing/decrementing, from there u r contunuing
            //now top got incresed so u are using top as a starting point to next loop
            //see below, here u incresed top and u r starting from top in next lop
            //same loginc for all loops
            //limit part is ok what about array part like you have to pick left/right/etc for this go with direction part
            //top->right-> bottom->left

            //bonus tip
            //if you are updating value(top,bottom,left,right) mean u have to loop trough that in upcoming loop


            for (int i = top; i <= bottom; i++) {
                result.add(n[i][right]);
            }
            right--;
            if (top <= bottom) {
                //2,2 and 2,1
                for (int i = right; i >= left; i--) {
                    result.add(n[bottom][i]);
                }
                bottom--;
            }
            if (left <= right) {
                for (int i = bottom; i >= top; i--) {
                    result.add(n[i][left]);
                }
                left++;
            }
        }
        return result;
    }

}

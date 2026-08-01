package leetCode.Arrays;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class NestedToFlatArray {
    public static void main(String[] args) {
        int[][] arr = {{1, 3, 5}, {1, 2}, {5, 6}};

        // Option 1: Using List (more flexible for variable sizes)
        List<Integer> flatList = nestedToFlatList(arr);
        System.out.println("Flat List: " + flatList);

        // Option 2: Using array (fixed size)
        int[] flatArray = nestedToFlatArray(arr);
        System.out.println("Flat Array: " + Arrays.toString(flatArray));
    }

    // Convert 2D array to flat List
    private static List<Integer> nestedToFlatList(int[][] arr) {
        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < arr.length; i++) {
            for (int j = 0; j < arr[i].length; j++) {
                result.add(arr[i][j]);
            }
        }
        return result;
    }

    // Convert 2D array to flat 1D array
    private static int[] nestedToFlatArray(int[][] arr) {
        // First, calculate total size
        int totalSize = 0;
        for (int[] row : arr) {
            totalSize += row.length;
        }

        // Create result array with correct size
        int[] result = new int[totalSize];
        int index = 0;

        for (int[] row : arr) {
            for (int value : row) {
                result[index++] = value;
            }
        }

        return result;
    }
}

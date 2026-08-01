package Scalar.arrays;

public class ElementsAtleast1elmt {
        public static void main(String[] args) {
            int[] arr = {1, 2, 3, 4, 4, 4};
            System.out.println(countElements(arr)); // Output: 3
        }

        private static int countElements(int[] arr) {
            int max = Integer.MIN_VALUE;
            int freq = 0;

            // Find max and its frequency
            for (int num : arr) {
                if (num > max) {
                    max = num;
                    freq = 1;
                } else if (num == max) {
                    freq++;
                }
            }

            // Total elements - frequency of max
            return arr.length - freq;
        }
    }

package vb;

public class branchlessSortDescending {

	public static void branchlessSortDescending(double[] arr, int[] intarr) {
        // Ensure the array has exactly four elements
        if (arr.length != 4) {
            throw new IllegalArgumentException("Array must contain exactly four elements.");
        }

        // Perform a series of comparisons and swaps
        swapIfSmaller(arr,intarr, 0, 1);
        swapIfSmaller(arr,intarr, 2, 3);
        swapIfSmaller(arr,intarr, 0, 2);
        swapIfSmaller(arr,intarr, 1, 3);
        swapIfSmaller(arr,intarr, 1, 2);
    }

    private static void swapIfSmaller(double[] arr, int[] intarr, int i, int j) {
        // Swap elements if arr[i] < arr[j]
        if (arr[i] < arr[j]) {
            double temp = arr[i];
            int tempint = intarr[i];
            arr[i] = arr[j];
            intarr[i] = intarr[j];
            arr[j] = temp;
            intarr[j] = tempint;
        }
    }
    
    /*
     * If the first index does not tie the second, it is the largest, else there is a tie which may be
     * two, three, or four way.
     */

    public static void main(String[] args) {
        double[] items = {.1, .2, .4, .15}; // Example array with four items
        int[] index = {0,1,2,3};
        branchlessSortDescending(items,index);
        System.out.println("Sorted array (descending): ");
        for (double item : items) {
            System.out.print(item + " ");
        }
        System.out.println();
        for (int ind : index) {
            System.out.print(ind + " ");
        }
    }
}
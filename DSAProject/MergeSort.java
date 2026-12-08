package com.example.DSAProject;

import java.time.LocalDate;

/**
 * Divide-and-Conquer Merge Sort (O(n log n)) for sorting Donation arrays
 * by Quantity (descending) or Expiry Date (ascending).
 *
 * @author MUHAMMAD RAYYAN
 */
public class MergeSort {

    public void sortByQuantityDesc(Donation[] donations) {
        if (donations == null || donations.length <= 1) {
            return;
        }
        mergeSort(donations, 0, donations.length - 1, true);
    }

    public void sortByExpiryAsc(Donation[] donations) {
        if (donations == null || donations.length <= 1) {
            return;
        }
        mergeSort(donations, 0, donations.length - 1, false);
    }

    private void mergeSort(Donation[] donations, int left, int right, boolean byQuantityDesc) {
        if (left < right) {
            int middle = (left + right) / 2;
            mergeSort(donations, left, middle, byQuantityDesc);
            mergeSort(donations, middle + 1, right, byQuantityDesc);
            merge(donations, left, middle, right, byQuantityDesc);
        }
    }

    private void merge(Donation[] donations, int left, int middle, int right, boolean byQuantityDesc) {
        int n1 = middle - left + 1;
        int n2 = right - middle;

        Donation[] leftArray = new Donation[n1];
        Donation[] rightArray = new Donation[n2];

        for (int i = 0; i < n1; i++) {
            leftArray[i] = donations[left + i];
        }
        for (int j = 0; j < n2; j++) {
            rightArray[j] = donations[middle + 1 + j];
        }

        int i = 0, j = 0, k = left;

        while (i < n1 && j < n2) {
            boolean takeLeft;
            if (byQuantityDesc) {
                takeLeft = leftArray[i].getQuantity() >= rightArray[j].getQuantity();
            } else {
                LocalDate d1 = LocalDate.parse(leftArray[i].getExpiryDate());
                LocalDate d2 = LocalDate.parse(rightArray[j].getExpiryDate());
                takeLeft = !d1.isAfter(d2);
            }

            if (takeLeft) {
                donations[k++] = leftArray[i++];
            } else {
                donations[k++] = rightArray[j++];
            }
        }

        while (i < n1) {
            donations[k++] = leftArray[i++];
        }
        while (j < n2) {
            donations[k++] = rightArray[j++];
        }
    }
}

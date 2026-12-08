package com.example.DSAProject;

import java.util.ArrayList;
import java.util.List;

/**
 * Linear Search utility (O(n)) for exact ID lookups and multi-field keyword
 * filtering across Donation arrays.
 *
 * @author MUHAMMAD RAYYAN
 */
public class LinearSearch {

    public Donation searchDonationById(Donation[] donations, String id) {
        for (Donation donation : donations) {
            if (donation != null && donation.getDonationID().equalsIgnoreCase(id)) {
                return donation;
            }
        }
        return null;
    }

    public List<Donation> searchDonationsByKeyword(Donation[] donations, String query) {
        List<Donation> matches = new ArrayList<>();
        String q = query == null ? "" : query.trim().toLowerCase();

        for (Donation d : donations) {
            if (d == null) continue;
            if (q.isEmpty()
                    || d.getDonationID().toLowerCase().contains(q)
                    || d.getFoodName().toLowerCase().contains(q)
                    || d.getCategory().toLowerCase().contains(q)
                    || d.getDonorName().toLowerCase().contains(q)
                    || d.getAssignedEmployee().toLowerCase().contains(q)) {
                matches.add(d);
            }
        }
        return matches;
    }
}

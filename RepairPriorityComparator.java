package com.library.repair;

import java.util.Comparator;

// Decides the order of repair requests in the PriorityQueue.
// PriorityQueue removes the "smallest" element first, so we compare r2 with r1
// to get the highest priority and severity at the front of the queue.
public class RepairPriorityComparator implements Comparator<RepairRequest> {

    @Override
    public int compare(RepairRequest r1, RepairRequest r2) {
        // 1. Compare priority level (URGENT > HIGH > MEDIUM > LOW)
        int p1 = getPriorityScore(r1.getPriority());
        int p2 = getPriorityScore(r2.getPriority());
        if (p1 != p2) {
            return Integer.compare(p2, p1);
        }

        // 2. If priority is same, compare damage severity (CRITICAL > SEVERE > MODERATE > MINOR)
        int s1 = getSeverityScore(r1.getSeverity());
        int s2 = getSeverityScore(r2.getSeverity());
        if (s1 != s2) {
            return Integer.compare(s2, s1);
        }

        // 3. If both are same, earlier request date goes first (FIFO)
        return r1.getRequestDate().compareTo(r2.getRequestDate());
    }

    private int getPriorityScore(String priority) {
        if ("URGENT".equals(priority)) return 4;
        if ("HIGH".equals(priority)) return 3;
        if ("MEDIUM".equals(priority)) return 2;
        return 1;
    }

    private int getSeverityScore(String severity) {
        if ("CRITICAL".equals(severity)) return 4;
        if ("SEVERE".equals(severity)) return 3;
        if ("MODERATE".equals(severity)) return 2;
        return 1;
    }
}

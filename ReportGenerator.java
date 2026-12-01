package com.library.repair;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Generates management reports using simple loops and collections
public class ReportGenerator {

    private RepairQueueManager manager;

    public ReportGenerator(RepairQueueManager manager) {
        this.manager = manager;
    }

    // Report 1: Total repair cost, average cost, and cost per damage category
    public void showRepairCostReport() {
        List<RepairRequest> requests = manager.getAllRequests();

        System.out.println("\n--- 1. Repair Cost Report ---");
        if (requests.isEmpty()) {
            System.out.println("No repair requests found.");
            return;
        }

        double totalCost = 0;
        HashMap<String, Double> categoryTotals = new HashMap<>();

        for (RepairRequest req : requests) {
            totalCost += req.getEstimatedCost();

            DamagedBook book = manager.getBook(req.getAccessionId());
            String category = (book != null) ? book.getDamageCategory() : "OTHER";

            double oldTotal = categoryTotals.getOrDefault(category, 0.0);
            categoryTotals.put(category, oldTotal + req.getEstimatedCost());
        }

        double averageCost = totalCost / requests.size();

        System.out.println("Total Requests       : " + requests.size());
        System.out.printf("Total Estimated Cost : Rs. %.2f\n", totalCost);
        System.out.printf("Average Repair Cost  : Rs. %.2f\n", averageCost);
        System.out.println("\nCost by Damage Category:");
        for (String category : categoryTotals.keySet()) {
            System.out.printf("  %-20s : Rs. %.2f\n", category, categoryTotals.get(category));
        }
    }

    // Report 2: Pending repairs (INSPECTION or REPAIR_APPROVED) sorted by priority
    public void showPendingRepairReport() {
        List<RepairRequest> allRequests = manager.getAllRequests();
        List<RepairRequest> pending = new ArrayList<>();

        for (RepairRequest req : allRequests) {
            if ("INSPECTION".equals(req.getStatus()) || "REPAIR_APPROVED".equals(req.getStatus())) {
                pending.add(req);
            }
        }

        System.out.println("\n--- 2. Pending Repair Report (Sorted by Priority) ---");
        if (pending.isEmpty()) {
            System.out.println("No pending repairs.");
            return;
        }

        // Reuse the same comparator used by PriorityQueue
        pending.sort(new RepairPriorityComparator());

        int rank = 1;
        for (RepairRequest req : pending) {
            DamagedBook book = manager.getBook(req.getAccessionId());
            String title = (book != null) ? book.getTitle() : "Unknown";
            System.out.printf("%d. [Req #%d] %s (%s) | Priority: %s | Severity: %s | Status: %s | Cost: Rs. %.2f\n",
                    rank++, req.getRequestId(), req.getAccessionId(), title,
                    req.getPriority(), req.getSeverity(), req.getStatus(), req.getEstimatedCost());
        }
    }

    // Report 3: Books damaged multiple times (flagged for replacement if >= 2)
    public void showFrequentlyDamagedReport() {
        List<RepairRequest> requests = manager.getAllRequests();

        System.out.println("\n--- 3. Frequently Damaged Books Report ---");
        if (requests.isEmpty()) {
            System.out.println("No repair history available.");
            return;
        }

        HashMap<String, Integer> countMap = new HashMap<>();
        for (RepairRequest req : requests) {
            String bookId = req.getAccessionId();
            countMap.put(bookId, countMap.getOrDefault(bookId, 0) + 1);
        }

        // Convert map entries to a list so we can sort by count (highest first)
        List<Map.Entry<String, Integer>> list = new ArrayList<>(countMap.entrySet());
        Collections.sort(list, new Comparator<Map.Entry<String, Integer>>() {
            @Override
            public int compare(Map.Entry<String, Integer> a, Map.Entry<String, Integer> b) {
                return b.getValue().compareTo(a.getValue());
            }
        });

        for (Map.Entry<String, Integer> entry : list) {
            String bookId = entry.getKey();
            int count = entry.getValue();
            DamagedBook book = manager.getBook(bookId);
            String title = (book != null) ? book.getTitle() : "Unknown";
            String flag = (count >= 2) ? " [REPLACEMENT NEEDED]" : "";

            System.out.println(bookId + " | " + title + " | Times Damaged: " + count + flag);
        }
    }

    // Report 4: Completed repairs (RETURNED_TO_SHELF)
    public void showCompletedWorkReport() {
        List<RepairRequest> allRequests = manager.getAllRequests();
        List<RepairRequest> completed = new ArrayList<>();

        double totalCost = 0;
        for (RepairRequest req : allRequests) {
            if ("RETURNED_TO_SHELF".equals(req.getStatus())) {
                completed.add(req);
                totalCost += req.getEstimatedCost();
            }
        }

        System.out.println("\n--- 4. Completed Repairs Report ---");
        if (completed.isEmpty()) {
            System.out.println("No completed repairs yet.");
            return;
        }

        System.out.printf("Completed Jobs: %d | Total Repair Value: Rs. %.2f\n", completed.size(), totalCost);
        for (RepairRequest req : completed) {
            DamagedBook book = manager.getBook(req.getAccessionId());
            String title = (book != null) ? book.getTitle() : "Unknown";
            String date = (req.getCompletionDate() != null) ? req.getCompletionDate().toString() : "N/A";
            System.out.printf("Req #%d | %s (%s) | Cost: Rs. %.2f | Completed: %s\n",
                    req.getRequestId(), req.getAccessionId(), title, req.getEstimatedCost(), date);
        }
    }
}

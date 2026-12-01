package com.library.repair;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.PriorityQueue;

// Manages damaged books, the priority repair queue, and repair workflow stages
public class RepairQueueManager {

    private DatabaseHelper db;
    private HashMap<String, DamagedBook> bookMap;
    private PriorityQueue<RepairRequest> repairQueue;

    public RepairQueueManager(DatabaseHelper db) {
        this.db = db;
        this.bookMap = new HashMap<>();
        this.repairQueue = new PriorityQueue<>(new RepairPriorityComparator());
        loadDataFromDatabase();
    }

    // Load saved books into HashMap and approved requests into PriorityQueue on startup
    public void loadDataFromDatabase() {
        bookMap.clear();
        repairQueue.clear();

        List<DamagedBook> books = db.getAllBooks();
        for (DamagedBook book : books) {
            bookMap.put(book.getAccessionId(), book);
        }

        List<RepairRequest> approved = db.getRequestsByStatus("REPAIR_APPROVED");
        for (RepairRequest req : approved) {
            repairQueue.add(req);
        }

        System.out.println("Loaded " + bookMap.size() + " books and "
                + repairQueue.size() + " queued repairs from database.");
    }

    // Stage 1: Report a damaged book and create a request with INSPECTION status
    public boolean reportDamagedBook(DamagedBook book, String severity, String priority, double cost) {
        if (!db.bookExists(book.getAccessionId())) {
            boolean saved = db.saveBook(book);
            if (!saved) {
                System.out.println("Failed to save book details.");
                return false;
            }
            bookMap.put(book.getAccessionId(), book);
        }

        RepairRequest req = new RepairRequest(
                book.getAccessionId(), severity, priority, cost,
                "INSPECTION", LocalDate.now()
        );

        int id = db.saveRequest(req);
        if (id > 0) {
            System.out.println("Repair Request #" + id + " created (Status: INSPECTION).");
            return true;
        }
        return false;
    }

    // Stage 2: Approve an INSPECTION request and put it into the PriorityQueue
    public boolean approveRepair(int requestId) {
        RepairRequest req = db.findRequestById(requestId);
        if (req == null) {
            System.out.println("Request #" + requestId + " not found.");
            return false;
        }

        if (!"INSPECTION".equals(req.getStatus())) {
            System.out.println("Only INSPECTION requests can be approved. Current status: " + req.getStatus());
            return false;
        }

        if (db.updateRequestStatus(requestId, "REPAIR_APPROVED", null)) {
            req.setStatus("REPAIR_APPROVED");
            repairQueue.add(req);
            System.out.println("Request #" + requestId + " approved and added to priority queue.");
            return true;
        }
        return false;
    }

    // Stage 3: Take the highest priority book out of the queue and start repair
    public RepairRequest startNextRepair() {
        if (repairQueue.isEmpty()) {
            System.out.println("Queue is empty. No approved repairs waiting.");
            return null;
        }

        // poll() removes and returns the most urgent request
        RepairRequest next = repairQueue.poll();

        if (db.updateRequestStatus(next.getRequestId(), "UNDER_REPAIR", null)) {
            next.setStatus("UNDER_REPAIR");
            System.out.println("Dispatched Request #" + next.getRequestId()
                    + " (" + next.getAccessionId() + ") -> Status: UNDER_REPAIR.");
            return next;
        } else {
            // Put it back in queue if database update failed
            repairQueue.add(next);
            return null;
        }
    }

    // Stage 4: Mark an UNDER_REPAIR request as finished
    public boolean completeRepair(int requestId) {
        RepairRequest req = db.findRequestById(requestId);
        if (req == null) {
            System.out.println("Request #" + requestId + " not found.");
            return false;
        }

        if (!"UNDER_REPAIR".equals(req.getStatus())) {
            System.out.println("Only UNDER_REPAIR requests can be completed. Current status: " + req.getStatus());
            return false;
        }

        LocalDate today = LocalDate.now();
        if (db.updateRequestStatus(requestId, "RETURNED_TO_SHELF", today)) {
            System.out.println("Request #" + requestId + " completed on " + today + " (Status: RETURNED_TO_SHELF).");
            return true;
        }
        return false;
    }

    // Fast lookup from HashMap, with database fallback
    public DamagedBook getBook(String accessionId) {
        if (bookMap.containsKey(accessionId)) {
            return bookMap.get(accessionId);
        }
        DamagedBook book = db.findBookById(accessionId);
        if (book != null) {
            bookMap.put(accessionId, book);
        }
        return book;
    }

    public List<DamagedBook> getAllBooks() {
        return new ArrayList<>(bookMap.values());
    }

    public List<RepairRequest> getAllRequests() {
        return db.getAllRequests();
    }

    // Return a copy of the queue so viewing does not remove items from the real queue
    public PriorityQueue<RepairRequest> getQueueCopy() {
        return new PriorityQueue<>(repairQueue);
    }
}

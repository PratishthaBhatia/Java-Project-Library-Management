package com.library.repair;

import java.time.LocalDate;

// Stores details of a damaged library book
public class DamagedBook {

    private String accessionId;
    private String title;
    private String author;
    private String damageCategory;
    private String damageDescription;
    private LocalDate reportedDate;

    public DamagedBook(String accessionId, String title, String author,
                       String damageCategory, String damageDescription, LocalDate reportedDate) {
        this.accessionId = accessionId;
        this.title = title;
        this.author = author;
        this.damageCategory = damageCategory;
        this.damageDescription = damageDescription;
        this.reportedDate = reportedDate;
    }

    public String getAccessionId() {
        return accessionId;
    }

    public void setAccessionId(String accessionId) {
        this.accessionId = accessionId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getDamageCategory() {
        return damageCategory;
    }

    public void setDamageCategory(String damageCategory) {
        this.damageCategory = damageCategory;
    }

    public String getDamageDescription() {
        return damageDescription;
    }

    public void setDamageDescription(String damageDescription) {
        this.damageDescription = damageDescription;
    }

    public LocalDate getReportedDate() {
        return reportedDate;
    }

    public void setReportedDate(LocalDate reportedDate) {
        this.reportedDate = reportedDate;
    }

    @Override
    public String toString() {
        return "[" + accessionId + "] " + title + " by " + author
                + " | Damage: " + damageCategory + " | Reported: " + reportedDate;
    }
}

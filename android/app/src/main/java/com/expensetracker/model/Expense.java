package com.expensetracker.model;

/**
 * Expense POJO — matches the MySQL `expenses` table schema.
 */
public class Expense {

    private int id;
    private int userId;
    private String title;
    private double amount;
    private String category;
    private String date;   // "YYYY-MM-DD"
    private String note;

    // ── Constructors ──────────────────────────────────────────

    public Expense() {}

    public Expense(int id, int userId, String title, double amount,
                   String category, String date, String note) {
        this.id       = id;
        this.userId   = userId;
        this.title    = title;
        this.amount   = amount;
        this.category = category;
        this.date     = date;
        this.note     = note;
    }

    // ── Getters & Setters ─────────────────────────────────────

    public int getId()                   { return id; }
    public void setId(int id)            { this.id = id; }

    public int getUserId()               { return userId; }
    public void setUserId(int userId)    { this.userId = userId; }

    public String getTitle()             { return title; }
    public void setTitle(String title)   { this.title = title; }

    public double getAmount()            { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getCategory()              { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDate()              { return date; }
    public void setDate(String date)     { this.date = date; }

    public String getNote()              { return note; }
    public void setNote(String note)     { this.note = note; }

    @Override
    public String toString() {
        return "Expense{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", amount=" + amount +
                ", category='" + category + '\'' +
                ", date='" + date + '\'' +
                '}';
    }
}

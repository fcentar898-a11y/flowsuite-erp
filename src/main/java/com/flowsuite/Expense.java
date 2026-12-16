package com.flowsuite;

import javax.persistence.*;

@Entity
public class Expense {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String category;
    private Double amount;
    private String expenseDate;

    public Expense() {}
    public Expense(String title, String category, Double amount, String expenseDate) {
        this.title = title; this.category = category; this.amount = amount; this.expenseDate = expenseDate;
    }
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public Double getAmount() { return amount; }
    public String getExpenseDate() { return expenseDate; }
}

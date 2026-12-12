package com.example.finance;

import java.util.ArrayList;
import java.util.List;

public class User {
    private String name;
    private String id;
    private final List<Transaction> transactions = new ArrayList<>();

    public User(){
        this.name = "";
        GenID IDgenerator = new GenID();
        this.id = IDgenerator.generateID();
    }

    public User(String name){
        this.name = name;
        GenID IDgenerator = new GenID();
        this.id = IDgenerator.generateID();
    }

    public void setName(String name){
        this.name = name;
    }

    public String getName(){
        return this.name;
    }

    public String getID(){
        return this.id;
    }

    public List<Transaction> getTransactions(){
        return this.transactions;
    }

    public void addTransaction(Transaction transaction){
        transactions.add(transaction);
    }

    // Total spent
    public float getTotalSpent() {
        float total = 0;
        for (Transaction t : transactions) {
            total += t.getValue();
        }
        return total;
    }

    // Total per category
    public float getTotalSpent(Category category) {
        float total = 0;
        for (Transaction t : transactions) {
            if (t.getCategory().getName().equals(category.getName())) {
                total += t.getValue();
            }
        }
        return total;
    }
}

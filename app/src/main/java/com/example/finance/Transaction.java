package com.example.finance;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
    private float value;
    private String description;
    private Category category;
    private LocalDateTime date;
    private long transactionID;

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Valor, Categoria
    public Transaction(float value, Category category){
        this(value, null, category, LocalDateTime.now());
    }

    // Valor, Descrição, Categoria
    public Transaction(float value, String description, Category category){
        this(value, description, category, LocalDateTime.now());
    }

    // Valor, Categoria, Data e Hora
    public Transaction(float value, Category category, LocalDateTime date){
        this(value, null, category, date);
    }

    // Valor, Descrição, Categoria, Data e Hora
    public Transaction(float value, String description, Category category, LocalDateTime date){
        if (value <= 0) {
            throw new IllegalArgumentException("O valor deve ser maior que zero.");
        }

        if (category == null) {
            throw new IllegalArgumentException("A categoria é obrigatória.");
        }

        this.value = value;
        this.category = category;
        this.description = description;
        this.date = date;
    }

    public Transaction(long transactionID, float value, String description, Category category, LocalDateTime date){
        this(value, description, category, date);
        this.transactionID = transactionID;
    }

    public float getValue() { return value; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public LocalDateTime getDateTime() { return date; }
    public long getTransactionID() {return transactionID; }

    @Override
    public String toString() {
        String desc = (description == null || description.isBlank()) ? "" : " - " + description;
        return String.format("[%s] R$ %.2f -> %s%s",
                date.format(FORMAT), value, category.getName(), desc);
    }
}
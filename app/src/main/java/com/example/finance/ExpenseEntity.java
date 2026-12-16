package com.example.finance;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Linha da tabela "expenses". É só o formato de armazenamento:
 * as regras de negócio continuam na classe Transaction.
 */
@Entity(tableName = "expenses")
public class ExpenseEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    // Valor em centavos (evita erro de arredondamento do float)
    public long valueCents;

    @Nullable
    public String description;

    // Só o nome da categoria ("Food", "Transport"...)
    @NonNull
    public String categoryName;

    // Data e hora em milissegundos desde 1970 (epoch)
    public long dateTimeMillis;

    public ExpenseEntity(long valueCents,
                         @Nullable String description,
                         @NonNull String categoryName,
                         long dateTimeMillis) {
        this.valueCents = valueCents;
        this.description = description;
        this.categoryName = categoryName;
        this.dateTimeMillis = dateTimeMillis;
    }
}
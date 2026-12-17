package com.example.finance;

import android.content.Context;

import androidx.lifecycle.LiveData;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Ponte entre o banco (ExpenseEntity) e o seu backend (Transaction).
 * Transaction, Category etc. continuam sem nenhuma dependência do Android/Room.
 */
public class ExpenseRepository {

    // O Room não aceita escrita na thread principal, então gravamos em uma thread própria
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    private final ExpenseDao dao;

    public ExpenseRepository(Context context) {
        this.dao = AppDatabase.getInstance(context).expenseDao();
    }

    public LiveData<List<ExpenseEntity>> observeAll() {
        return dao.observeAll();
    }

    // Será usado pela futura tela de cadastro
    public void add(Transaction transaction) {
        EXECUTOR.execute(() -> dao.insert(toEntity(transaction)));
    }

    // ---------- Conversões ----------

    public static ExpenseEntity toEntity(Transaction t) {
        long cents = Math.round(t.getValue() * 100f);
        long millis = t.getDateTime().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        ExpenseEntity entity = new ExpenseEntity(cents, t.getDescription(), t.getCategory().getName(), millis);
        entity.id = t.getTransactionID();  // 0 → o Room gera o ID; diferente de 0 → identifica o registro existente
        return entity;
    }

    public static Transaction toTransaction(ExpenseEntity e) {
        LocalDateTime dateTime = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(e.dateTimeMillis), ZoneId.systemDefault());
        return new Transaction(
                e.id,                                  // ← agora o ID vem junto
                e.valueCents / 100f,
                e.description,
                CategoryFactory.fromName(e.categoryName),
                dateTime);
    }

    public static List<Transaction> toTransactions(List<ExpenseEntity> entities) {
        List<Transaction> result = new ArrayList<>();
        if (entities != null) {
            for (ExpenseEntity e : entities) {
                result.add(toTransaction(e));
            }
        }
        return result;
    }

    // ---------- TEMPORÁRIO ----------
    // Remover quando adicionar a tela de inserção de gastos
    public void seedSampleDataIfEmpty() {
        EXECUTOR.execute(() -> {
            if (dao.count() > 0) {
                return;
            }
            Category food = new Food();
            Category transport = new Transport();
            LocalDateTime now = LocalDateTime.now();

            List<ExpenseEntity> samples = new ArrayList<>();
            samples.add(toEntity(new Transaction(25.50f, food)));
            samples.add(toEntity(new Transaction(48.90f, "Gasolina", transport, now.minusHours(3))));
            samples.add(toEntity(new Transaction(120.00f, "Supermercado", food, now.minusHours(20))));
            samples.add(toEntity(new Transaction(9.80f, "Volta da faculdade", transport, now.minusHours(30))));
            samples.add(toEntity(new Transaction(300.00f, "Compra do mês passado", food, now.minusMonths(1))));
            dao.insertAll(samples);
        });
    }
}
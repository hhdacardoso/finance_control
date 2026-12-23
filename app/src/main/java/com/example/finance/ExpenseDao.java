package com.example.finance;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ExpenseDao {

    @Insert
    void insert(ExpenseEntity expense);

    @Insert
    void insertAll(List<ExpenseEntity> expenses);

    // LiveData: a tela é avisada sozinha sempre que a tabela mudar.
    // Já vem do mais recente para o mais antigo.
    @Query("SELECT * FROM expenses ORDER BY dateTimeMillis DESC")
    LiveData<List<ExpenseEntity>> observeAll();

    @Query("SELECT COUNT(*) FROM expenses")
    int count();

    @Query("DELETE FROM expenses WHERE id = :id")
    void deleteById(long id);
}

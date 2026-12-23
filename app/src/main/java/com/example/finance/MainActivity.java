package com.example.finance;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.text.NumberFormat;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final NumberFormat CURRENCY =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    private ExpenseAdapter adapter;
    private PieChart pieChart;
    private TextView tvMonthTotal;

    // true enquanto o modo de edição (botões "-") está ligado
    private boolean editMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Margem de 16dp somada ao espaço das barras do sistema
        View root = findViewById(R.id.main);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left + pad, bars.top + pad, bars.right + pad, bars.bottom + pad);
            return windowInsets;
        });

        pieChart = findViewById(R.id.pieChart);
        tvMonthTotal = findViewById(R.id.tvMonthTotal);
        RecyclerView rvExpenses = findViewById(R.id.rvExpenses);

        adapter = new ExpenseAdapter(new ArrayList<>());
        rvExpenses.setLayoutManager(new LinearLayoutManager(this));
        rvExpenses.setAdapter(adapter);
        setupPieChart();

        ExpenseRepository repository = new ExpenseRepository(this);

        // A tela é atualizada automaticamente sempre que o banco mudar
        repository.observeAll().observe(this, entities ->
                refreshScreen(ExpenseRepository.toTransactions(entities)));

        // Menu inferior: Novo Gasto
        findViewById(R.id.navNewExpense).setOnClickListener(v ->
                startActivity(new Intent(this, AddExpenseActivity.class)));

        // Excluir gasto (botão "-" do modo de edição), com confirmação
        adapter.setOnDeleteClickListener(transaction ->
                new AlertDialog.Builder(this)
                        .setTitle("Excluir gasto?")
                        .setMessage("Esta ação não pode ser desfeita.")
                        .setNegativeButton("Cancelar", null)
                        .setPositiveButton("Excluir", (dialog, which) ->
                                repository.delete(transaction.getTransactionID()))
                        .show());

        // Menu inferior: Editar liga/desliga o modo de edição
        TextView tvEditLabel = findViewById(R.id.tvEditLabel);
        ImageView ivEditIcon = findViewById(R.id.ivEditIcon);
        findViewById(R.id.navEdit).setOnClickListener(v -> {
            editMode = !editMode;
            adapter.setEditMode(editMode);
            tvEditLabel.setText(editMode ? "Concluir" : "Editar");
            ivEditIcon.setImageResource(editMode ? R.drawable.ic_check : R.drawable.ic_edit);
        });
    }

    // Recalcula total, gráfico e lista a partir dos gastos do banco
    // (a lista já chega ordenada do mais recente para o mais antigo)
    private void refreshScreen(List<Transaction> allTransactions) {
        List<Transaction> monthTransactions = filterCurrentMonth(allTransactions);

        float monthTotal = 0;
        for (Transaction t : monthTransactions) {
            monthTotal += t.getValue();
        }
        tvMonthTotal.setText(CURRENCY.format(monthTotal));

        updatePieChart(monthTransactions);
        adapter.setItems(allTransactions);
    }

    private List<Transaction> filterCurrentMonth(List<Transaction> all) {
        YearMonth current = YearMonth.now();
        List<Transaction> result = new ArrayList<>();
        for (Transaction t : all) {
            if (YearMonth.from(t.getDateTime()).equals(current)) {
                result.add(t);
            }
        }
        return result;
    }

    private void setupPieChart() {
        pieChart.getDescription().setEnabled(false);
        pieChart.getLegend().setEnabled(false);
        pieChart.setDrawEntryLabels(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleRadius(45f);
        pieChart.setHoleColor(Color.TRANSPARENT);
        pieChart.setNoDataText("Sem gastos neste mês");
        pieChart.setTouchEnabled(false);
    }

    private void updatePieChart(List<Transaction> monthTransactions) {
        Map<String, Float> totalsByCategory = new LinkedHashMap<>();
        for (Transaction t : monthTransactions) {
            String name = t.getCategory().getName();
            float current = totalsByCategory.containsKey(name) ? totalsByCategory.get(name) : 0f;
            totalsByCategory.put(name, current + t.getValue());
        }

        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Float> e : totalsByCategory.entrySet()) {
            entries.add(new PieEntry(e.getValue(), e.getKey()));
        }

        if (entries.isEmpty()) {
            pieChart.clear();
            return;
        }

        PieDataSet dataSet = new PieDataSet(entries, "Gastos por categoria");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setDrawValues(false);

        pieChart.setData(new PieData(dataSet));
        pieChart.invalidate();
    }
}
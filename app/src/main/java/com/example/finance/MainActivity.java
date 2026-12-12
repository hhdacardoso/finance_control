package com.example.finance; // AJUSTE para o package do seu projeto

import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import android.view.View;

import androidx.activity.EdgeToEdge;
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
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final NumberFormat CURRENCY =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    private User user;
    private ExpenseAdapter adapter;
    private PieChart pieChart;
    private TextView tvMonthTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Ajusta a tela para não ficar embaixo da barra de status/navegação.
        // O root do activity_main.xml tem o id "main".
        View root = findViewById(R.id.main);
        int pad = (int) (16 * getResources().getDisplayMetrics().density); // 16dp em pixels

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left + pad, bars.top + pad, bars.right + pad, bars.bottom + pad);
            return windowInsets;
        });

        pieChart = findViewById(R.id.pieChart);
        tvMonthTotal = findViewById(R.id.tvMonthTotal);
        RecyclerView rvExpenses = findViewById(R.id.rvExpenses);

        // Dados de exemplo (por enquanto os gastos ficam só em memória)
        user = createSampleUser();

        adapter = new ExpenseAdapter(sortedByNewest(user.getTransactions()));
        rvExpenses.setLayoutManager(new LinearLayoutManager(this));
        rvExpenses.setAdapter(adapter);

        setupPieChart();
        refreshScreen();
    }

    // Recalcula total, gráfico e lista. Chame de novo sempre que os gastos mudarem.
    private void refreshScreen() {
        List<Transaction> monthTransactions = filterCurrentMonth(user.getTransactions());

        float monthTotal = 0;
        for (Transaction t : monthTransactions) {
            monthTotal += t.getValue();
        }
        tvMonthTotal.setText(CURRENCY.format(monthTotal));

        updatePieChart(monthTransactions);
        adapter.setItems(sortedByNewest(user.getTransactions()));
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

    private List<Transaction> sortedByNewest(List<Transaction> all) {
        List<Transaction> copy = new ArrayList<>(all);
        copy.sort(Comparator.comparing(Transaction::getDateTime).reversed());
        return copy;
    }

    private void setupPieChart() {
        pieChart.getDescription().setEnabled(false);
        pieChart.getLegend().setEnabled(false);
        pieChart.setDrawEntryLabels(false);   // o gráfico é pequeno, sem rótulos nas fatias
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleRadius(45f);
        pieChart.setHoleColor(Color.TRANSPARENT);
        pieChart.setNoDataText("Sem gastos neste mês");
        pieChart.setTouchEnabled(false);
    }

    private void updatePieChart(List<Transaction> monthTransactions) {
        // Soma por categoria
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

    // Dados de teste: remova quando o cadastro de gastos estiver pronto
    private User createSampleUser() {
        User u = new User();
        u.setName("Maria");

        Category food = new Food();
        Category transport = new Transport();
        LocalDateTime now = LocalDateTime.now();

        u.addTransaction(new Transaction(25.50f, food));
        u.addTransaction(new Transaction(48.90f, "Gasolina", transport, now.minusHours(3)));
        u.addTransaction(new Transaction(120.00f, "Supermercado", food, now.minusHours(20)));
        u.addTransaction(new Transaction(9.80f, "Volta da faculdade", transport, now.minusHours(30)));
        // Mês passado: aparece na lista, mas não entra no total nem no gráfico
        u.addTransaction(new Transaction(300.00f, "Compra do mês passado", food, now.minusMonths(1)));
        return u;
    }
}
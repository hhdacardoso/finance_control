package com.example.finance; // AJUSTE para o package do seu projeto

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.os.LocaleList;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AddExpenseActivity extends AppCompatActivity {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private EditText etValue;
    private EditText etTitle;
    private Spinner spCategory;
    private RadioButton rbCustom;
    private LinearLayout layoutCustomDate;
    private TextView tvDatePick;
    private TextView tvTimePick;

    // Data/hora escolhida em "Inserir data" (começa em agora, sem segundos)
    private LocalDateTime selectedDateTime = LocalDateTime.now().withSecond(0).withNano(0);

    private ExpenseRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_expense);

        // Margem de 16dp somada ao espaço das barras do sistema e do teclado
        View root = findViewById(R.id.addRoot);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left + pad, bars.top + pad, bars.right + pad, bars.bottom + pad);
            return windowInsets;
        });

        repository = new ExpenseRepository(this);

        etValue = findViewById(R.id.etValue);
        etTitle = findViewById(R.id.etTitle);
        spCategory = findViewById(R.id.spCategory);
        rbCustom = findViewById(R.id.rbCustom);
        layoutCustomDate = findViewById(R.id.layoutCustomDate);
        tvDatePick = findViewById(R.id.tvDatePick);
        tvTimePick = findViewById(R.id.tvTimePick);

        // Máscara de reais no campo de valor (vírgula nos centavos)
        etValue.addTextChangedListener(new CurrencyTextWatcher(etValue));

        setupCategorySpinner();
        setupDateTimeSelection();

        // Sugere ao teclado usar o português no título
        // (só tem efeito se o português estiver ativo nas configurações do teclado)
        etTitle.setImeHintLocales(new LocaleList(Locale.forLanguageTag("pt-BR")));

        // Botão de voltar: fecha esta tela e retorna à tela inicial
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnSave).setOnClickListener(v -> saveExpense());
    }

    private void setupCategorySpinner() {
        List<String> options = new ArrayList<>();
        options.add("Selecione");  // posição 0 = nenhuma categoria escolhida
        options.addAll(CategoryFactory.getAvailableNames());

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);
    }

    private void setupDateTimeSelection() {
        RadioGroup rgDateTime = findViewById(R.id.rgDateTime);
        rgDateTime.setOnCheckedChangeListener((group, checkedId) ->
                layoutCustomDate.setVisibility(
                        checkedId == R.id.rbCustom ? View.VISIBLE : View.GONE));

        updateDateTimeTexts();

        tvDatePick.setOnClickListener(v -> new DatePickerDialog(
                this,
                (view, year, month, day) -> {
                    // DatePicker usa meses de 0 a 11
                    selectedDateTime = LocalDateTime.of(
                            LocalDate.of(year, month + 1, day), selectedDateTime.toLocalTime());
                    updateDateTimeTexts();
                },
                selectedDateTime.getYear(),
                selectedDateTime.getMonthValue() - 1,
                selectedDateTime.getDayOfMonth()
        ).show());

        tvTimePick.setOnClickListener(v -> new TimePickerDialog(
                this,
                (view, hour, minute) -> {
                    selectedDateTime = LocalDateTime.of(
                            selectedDateTime.toLocalDate(), LocalTime.of(hour, minute));
                    updateDateTimeTexts();
                },
                selectedDateTime.getHour(),
                selectedDateTime.getMinute(),
                true  // formato 24h
        ).show());
    }

    private void updateDateTimeTexts() {
        tvDatePick.setText(selectedDateTime.format(DATE_FORMAT));
        tvTimePick.setText(selectedDateTime.format(TIME_FORMAT));
    }

    private void saveExpense() {
        // 1. Valor (obrigatório): o campo tem máscara em reais, então lemos os centavos
        long cents = CurrencyTextWatcher.parseCents(etValue.getText().toString());
        if (cents <= 0) {
            etValue.setError("Informe um valor maior que zero");
            etValue.requestFocus();
            return;
        }
        float value = cents / 100f;

        // 2. Categoria (obrigatória)
        if (spCategory.getSelectedItemPosition() <= 0) {
            Toast.makeText(this, "Selecione uma categoria", Toast.LENGTH_SHORT).show();
            return;
        }
        Category category = CategoryFactory.fromName((String) spCategory.getSelectedItem());

        // 3. Título (opcional): é guardado como a descrição da Transaction
        String title = etTitle.getText().toString().trim();
        String description = title.isEmpty() ? null : title;

        // 4. Data e hora
        LocalDateTime dateTime = rbCustom.isChecked() ? selectedDateTime : LocalDateTime.now();

        // 5. Salva. A tela principal se atualiza sozinha (LiveData)
        repository.add(new Transaction(value, description, category, dateTime));
        Toast.makeText(this, "Gasto salvo", Toast.LENGTH_SHORT).show();
        finish();
    }
}
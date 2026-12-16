package com.example.finance; // AJUSTE para o package do seu projeto

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Máscara de valor em reais: o usuário digita só números e o campo mostra
 * sempre no formato brasileiro, com vírgula. Os dígitos entram pelos centavos:
 * 1 -> "R$ 0,01" | 12 -> "R$ 0,12" | 1234 -> "R$ 12,34" | 123456 -> "R$ 1.234,56"
 */
public class CurrencyTextWatcher implements TextWatcher {

    private static final int MAX_DIGITS = 9; // até R$ 9.999.999,99
    private static final DecimalFormat FORMAT =
            new DecimalFormat("#,##0.00", new DecimalFormatSymbols(Locale.forLanguageTag("pt-BR")));

    private final EditText editText;
    private boolean updating = false;

    public CurrencyTextWatcher(EditText editText) {
        this.editText = editText;
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) { }

    @Override
    public void afterTextChanged(Editable s) {
        if (updating) {
            return;
        }
        updating = true;

        String digits = s.toString().replaceAll("[^0-9]", "");
        if (digits.length() > MAX_DIGITS) {
            digits = digits.substring(0, MAX_DIGITS);
        }

        if (digits.isEmpty()) {
            s.clear();
        } else {
            long cents = Long.parseLong(digits);
            String formatted = "R$ " + FORMAT.format(BigDecimal.valueOf(cents, 2));
            s.replace(0, s.length(), formatted);
            editText.setSelection(s.length()); // usa o tamanho real do texto, nunca passa do limite
        }

        updating = false;
    }

    /** Converte o texto do campo (ex.: "R$ 1.234,56") em centavos (123456). Vazio = 0. */
    public static long parseCents(String text) {
        String digits = text.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            return 0;
        }
        if (digits.length() > MAX_DIGITS) {
            digits = digits.substring(0, MAX_DIGITS);
        }
        return Long.parseLong(digits);
    }
}
package com.example.finance; // AJUSTE para o package do seu projeto

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ViewHolder> {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final NumberFormat CURRENCY =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    private final List<Transaction> items = new ArrayList<>();

    public ExpenseAdapter(List<Transaction> initialItems) {
        items.addAll(initialItems);
    }

    // Use quando a lista de gastos mudar (ex.: após cadastrar um novo gasto)
    public void setItems(List<Transaction> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction t = items.get(position);

        // Nome: descrição, ou o nome da categoria quando a descrição estiver vazia
        String description = t.getDescription();
        boolean hasDescription = description != null && !description.trim().isEmpty();
        holder.tvName.setText(hasDescription ? description : t.getCategory().getName());

        holder.tvDateTime.setText(t.getDateTime().format(DATE_FORMAT));
        holder.tvValue.setText(CURRENCY.format(t.getValue()));
        holder.tvCategory.setText(t.getCategory().getName());
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvDateTime;
        final TextView tvValue;
        final TextView tvCategory;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvValue = itemView.findViewById(R.id.tvValue);
            tvCategory = itemView.findViewById(R.id.tvCategory);
        }
    }
}
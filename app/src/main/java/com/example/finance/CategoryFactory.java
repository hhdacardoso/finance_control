package com.example.finance; // AJUSTE para o package do seu projeto

import java.util.Arrays;
import java.util.List;

/**
 * Reconstrói o objeto Category a partir do nome salvo no banco
 * e informa quais categorias existem (usado no menu da tela de novo gasto).
 *
 * Ao criar uma nova categoria (classe que estende Category), adicione o nome
 * em getAvailableNames() e um "case" em fromName().
 */
public class CategoryFactory {

    public static List<String> getAvailableNames() {
        return Arrays.asList("Food", "Transport");
    }

    public static Category fromName(String name) {
        switch (name) {
            case "Food":
                return new Food();
            case "Transport":
                return new Transport();
            default:
                throw new IllegalArgumentException("Categoria desconhecida: " + name);
        }
    }
}
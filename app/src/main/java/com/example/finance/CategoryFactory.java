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
        return Arrays.asList("Alimentação", "Transporte", "Lazer", "Saúde", "Outros");
    }

    public static Category fromName(String name) {
        switch (name) {
            case "Alimentação":
                return new Food();
            case "Transporte":
                return new Transport();
            case "Lazer":
                return new Leisure();
            case "Saúde":
                return new Health();
            case "Outros":
                return new Others();
            default:
                throw new IllegalArgumentException("Categoria desconhecida: " + name);
        }
    }
}
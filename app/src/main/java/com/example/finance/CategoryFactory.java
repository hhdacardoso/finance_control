package com.example.finance;
/**
 * Reconstrói o objeto Category a partir do nome salvo no banco.
 * Ao criar uma nova categoria (classe que estende Category), adicione-a aqui.
 */
public class CategoryFactory {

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

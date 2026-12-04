package com.example.shopapp.data;

import java.util.ArrayList;
import java.util.List;

import com.example.shopapp.model.Product;

public class ProductRepository {

    private static ProductRepository instance;

    private final List<Product> products = new ArrayList<>();
    private long nextId = 1;

    private ProductRepository() {
        add("Laptop", 2999, "Laptopy", true);
        add("Mysz", 49, "Akcesoria", false);
        add("Klawiatura", 199, "Akcesoria", true);
        add("Monitor 27\"", 899, "Monitory", true);
    }

    public static ProductRepository getInstance() {
        if (instance == null) {
            instance = new ProductRepository();
        }
        return instance;
    }

    public List<Product> getAll() {
        return new ArrayList<>(products);
    }

    public Product getById(long id) {
        for (Product p : products) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    public Product add(String name, double price, String category, boolean available) {
        Product product = new Product(nextId++, name, price, category, available);
        products.add(product);
        return product;
    }

    public boolean remove(long id) {
        return products.removeIf(p -> p.getId() == id);
    }
}
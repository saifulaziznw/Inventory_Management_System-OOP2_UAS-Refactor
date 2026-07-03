package ism.strategy;

import ism.model.Product;
import java.util.List;
import java.util.stream.Collectors;

public class SearchByNameStrategy implements SearchStrategy {
    @Override
    public List<Product> search(String query, List<Product> products) {
        if (query == null || query.isEmpty()) return products;
        String lower = query.trim().toLowerCase();
        return products.stream()
            .filter(p -> p.getItemName().toLowerCase().contains(lower))
            .collect(Collectors.toList());
    }
}

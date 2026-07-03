package ism.strategy;

import ism.model.Product;
import java.util.List;
import java.util.stream.Collectors;

public class SearchByIdStrategy implements SearchStrategy {
    @Override
    public List<Product> search(String query, List<Product> products) {
        if (query == null || query.isEmpty()) return products;
        return products.stream()
            .filter(p -> p.getItemId().equalsIgnoreCase(query.trim()))
            .collect(Collectors.toList());
    }
}

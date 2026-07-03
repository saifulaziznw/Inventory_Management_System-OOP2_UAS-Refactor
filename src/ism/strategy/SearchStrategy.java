package ism.strategy;

import ism.model.Product;
import java.util.List;

public interface SearchStrategy {
    List<Product> search(String query, List<Product> products);
}

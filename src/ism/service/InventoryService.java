package ism.service;

import ism.dao.ProductDAO;
import ism.exception.ProductNotFoundException;
import ism.model.Product;
import ism.strategy.SearchByIdStrategy;
import ism.strategy.SearchStrategy;

import java.util.List;

public class InventoryService {

    private final ProductDAO productDAO;
    private SearchStrategy   strategy;

    public InventoryService(ProductDAO productDAO) {
        this.productDAO = productDAO;
        this.strategy   = new SearchByIdStrategy(); // default
    }

    public boolean addProduct(Product product) {
        return productDAO.save(product);
    }

    public List<Product> searchProduct(String query) {
        return strategy.search(query, productDAO.findAll());
    }

    public List<Product> getAllProducts() {
        return productDAO.findAll();
    }

    public Product getProductById(String itemId) {
        Product p = productDAO.findById(itemId);
        if (p == null) throw new ProductNotFoundException(itemId);
        return p;
    }

    public boolean updateStock(String itemId, int newQty) {
        if (productDAO.findById(itemId) == null) throw new ProductNotFoundException(itemId);
        return productDAO.updateStock(itemId, newQty);
    }

    public boolean updateProduct(Product product) {
        if (productDAO.findById(product.getItemId()) == null) throw new ProductNotFoundException(product.getItemId());
        return productDAO.update(product);
    }

    public boolean deleteProduct(String itemId) {
        if (productDAO.findById(itemId) == null) throw new ProductNotFoundException(itemId);
        return productDAO.delete(itemId);
    }

    /** Strategy Pattern — bisa diganti saat runtime */
    public void setSearchStrategy(SearchStrategy strategy) { this.strategy = strategy; }
}

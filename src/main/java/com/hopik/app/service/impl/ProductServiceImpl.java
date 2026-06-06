package com.hopik.app.service.impl;

import com.hopik.app.dao.ProductDAO;
import com.hopik.app.dao.impl.ProductDAOImpl;
import com.hopik.app.exception.AppException;
import com.hopik.app.model.Product;
import com.hopik.app.service.ProductService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Optional;

public class ProductServiceImpl implements ProductService {
    private static final Logger logger = LogManager.getLogger();
    private final ProductDAO productDAO = new ProductDAOImpl();

    @Override
    public List<Product> getAllProducts() throws AppException {
        return productDAO.findAll();
    }

    @Override
    public Optional<Product> getProductById(int id) throws AppException {
        return productDAO.findById(id);
    }

    @Override
    public boolean decreaseQuantity(int productId) throws AppException {
        Optional<Product> productOptional = productDAO.findById(productId);
        if (productOptional.isEmpty()) {
            return false;
        }

        Product product = productOptional.get();

        if (product.getQuantity() <= 0) {
            return false;
        }

        return productDAO.updateQuantity(productId, product.getQuantity() - 1);
    }

    @Override
    public void increaseQuantity(int productId, int amount) throws AppException {
        Optional<Product> productOptional = productDAO.findById(productId);
        if (productOptional.isEmpty()) {
            return;
        }
        Product product = productOptional.get();
        productDAO.updateQuantity(productId, product.getQuantity() + amount);
    }
}

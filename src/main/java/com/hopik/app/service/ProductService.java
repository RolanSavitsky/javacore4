package com.hopik.app.service;

import com.hopik.app.exception.AppException;
import com.hopik.app.model.Product;

import java.util.List;
import java.util.Optional;

public interface ProductService {
    List<Product> getAllProducts() throws AppException;
    Optional<Product> getProductById(int id) throws AppException;
    boolean decreaseQuantity(int productId) throws AppException;
    void increaseQuantity(int productId, int amount) throws AppException;
}

package com.hopik.app.dao;

import com.hopik.app.exception.AppException;
import com.hopik.app.model.Product;

import java.util.List;
import java.util.Optional;

public interface ProductDAO {
    List<Product> findAll() throws AppException;
    Optional<Product> findById(int id) throws AppException;
    boolean updateQuantity(int productId, int newQuantity) throws AppException;
}

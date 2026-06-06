package com.hopik.app.dao;

import com.hopik.app.exception.AppException;
import com.hopik.app.model.Product;

import java.util.List;
import java.util.Optional;

public interface MedicineDAO {
    Optional<Product> findById(int id) throws AppException;
    List<Product> findAll() throws AppException;
    void save(Product medicine) throws AppException;
    void update(Product medicine) throws AppException;
    void delete(int id) throws AppException;
}

package com.hopik.app.service;

import com.hopik.app.exception.AppException;
import com.hopik.app.model.Product;

import java.util.List;
import java.util.Optional;

public interface MedicineService {
    List<Product> getAllMedicines() throws AppException;
    Optional<Product> getMedicineById(int medicineId) throws AppException;
    void addMedicine(Product medicineToAdd) throws AppException;
    void updateMedicine(Product medicineToUpdate) throws AppException;
    void deleteMedicine(int medicineId) throws AppException;
}

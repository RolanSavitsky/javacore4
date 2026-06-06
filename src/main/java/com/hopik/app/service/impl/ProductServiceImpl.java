package com.hopik.app.service.impl;

import com.hopik.app.dao.ProductDAO;
import com.hopik.app.dao.impl.ProductDAOImpl;
import com.hopik.app.exception.AppException;
import com.hopik.app.model.Product;
import com.hopik.app.service.MedicineService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Optional;

public class MedicineServiceImpl implements MedicineService {
    private static final Logger logger = LogManager.getLogger();
    private final ProductDAO productDAO = new ProductDAOImpl();

    @Override
    public List<Product> getAllMedicines() throws AppException {
        return productDAO.findAll();
    }

    @Override
    public Optional<Product> getMedicineById(int medicineId) throws AppException {
        return productDAO.findById(medicineId);
    }

    @Override
    public void addMedicine(Product medicineToAdd) throws AppException {
        if (medicineToAdd.getName() == null || medicineToAdd.getName().isBlank()) {
            logger.warn("Cannot add medicine with empty name");
            return;
        }
        if (medicineToAdd.getPrice() < 0) {
            logger.warn("Cannot add medicine with negative price");
            return;
        }

        productDAO.save(medicineToAdd);
    }

    @Override
    public void updateMedicine(Product medicineToUpdate) throws AppException {
        if (medicineToUpdate.getName() == null || medicineToUpdate.getName().isBlank()) {
            logger.warn("Cannot update medicine with empty name");
            return;
        }

        productDAO.update(medicineToUpdate);
    }

    @Override
    public void deleteMedicine(int medicineId) throws AppException {
        productDAO.delete(medicineId);
    }
}

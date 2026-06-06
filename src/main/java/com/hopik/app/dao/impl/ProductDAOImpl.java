package com.hopik.app.dao.impl;

import com.hopik.app.dao.MedicineDAO;
import com.hopik.app.model.Product;
import com.hopik.app.exception.AppException;
import com.hopik.app.util.ConnectionPool;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MedicineDAOImpl implements MedicineDAO {
    private static final Logger logger = LogManager.getLogger(MedicineDAOImpl.class);

    private static final String SELECT_BY_ID =
            "SELECT id, name, price, stock " +
                    "FROM medicines WHERE id = ?";

    private static final String SELECT_ALL =
            "SELECT id, name, price, stock " +
                    "FROM medicines";

    private static final String INSERT =
            "INSERT INTO medicines (name, price, stock) " +
                    "VALUES (?, ?, ?)";

    private static final String UPDATE =
            "UPDATE medicines SET name=?, price=?, stock=? " +
                    "WHERE id=?";

    private static final String DELETE_BY_ID =
            "DELETE FROM medicines WHERE id=?";


    @Override
    public Optional<Product> findById(int medicineId) throws AppException {

        try (Connection connection = ConnectionPool.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID)) {

            statement.setInt(1, medicineId);

            try (ResultSet queryResult = statement.executeQuery()) {
                if (queryResult.next()) {
                    return Optional.of(buildMedicineFromRow(queryResult));
                }
            }

        } catch (SQLException e) {
            logger.error("Failed to find medicine by id: {}", medicineId, e);
            throw new AppException("Failed to find medicine by id", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Product> findAll() throws AppException {
        List<Product> medicineList = new ArrayList<>();

        try (Connection connection = ConnectionPool.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL);
             ResultSet queryResult = statement.executeQuery()) {

            while (queryResult.next()) {
                Product medicine = buildMedicineFromRow(queryResult);
                medicineList.add(medicine);
            }

        } catch (SQLException databaseError) {
            logger.error("Failed to load all medicines", databaseError);
            throw new AppException("Failed to load all medicines", databaseError);
        }

        return medicineList;
    }

    @Override
    public void save(Product medicine) throws AppException {
        try (Connection connection = ConnectionPool.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT)) {

            statement.setString(1, medicine.getName());
            statement.setDouble(2, medicine.getPrice());
            statement.setInt(3, medicine.getQuantity());

            statement.executeUpdate();

        } catch (SQLException e) {
            logger.error("Failed to save medicine: {}", medicine, e);
            throw new AppException("Failed to save medicine", e);
        }
    }

    @Override
    public void update(Product medicine) throws AppException {

        try (Connection connection = ConnectionPool.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE)) {

            statement.setString(1, medicine.getName());
            statement.setDouble(2, medicine.getPrice());
            statement.setInt(3, medicine.getQuantity());
            statement.setInt(4, medicine.getId());

            statement.executeUpdate();

        } catch (SQLException e) {
            logger.error("Failed to update medicine: {}", medicine, e);
            throw new AppException("Failed to update medicine", e);
        }
    }

    @Override
    public void delete(int medicineId) throws AppException {

        try (Connection connection = ConnectionPool.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_BY_ID)) {

            statement.setInt(1, medicineId);

            statement.executeUpdate();

        } catch (SQLException e) {
            logger.error("Failed to delete medicine with id: {}", medicineId, e);
            throw new AppException("Failed to delete medicine", e);
        }
    }

    private Product buildMedicineFromRow(ResultSet queryResult) throws SQLException {
        Product medicine = new Product();
        medicine.setId(queryResult.getInt("id"));
        medicine.setName(queryResult.getString("name"));
        medicine.setPrice(queryResult.getDouble("price"));
        medicine.setQuantity(queryResult.getInt("stock"));
        return medicine;
    }
}
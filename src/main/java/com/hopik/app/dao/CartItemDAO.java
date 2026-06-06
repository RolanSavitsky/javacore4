package com.hopik.app.dao;

import com.hopik.app.exception.AppException;
import com.hopik.app.model.CartItem;

import java.util.List;

public interface CartItemDAO {
    List<CartItem> findByUserId(int userId) throws AppException;
    void addOrUpdate(int userId, int productId) throws AppException;
    void decreaseOrRemove(int userId, int productId) throws AppException;
}

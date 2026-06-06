package com.hopik.app.service;

import com.hopik.app.exception.AppException;
import com.hopik.app.model.CartItem;

import java.util.List;

public interface CartService {
    List<CartItem> getCart(int userId) throws AppException;
    void addToCart(int userId, int productId) throws AppException;
    void removeFromCart(int userId, int productId) throws AppException;
}

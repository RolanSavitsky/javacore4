package com.hopik.app.controller;

import com.hopik.app.exception.AppException;
import com.hopik.app.model.CartItem;
import com.hopik.app.model.User;
import com.hopik.app.service.CartService;
import com.hopik.app.service.impl.CartServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {
    private final CartService cartService = new CartServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = (User) request.getSession().getAttribute("user");

        try {
            List<CartItem> items = cartService.getCart(user.getId());

            BigDecimal total = items.stream()
                    .map(CartItem::getTotalPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            request.setAttribute("cartItems", items);
            request.setAttribute("total", total);

        } catch (AppException e) {
            request.setAttribute("cartItems", Collections.emptyList());
            request.setAttribute("total", BigDecimal.ZERO);
        }
        request.getRequestDispatcher("/WEB-INF/jsp/cart.jsp").forward(request, response);
    }
}

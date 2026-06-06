package com.hopik.app.controller;

import com.hopik.app.exception.AppException;
import com.hopik.app.service.UserService;
import com.hopik.app.service.impl.UserServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private static final Logger logger = LogManager.getLogger(RegisterServlet.class);
    private final UserService userService = new UserServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("/WEB-INF/jsp/register.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String userName = request.getParameter("name");
        String userEmail = request.getParameter("email");
        String userPassword = request.getParameter("password");

        try {
            userService.register(userName, userEmail, userPassword);
            response.sendRedirect(request.getContextPath() + "/login");

        } catch (AppException e) {
            logger.warn("Registration error", e);
            request.setAttribute("errorMessage", "Server error, please try again");
            request.getRequestDispatcher("/WEB-INF/jsp/register.jsp")
                    .forward(request, response);
        }
    }
}

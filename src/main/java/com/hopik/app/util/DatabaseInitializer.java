package com.hopik.app.util;

import com.hopik.app.exception.AppException;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;

@WebListener
public class DatabaseInitializer implements ServletContextListener {
    private static final Logger logger = LogManager.getLogger();

    @Override
    public void contextInitialized(ServletContextEvent contextEvent) {
        logger.info("Application starting, initializing connection pool...");
        try {
            Connection testConnection = ConnectionPool.getInstance().getConnection();
            ConnectionPool.getInstance().releaseConnection(testConnection);
            logger.info("Database connection established successfully");
        } catch (AppException connectionError) {
            logger.error("Failed to connect to database", connectionError);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent contextEvent) {
        try {
            ConnectionPool.getInstance().destroyPool();
        } catch (AppException e) {
            logger.error("Error destroying pool", e);
        }
        logger.info("Application shutting down");
    }
}
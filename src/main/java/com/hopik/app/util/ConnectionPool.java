package com.hopik.app.util;

import com.hopik.app.exception.AppException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class ConnectionPool {
    private static final Logger logger = LogManager.getLogger();
    private static volatile ConnectionPool instance;
    private static final Lock instanceLock = new ReentrantLock();
    private final BlockingQueue<Connection> connectionQueue;

    private ConnectionPool() throws AppException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new AppException("MySQL driver not found", e);
        }

        Properties databaseProperties = loadProperties();

        int poolSize = Integer.parseInt(databaseProperties.getProperty("db.pool.size"));
        String databaseUrl = databaseProperties.getProperty("db.url");
        String databaseUser = databaseProperties.getProperty("db.user");
        String databasePassword = databaseProperties.getProperty("db.password");

        connectionQueue = new ArrayBlockingQueue<>(poolSize);

        for (int connectionIndex = 0; connectionIndex < poolSize; connectionIndex++) {
            try {
                Connection newConnection = DriverManager.getConnection(databaseUrl, databaseUser, databasePassword);
                connectionQueue.offer(newConnection);
            } catch (SQLException creationError) {
                logger.error("Failed to create connection #{}", connectionIndex, creationError);
            }
        }
        logger.info("ConnectionPool initialized. Pool size: {}", poolSize);
    }

    public static ConnectionPool getInstance() throws AppException {
        if (instance == null) {
            instanceLock.lock();
            try {
                if (instance == null) {
                    instance = new ConnectionPool();
                }
            } finally {
                instanceLock.unlock();
            }
        }
        return instance;
    }

    public Connection getConnection() throws AppException {
        try {
            return connectionQueue.take();
        } catch (InterruptedException interruptError) {
            logger.error("Interrupted while waiting for connection", interruptError);
            Thread.currentThread().interrupt();
            throw new AppException("Failed to get connection from pool", interruptError);
        }
    }

    public void releaseConnection(Connection connectionToRelease) {
        if (connectionToRelease != null) {
            connectionQueue.offer(connectionToRelease);
        }
    }

    public void destroyPool() {
        for (Connection connection : connectionQueue) {
            try {
                connection.close();
            } catch (SQLException e) {
                logger.error("Error closing connection", e);
            }
        }
        logger.info("ConnectionPool destroyed");
    }

    private Properties loadProperties() throws AppException {
        Properties databaseProperties = new Properties();
        try (InputStream propertiesFile = ConnectionPool.class
                .getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (propertiesFile == null) {
                throw new AppException("db.properties not found in resources");
            }
            databaseProperties.load(propertiesFile);
            return databaseProperties;
        } catch (IOException readError) {
            throw new AppException("Failed to load db.properties", readError);
        }
    }
}
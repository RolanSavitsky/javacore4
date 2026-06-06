package com.hopik.app.util;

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

    private static final Logger logger = LogManager.getLogger(ConnectionPool.class);

    private static volatile ConnectionPool instance;

    // Lock вместо synchronized
    private static final Lock lock = new ReentrantLock();

    private final BlockingQueue<Connection> pool;

    private static String url;
    private static String user;
    private static String password;
    private static int poolSize;

    private ConnectionPool() {
        loadProperties();
        pool = new ArrayBlockingQueue<>(poolSize);
        for (int i = 0; i < poolSize; i++) {
            try {
                Connection connection = DriverManager.getConnection(url, user, password);
                pool.offer(connection);
            } catch (SQLException e) {
                logger.error("Ошибка создания соединения с БД", e);
            }
        }
        logger.info("ConnectionPool создан. Размер пула: {}", poolSize);
    }

    public static ConnectionPool getInstance() {
        if (instance == null) {           // первая проверка — без блокировки
            lock.lock();                  // блокируем
            try {
                if (instance == null) {   // вторая проверка — внутри блокировки
                    instance = new ConnectionPool();
                }
            } finally {
                lock.unlock();            // ВСЕГДА снимаем блокировку
            }                             // finally гарантирует это даже при ошибке
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            return pool.take();
        } catch (InterruptedException e) {
            logger.error("Прерывание при получении соединения", e);
            Thread.currentThread().interrupt();
            throw new RuntimeException("Не удалось получить соединение из пула", e);
        }
    }

    public void releaseConnection(Connection connection) {
        if (connection != null) {
            pool.offer(connection);
        }
    }

    private void loadProperties() {
        Properties props = new Properties();
        try (InputStream input = ConnectionPool.class
                .getClassLoader()
                .getResourceAsStream("db.properties")) {
            props.load(input);
            url      = props.getProperty("db.url");
            user     = props.getProperty("db.user");
            password = props.getProperty("db.password");
            poolSize = Integer.parseInt(props.getProperty("db.pool.size"));
        } catch (IOException e) {
            logger.error("Не удалось загрузить db.properties", e);
            throw new RuntimeException(e);
        }
    }
}
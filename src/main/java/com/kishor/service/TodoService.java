package com.kishor.service;

import com.kishor.model.Todo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TodoService {
    private static final String JDBC_URL = "jdbc:h2:./data/todos;AUTO_SERVER=TRUE";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    private static TodoService instance;

    private TodoService() {
        initDatabase();
    }

    public static synchronized TodoService getInstance() {
        if (instance == null) {
            instance = new TodoService();
        }
        return instance;
    }

    private void initDatabase() {
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             Statement st = conn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS todos ("
                    + "id IDENTITY PRIMARY KEY,"
                    + "title VARCHAR(1000) NOT NULL,"
                    + "completed BOOLEAN DEFAULT FALSE,"
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                    + ")");
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database", e);
        }
    }

    public synchronized List<Todo> getAll() {
        List<Todo> list = new ArrayList<>();
        String sql = "SELECT id, title, completed, created_at FROM todos ORDER BY created_at DESC";
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Todo t = new Todo(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getBoolean("completed"),
                        rs.getTimestamp("created_at")
                );
                list.add(t);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public synchronized Todo add(String title) {
        String sql = "INSERT INTO todos(title, completed) VALUES (?, FALSE)";
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, title);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    return getById(id);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public synchronized Todo getById(long id) {
        String sql = "SELECT id, title, completed, created_at FROM todos WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Todo(
                            rs.getLong("id"),
                            rs.getString("title"),
                            rs.getBoolean("completed"),
                            rs.getTimestamp("created_at")
                    );
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public synchronized boolean update(long id, String title) {
        String sql = "UPDATE todos SET title = ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public synchronized boolean toggleComplete(long id) {
        String sql = "UPDATE todos SET completed = NOT completed WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public synchronized boolean delete(long id) {
        String sql = "DELETE FROM todos WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}

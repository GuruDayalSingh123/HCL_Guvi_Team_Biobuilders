package com.healthcare.dao;

import com.healthcare.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Shared JDBC code, so that each DAO only contains SQL and row mapping. */
public abstract class BaseDAO {

    /** Several statements that must all succeed or all fail. */
    @FunctionalInterface
    protected interface Work<T> {
        T run(Connection connection) throws SQLException;
    }

    protected <T> List<T> query(String sql, RowMapper<T> mapper, Object... values) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, values);
            try (ResultSet rows = statement.executeQuery()) {
                List<T> result = new ArrayList<>();
                while (rows.next()) {
                    result.add(mapper.map(rows));
                }
                return result;
            }
        }
    }

    /** Returns the first row, or null when there is none. */
    protected <T> T queryOne(String sql, RowMapper<T> mapper, Object... values) throws SQLException {
        List<T> result = query(sql, mapper, values);
        return result.isEmpty() ? null : result.get(0);
    }

    protected int count(String sql, Object... values) throws SQLException {
        return queryOne(sql, row -> row.getInt(1), values);
    }

    /** Runs INSERT, UPDATE or DELETE and returns the number of changed rows. */
    protected int update(String sql, Object... values) throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            return update(connection, sql, values);
        }
    }

    protected int update(Connection connection, String sql, Object... values) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, values);
            return statement.executeUpdate();
        }
    }

    /** Runs an INSERT and returns the new auto-increment id. */
    protected int insert(String sql, Object... values) throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            return insert(connection, sql, values);
        }
    }

    protected int insert(Connection connection, String sql, Object... values) throws SQLException {
        try (PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, values);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("The database did not return a new id.");
                }
                return keys.getInt(1);
            }
        }
    }

    protected <T> T inTransaction(Work<T> work) throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                T result = work.run(connection);
                connection.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private void bind(PreparedStatement statement, Object... values) throws SQLException {
        for (int i = 0; i < values.length; i++) {
            // Enums are stored by name. LocalDate and LocalTime are handled by the driver.
            Object value = values[i] instanceof Enum<?> ? ((Enum<?>) values[i]).name() : values[i];
            statement.setObject(i + 1, value);
        }
    }
}

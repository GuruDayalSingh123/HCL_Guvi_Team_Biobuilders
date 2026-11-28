package com.healthcare.dao;

import com.healthcare.model.Role;
import com.healthcare.model.User;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class UserDAO extends BaseDAO {
    private static final String SELECT =
            "SELECT user_id, username, full_name, email, phone, password_hash, role, is_active FROM users ";
    private static final String BY_USERNAME = SELECT + "WHERE username = ?";
    private static final String BY_ID = SELECT + "WHERE user_id = ?";
    private static final String ALL = SELECT + "ORDER BY role, full_name";
    private static final String USERNAME_COUNT = "SELECT COUNT(*) FROM users WHERE username = ?";
    private static final String EMAIL_COUNT =
            "SELECT COUNT(*) FROM users WHERE LOWER(email) = LOWER(?) AND user_id <> ?";
    private static final String INSERT =
            "INSERT INTO users (username, full_name, email, phone, password_hash, role) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE_CONTACT =
            "UPDATE users SET full_name = ?, email = ?, phone = ? WHERE user_id = ?";
    private static final String SET_ACTIVE = "UPDATE users SET is_active = ? WHERE user_id = ?";
    private static final String SET_PASSWORD = "UPDATE users SET password_hash = ? WHERE user_id = ?";
    private static final String DELETE = "DELETE FROM users WHERE user_id = ?";

    /** Fills the columns that every kind of user shares. Also used by DoctorDAO and PatientDAO. */
    static <T extends User> T fill(T user, ResultSet row) throws SQLException {
        user.setUserId(row.getInt("user_id"));
        user.setUsername(row.getString("username"));
        user.setFullName(row.getString("full_name"));
        user.setEmail(row.getString("email"));
        user.setPhone(row.getString("phone"));
        user.setPasswordHash(row.getString("password_hash"));
        user.setRole(Role.valueOf(row.getString("role")));
        user.setActive(row.getBoolean("is_active"));
        return user;
    }

    public User findByUsername(String username) throws SQLException {
        return queryOne(BY_USERNAME, row -> fill(new User(), row), username);
    }

    public User findById(int userId) throws SQLException {
        return queryOne(BY_ID, row -> fill(new User(), row), userId);
    }

    public List<User> findAll() throws SQLException {
        return query(ALL, row -> fill(new User(), row));
    }

    public boolean usernameExists(String username) throws SQLException {
        return count(USERNAME_COUNT, username) > 0;
    }

    /** Pass 0 as excludeUserId when checking for a brand new account. */
    public boolean emailExists(String email, int excludeUserId) throws SQLException {
        return count(EMAIL_COUNT, email, excludeUserId) > 0;
    }

    public int add(User user) throws SQLException {
        return inTransaction(connection -> add(connection, user));
    }

    int add(Connection connection, User user) throws SQLException {
        return insert(connection, INSERT, user.getUsername(), user.getFullName(), user.getEmail(),
                user.getPhone(), user.getPasswordHash(), user.getRole());
    }

    void updateContact(Connection connection, User user) throws SQLException {
        update(connection, UPDATE_CONTACT, user.getFullName(), user.getEmail(), user.getPhone(),
                user.getUserId());
    }

    public void setActive(int userId, boolean active) throws SQLException {
        update(SET_ACTIVE, active, userId);
    }

    public void setPassword(int userId, String passwordHash) throws SQLException {
        update(SET_PASSWORD, passwordHash, userId);
    }

    /** Doctor and patient rows are removed too (ON DELETE CASCADE). */
    public void delete(int userId) throws SQLException {
        update(DELETE, userId);
    }
}

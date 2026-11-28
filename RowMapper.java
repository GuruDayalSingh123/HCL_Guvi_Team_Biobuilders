package com.healthcare.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

/** Turns the current row of a ResultSet into a Java object. */
@FunctionalInterface
public interface RowMapper<T> {
    T map(ResultSet row) throws SQLException;
}

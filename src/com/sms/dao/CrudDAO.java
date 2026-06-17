package com.sms.dao;

import java.sql.SQLException;
import java.util.List;

public interface CrudDAO<T> {
    boolean add(T object) throws SQLException;
    boolean update(T object) throws SQLException;
    boolean delete(int id) throws SQLException;
    List<T> getAll() throws SQLException;
}

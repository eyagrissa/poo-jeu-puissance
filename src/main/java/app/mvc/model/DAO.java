package app.mvc.model;

import java.util.List;

public interface DAO<T> {
    List<T> findAll();   // Read
    void insert(T t);    // Create
    void update(T t);    // Update
}
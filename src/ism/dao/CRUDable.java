package ism.dao;

import java.util.List;

public interface CRUDable<T, ID> {
    boolean save(T entity);
    T       findById(ID id);
    List<T> findAll();
    boolean update(T entity);
    boolean delete(ID id);
}

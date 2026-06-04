package repository;

public interface GenericRepository<T> {
    void create(T entity) throws Exception;
    T read(String id) throws Exception;
    void update(T entity) throws Exception;
    void delete(String id) throws Exception;
}
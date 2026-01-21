package searchengine.services;

public interface CRUDIndexingSiteService <T>{

    void create();
    void getById(int id);
    void getAll();
    void update(Integer id, T item);
    void delete(Integer id);
    void siteCrawling();
}

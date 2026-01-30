package searchengine.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import searchengine.model.Page;
import searchengine.model.SiteModel;

import java.util.List;

@Repository
public interface PageRepository extends JpaRepository<Page, Integer> {

    void deleteBySite(SiteModel site);
    boolean existsByPath(String path);
    void deleteByPath(String Path);
}

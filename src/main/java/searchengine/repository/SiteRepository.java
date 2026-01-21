package searchengine.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import searchengine.dto.indexing.SiteDto;
import searchengine.model.SiteModel;

import java.util.Optional;

@Repository
public interface SiteRepository extends JpaRepository<SiteModel, Integer> {

    Optional<SiteModel> findByUrl(String url);
    void deleteByUrl(String url);
    SiteModel getByUrl(String url);
}

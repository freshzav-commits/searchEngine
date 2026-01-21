package searchengine.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import searchengine.config.Site;
import searchengine.repository.SiteRepository;


@Slf4j
@Service
public class SiteService implements CRUDIndexingSiteService<Site>{

    private final SiteRepository siteRepository;

    public SiteService(SiteRepository siteRepository) {
        this.siteRepository = siteRepository;
    }

    @Override
    public void create() {

    }

    @Override
    public void getById(int id) {

    }

    @Override
    public void getAll() {

    }

    @Override
    public void update(Integer id, Site item) {

    }

    @Override
    public void delete(Integer id) {

    }

    @Override
    public void siteCrawling() {

    }
}

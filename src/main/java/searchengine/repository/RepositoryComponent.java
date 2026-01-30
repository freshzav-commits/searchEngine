package searchengine.repository;

import jakarta.persistence.EntityManager;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Getter
@Component
public class RepositoryComponent {

    private final LemmaRepository lemmaRepository;
    private final IndexRepository indexRepository;
    private final PageRepository pageRepository;
    private final SiteRepository siteRepository;
    private final EntityManager entityManager;

    @Autowired
    public RepositoryComponent(LemmaRepository lemmaRepository, IndexRepository indexRepository,
                               PageRepository pageRepository, SiteRepository siteRepository, EntityManager entityManager) {
        this.lemmaRepository = lemmaRepository;
        this.indexRepository = indexRepository;
        this.pageRepository = pageRepository;
        this.siteRepository = siteRepository;
        this.entityManager = entityManager;
    }
}

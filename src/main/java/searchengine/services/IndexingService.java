package searchengine.services;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import searchengine.PageProcessingLemmas.ProcessingLemmas;
import searchengine.config.Site;
import searchengine.config.SitesList;
import searchengine.dto.indexing.SiteDto;
import searchengine.model.Page;
import searchengine.model.SiteModel;
import searchengine.model.Status;
import searchengine.repository.*;
import searchengine.siteСrawling.Node;
import searchengine.siteСrawling.ParsingSite;
import searchengine.siteСrawling.ThreadSite;
import searchengine.siteСrawling.VisitetCheck;
import searchengine.utils.CheckingTheCorrectSpelling;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.atomic.AtomicBoolean;


@Slf4j
@Service
@Setter
@Getter
public class IndexingService {

    private final SitesList sitesList;
    private final SiteRepository siteRepository;
    private final PageRepository pageRepository;
    private final LemmaRepository lemmaRepository;
    private final IndexRepository indexRepository;
    private final AtomicBoolean indexingInProgress = new AtomicBoolean(false);
    public static volatile boolean deactivation;
    public final RepositoryComponent repositoryComponent;
    public final ProcessingLemmas processingLemmas;



    public IndexingService(SitesList sitesList, RepositoryComponent repositoryComponent) {
        this.sitesList = sitesList;
        this.siteRepository = repositoryComponent.getSiteRepository();
        this.pageRepository = repositoryComponent.getPageRepository();
        this.lemmaRepository = repositoryComponent.getLemmaRepository();
        this.indexRepository = repositoryComponent.getIndexRepository();
        this.repositoryComponent = repositoryComponent;
        this.processingLemmas = new ProcessingLemmas(repositoryComponent);
        deactivation = false;


    }

    public void setIndexingInProgress(boolean inProgress) {
        indexingInProgress.set(inProgress);
    }

    public AtomicBoolean getIndexingInProgress() {
        return indexingInProgress;
    }

    public static boolean isDeactivation() {
        return deactivation;
    }

    public static void setDeactivation(boolean deactivation) {
        IndexingService.deactivation = deactivation;
    }

    public void delete(SiteModel siteModel) {
        try {
            Optional<SiteModel> existingSite = siteRepository.findById(siteModel.getId());
            if (existingSite.isPresent()) {
                siteRepository.delete(existingSite.get());
                log.info(LocalDateTime.now() + " Успешно удален сайт: " + existingSite.get().getId());
            } else {
                log.info(LocalDateTime.now() + " ОШИБКА: Сайт не найден для удаления. ID: " + siteModel.getId());
            }
        } catch (RuntimeException e) {
            log.info(LocalDateTime.now() + " ОШИБКА: " + e);
            System.out.println(e);
        }
    }

    public void deleteByUrl(String url) {
        try {
            Optional<SiteModel> existingSite = siteRepository.findByUrl(url);
            if (existingSite.isPresent()) {
                siteRepository.delete(existingSite.get());
                log.info(LocalDateTime.now() + " Успешно удален сайт: " + existingSite.get().getId());
            } else {
                log.info(LocalDateTime.now() + " ОШИБКА: Сайт не найден для удаления. URL: " + url);
            }
        } catch (RuntimeException e) {
            log.info(LocalDateTime.now() + " ОШИБКА: " + e);
            System.out.println(e);
        }
    }


    public void createNewSite(SiteModel siteModel){
        log.info("В БД - Добавляется запись сайта: " + siteModel.getUrl());
        siteRepository.save(siteModel);
    }

    public static SiteDto mapToDto(Site site){
        SiteDto siteDto = new SiteDto();
        siteDto.setName(site.getName());
        siteDto.setUrl(site.getUrl());
        siteDto.setDateTime(LocalDateTime.now());
        siteDto.setLastError(null);
        return siteDto;
    }

    public static Site mapToSite(SiteDto siteDto){
        Site site = new Site();
        site.setUrl(siteDto.getUrl());
        site.setName(siteDto.getName());
        return site;
    }

    public static SiteModel mapToSiteModel(SiteDto siteDto){
        /*
        Преобразовывает SiteDto в Модель БД SiteModel
         */
        SiteModel siteModel = new SiteModel();
        siteModel.setUrl(siteDto.getUrl());
        siteModel.setName(siteDto.getName());
        siteModel.setDateTime(siteDto.getDateTime());
        siteModel.setStatus(siteDto.getStatus());
        siteModel.setLastError(siteDto.getLastError());
        return siteModel;
    }

    public void crawlingSite() {
        indexingInProgress.set(true);
        List<Site> sites = sitesList.getSites();
        VisitetCheck visitetCheck = new VisitetCheck();
        ForkJoinPool pool = new ForkJoinPool(4); // Создаем пул потоков

        // Создаем задачи для каждого сайта
        List<ThreadSite> tasks = new ArrayList<>();

        sites.forEach(site -> {
            if (!deactivation) {
                try {
                    SiteDto siteDto = mapToDto(site);
                    SiteModel siteModel = mapToSiteModel(siteDto);
                    siteModel.setStatus(Status.INDEXING);
                    siteRepository.deleteByUrl(site.getUrl());
                    createNewSite(siteModel);

                    Node node = new Node(siteModel.getUrl());
                    node.setFirstUrl(siteModel.getUrl());
                    ThreadSite generator = new ThreadSite(node, repositoryComponent, site.getUrl(), visitetCheck.getVisited(), processingLemmas);
                    generator.fork();

                    tasks.add(generator);
                } catch (Exception e) {
                    log.info("Error при обработке сайта: " + site.getUrl());
                }
            } else {
                // Логика для обработки, когда deactivation включает
                SiteDto siteDto = mapToDto(site);
                SiteModel siteModel = mapToSiteModel(siteDto);
                siteModel.setStatus(Status.FAILED);
                try {
                    siteRepository.deleteByUrl(site.getUrl());
                    createNewSite(siteModel);
                } catch (Exception e) {
                    log.info("Error при попытке удалить/добавить сайт в БД");
                }
            }
        });

        // Ожидаем завершения всех задач
        tasks.forEach(ThreadSite::join);
        log.info("Завершено в Indexing");
    }

    public void crawlingPage(String urlPage) {
//        LemmasInProgress.set(true);
        VisitetCheck visitetCheck = new VisitetCheck();
        String baseUrl = CheckingTheCorrectSpelling.getBaseUrl(urlPage);
        String path = CheckingTheCorrectSpelling.getPath(urlPage);
        System.out.println(baseUrl);
        SiteModel siteModel = siteRepository.getByUrl(baseUrl);
        ParsingSite parsingSite = new ParsingSite(path, siteModel.getUrl());
        Page page = parsingSite.tryConnectTyPathSite(siteModel.getUrl(), path);
        page.setSite(siteModel);


        try {
            if (pageRepository.existsByPath(path)){
                pageRepository.deleteByPath(path);
            }
            pageRepository.save(page);

            Node node = new Node(urlPage);
            node.setFirstUrl(baseUrl);
            ThreadSite generator = new ThreadSite(node, repositoryComponent, baseUrl, visitetCheck.getVisited(), processingLemmas);
            generator.fork();
            generator.join();

        } catch (Exception e) {
            log.info("Ошибка при обработке страницы: " + urlPage + " - " + e.getMessage());

            try {
            } catch (Exception ex) {
                log.info("Ошибка при попытке удалить/добавить сайт в БД");
            }
        }
    }

}

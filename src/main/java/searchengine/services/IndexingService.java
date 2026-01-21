package searchengine.services;

import lombok.Getter;
import lombok.Setter;
import lombok.Synchronized;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.annotations.Synchronize;
import org.springframework.stereotype.Service;
import searchengine.config.Site;
import searchengine.config.SitesList;
import searchengine.dto.indexing.PageDto;
import searchengine.dto.indexing.SiteDto;
import searchengine.model.Page;
import searchengine.model.SiteModel;
import searchengine.model.Status;
import searchengine.repository.PageRepository;
import searchengine.repository.SiteRepository;
import searchengine.siteСrawling.Node;
import searchengine.siteСrawling.ThreadSite;
import searchengine.siteСrawling.ThreadSiteCrawling;
import searchengine.siteСrawling.VisitetCheck;

import java.sql.Time;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

@Slf4j
@Service
@Setter
@Getter
public class IndexingService {

    private final SitesList sitesList;
    private final SiteRepository siteRepository;
    private final PageRepository pageRepository;
    private final AtomicBoolean indexingInProgress = new AtomicBoolean(false);
    public static StringBuffer firstUrl;
    public static volatile boolean deactivation;



    public IndexingService(SitesList sitesList, SiteRepository siteRepository, PageRepository pageRepository) {
        this.sitesList = sitesList;
        this.siteRepository = siteRepository;
        this.pageRepository = pageRepository;
        deactivation = false;
    }

//    public void setIndexingInProgress(boolean inProgress) {
//        indexingInProgress.set(inProgress);
//    }

    public void setIndexingInProgress(boolean inProgress) {
        deactivation = inProgress;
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


//    public void crawlingSite(){
//        indexingInProgress.set(true);
//        List<Site>sites = sitesList.getSites();
//
//        sites.stream()
//                .forEach(site -> {
//                    SiteDto siteDto = mapToDto(site);
//                    SiteModel siteModel = mapToSiteModel(siteDto);
//                    try {
//                        siteRepository.deleteByUrl(site.getUrl());
//                        createNewSite(siteModel);
//
//                    }catch (Exception e){
//                        log.info("error 1");
//                    }
//                    firstUrl = site.getUrl();
//
//                    Node node = new Node(siteModel.getUrl());
//                    node.setFirstUrl(siteModel.getUrl());
//                    ForkJoinPool pool = new ForkJoinPool(1);
//                    ThreadSiteCrawling generator = new ThreadSiteCrawling(node, siteRepository, pageRepository);
//                    pool.invoke(generator);
//                    System.out.println("Завершено в Indexing");
////                    siteModel.setStatus(Status.INDEXED);
////                    siteModel.setDateTime(LocalDateTime.now());
////                    siteRepository.save(siteModel);
//                });
//
//
//    }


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
                    ThreadSite generator = new ThreadSite(node, pageRepository, siteRepository, site.getUrl(), visitetCheck.getVisited());
                    generator.fork(); // Запускаем задачу (fork)

                    tasks.add(generator); // Добавляем в список задач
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

        System.out.println("Завершено в Indexing");
    }


}

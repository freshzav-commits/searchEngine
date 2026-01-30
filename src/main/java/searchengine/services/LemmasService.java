//package searchengine.services;
//
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import searchengine.PageProcessingLemmas.SearchLemmasOnThePage;
//import searchengine.model.Page;
//import searchengine.model.SiteModel;
//import searchengine.repository.IndexRepository;
//import searchengine.repository.LemmaRepository;
//import searchengine.repository.PageRepository;
//import searchengine.repository.SiteRepository;
//import searchengine.siteСrawling.Node;
//import searchengine.siteСrawling.ParsingSite;
//import searchengine.siteСrawling.VisitetCheck;
//import searchengine.utils.CheckingTheCorrectSpelling;
//
//import java.util.concurrent.atomic.AtomicBoolean;
//
//@Slf4j
//@Service
//public class LemmasService {
//
//    private final SiteRepository siteRepository;
//    private final PageRepository pageRepository;
//    private final LemmaRepository lemmaRepository;
//    private final IndexRepository indexRepository;
//    private final AtomicBoolean LemmasInProgress = new AtomicBoolean(false);
//    public static volatile boolean deactivationIndexing;
//
//    public LemmasService(SiteRepository siteRepository, PageRepository pageRepository,
//                         LemmaRepository lemmaRepository, IndexRepository indexRepository) {
//        this.siteRepository = siteRepository;
//        this.pageRepository = pageRepository;
//        this.lemmaRepository = lemmaRepository;
//        this.indexRepository = indexRepository;
//    }
//
//    public void crawlingPage(String urlPage) {
//        LemmasInProgress.set(true);
//        VisitetCheck visitetCheck = new VisitetCheck();
//        String baseUrl = CheckingTheCorrectSpelling.getBaseUrl(urlPage);
//        String path = CheckingTheCorrectSpelling.getPath(urlPage);
//        System.out.println(baseUrl);
//        SiteModel siteModel = siteRepository.getByUrl(baseUrl);
//        ParsingSite parsingSite = new ParsingSite(path, siteModel.getUrl());
//        Page page = parsingSite.tryConnectTyPathSite(siteModel.getUrl(), path);
//        page.setSite(siteModel);
//
//
//        try {
//            if (pageRepository.existsByPath(path)){
//                pageRepository.deleteByPath(path);
//            }
//            pageRepository.save(page);
//
//            Node node = new Node(urlPage);
//            node.setFirstUrl(baseUrl);
//            SearchLemmasOnThePage generator = new SearchLemmasOnThePage(node, pageRepository, siteRepository, baseUrl, visitetCheck.getVisited());
//            generator.fork();
//            generator.join();
//
//        } catch (Exception e) {
//            log.info("Ошибка при обработке страницы: " + urlPage + " - " + e.getMessage());
//
//            try {
//            } catch (Exception ex) {
//                log.info("Ошибка при попытке удалить/добавить сайт в БД");
//            }
//        } finally {
//            LemmasInProgress.set(false); // Устанавливаем статус завершения индексации
//        }
//    }
//}

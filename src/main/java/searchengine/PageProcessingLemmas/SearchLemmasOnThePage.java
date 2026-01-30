//package searchengine.PageProcessingLemmas;
//
//import jakarta.persistence.criteria.CriteriaBuilder;
//import lombok.extern.slf4j.Slf4j;
//import searchengine.model.Index;
//import searchengine.model.Lemma;
//import searchengine.model.Page;
//import searchengine.model.SiteModel;
//import searchengine.repository.IndexRepository;
//import searchengine.repository.LemmaRepository;
//import searchengine.repository.PageRepository;
//import searchengine.repository.SiteRepository;
//import searchengine.services.IndexingService;
//import searchengine.siteСrawling.Node;
//import searchengine.siteСrawling.ParsingSite;
//import searchengine.siteСrawling.ThreadSite;
//
//import java.time.LocalDateTime;
//import java.util.*;
//import java.util.concurrent.RecursiveTask;
//import java.util.stream.Collectors;
//
//@Slf4j
//public class SearchLemmasOnThePage extends RecursiveTask<Node> {
//
//    private Node thisNode;
//    private Set<Node> childList;
//    List<SearchLemmasOnThePage> taskList = new ArrayList<>();
//    private final PageRepository pageRepository;
//    private final SiteRepository siteRepository;
//    private Set<String> visited;
//    private String firstUrl;
//    private LemmaFinder lemmaFinder;
//
//    public SearchLemmasOnThePage(Node node, PageRepository pageRepository, SiteRepository siteRepository, String firstUrl, Set<String> visitetCheck) {
//        this.thisNode = node;
//        this.pageRepository = pageRepository;
//        this.siteRepository = siteRepository;
//        this.firstUrl = firstUrl;
//        this.visited = visitetCheck;
//
//
//    }
//
//    protected Node compute() {
//        // Проверка на деактивацию в начале метода
//        if (IndexingService.deactivation) {
//            return thisNode;
//        }
//        ParsingSite parsingSite = new ParsingSite(thisNode.getElement(), firstUrl);
//        Set<String> refer = parsingSite.getChildUrls();
//
//        log.info("Получено ОТ:  " + thisNode.getElement() + " Размер: " + refer.size());
//
//        synchronized (thisNode) {
//            // Проверка на деактивацию перед выполнением основной логики
//            if (!refer.isEmpty() && !IndexingService.deactivation) {
//                Set<Page> pathHeshSetList = parsingSite.getSetPath().stream()
//                        .filter(path -> !visited.contains(thisNode.getElement() + path))
//                        .map(path -> {
//                            if (IndexingService.deactivation) {
//                                return null;
//                            }
//                            Page page = parsingSite.tryConnectTyPathSite(thisNode.getElement(), path);
//                            page.setSite(siteRepository.getByUrl(firstUrl));
//                            SiteModel siteModel = page.getSite();
//                            siteModel.setDateTime(LocalDateTime.now());
//                            siteRepository.save(siteModel);
//                            return page;
//                        }).filter(Objects::nonNull)
//                        .collect(Collectors.toSet());
//
//                log.info("ОТ " + thisNode.getElement() + ": Добавлено: " + pathHeshSetList.size() + " Шт страниц");
//                pageRepository.saveAll(pathHeshSetList);
//
//                try {
//                    lemmaFinder = LemmaFinder.getInstance();
//                }catch (Exception e) {
//                    log.error(e.getMessage());
//                }
//
//            }
//        }
//
//
//        if (thisNode.getChildren() != null && !thisNode.getChildren().isEmpty()) {
//            thisNode.getChildren().forEach(child -> {
//                if (!IndexingService.deactivation) {
//                    SearchLemmasOnThePage searchLemmasOnThePage = new SearchLemmasOnThePage(child, pageRepository, siteRepository, firstUrl, visited);
//                    searchLemmasOnThePage.fork();
//                    taskList.add(searchLemmasOnThePage);
//                }
//            });
//        } else {
//            childList = refer.stream()
//                    .filter(child -> !visited.contains(child))
//                    .peek(visited::add)
//                    .map(Node::new)
//                    .collect(Collectors.toSet());
//            thisNode.setChildren(childList);
//
//            thisNode.getChildren().forEach(child -> {
//                if (!IndexingService.deactivation) {
//                    SearchLemmasOnThePage searchLemmasOnThePage = new SearchLemmasOnThePage(child, pageRepository, siteRepository, firstUrl, visited);
//                    searchLemmasOnThePage.fork();
//                    taskList.add(searchLemmasOnThePage);
//                }
//            });
//        }
//
//        for (SearchLemmasOnThePage threadSite : taskList) {
//            if (!IndexingService.deactivation) {
//                threadSite.join();
//            }
//        }
//
//        return thisNode;
//    }
//
//}

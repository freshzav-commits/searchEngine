package searchengine.siteСrawling;

import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import searchengine.PageProcessingLemmas.ProcessingLemmas;
import searchengine.config.Site;
import searchengine.model.Page;
import searchengine.model.SiteModel;
import searchengine.repository.*;
import searchengine.services.IndexingService;


import java.time.LocalDateTime;
import java.util.*;

import java.util.concurrent.RecursiveTask;
import java.util.stream.Collectors;

@Slf4j
public class ThreadSite extends RecursiveTask<Node> {

    private Node thisNode;
    private Set<Node> childList;
    List<ThreadSite> taskList = new ArrayList<>();
    private final PageRepository pageRepository;
    private final SiteRepository siteRepository;
    private final RepositoryComponent repositoryComponent;
    private Set<String> visited;
    private String firstUrl;
    private final ProcessingLemmas processingLemmas;


    public ThreadSite(Node node, RepositoryComponent repositoryComponent, String firstUrl, Set<String> visitetCheck, ProcessingLemmas processingLemmas) {
        this.thisNode = node;
        this.pageRepository = repositoryComponent.getPageRepository();
        this.siteRepository = repositoryComponent.getSiteRepository();
        this.repositoryComponent = repositoryComponent;
        this.firstUrl = firstUrl;
        this.visited = visitetCheck;
        this.processingLemmas = processingLemmas;


    }

    protected Node compute() {
        // Проверка на деактивацию в начале метода
        if (IndexingService.deactivation) {
            return thisNode;
        }

        ParsingSite parsingSite = new ParsingSite(thisNode.getElement(), firstUrl);
        Set<String> refer = parsingSite.getChildUrls();

        log.info("Получено ОТ:  " + thisNode.getElement() + " Размер: " + refer.size());

        synchronized (parsingSite) {
            if (!refer.isEmpty() && !IndexingService.deactivation) {
                Set<Page> pathHeshSetList = parsingSite.getSetPath().stream()
                        .filter(path -> !visited.contains(thisNode.getElement() + path))
                        .map(path -> {
                            if (IndexingService.deactivation) {
                                return null;
                            }
                            if (siteRepository.findByUrl(path).isPresent()) {
                                return null;
                            }
                            Page page = parsingSite.tryConnectTyPathSite(thisNode.getElement(), path);
                            page.setSite(siteRepository.getByUrl(firstUrl));
                            SiteModel siteModel = page.getSite();
                            siteModel.setDateTime(LocalDateTime.now());
                            siteRepository.save(siteModel);
                            return page;
                        }).filter(Objects::nonNull)
                        .collect(Collectors.toSet());

                log.info("ОТ " + thisNode.getElement() + ": Добавлено: " + pathHeshSetList.size() + " Шт страниц");
                pageRepository.saveAll(pathHeshSetList);
                processingLemmas.lemmaTransformationAndSaveBD(pathHeshSetList, firstUrl);
            }
        }


        if (thisNode.getChildren() != null && !thisNode.getChildren().isEmpty()) {
            thisNode.getChildren().forEach(child -> {
                if (!IndexingService.deactivation) {
                    ThreadSite threadSite = new ThreadSite(child, repositoryComponent, firstUrl, visited, processingLemmas);
                    threadSite.fork();
                    taskList.add(threadSite);
                }
            });
        } else {
            childList = refer.stream()
                    .filter(child -> !visited.contains(child))
                    .peek(visited::add)
                    .map(Node::new)
                    .collect(Collectors.toSet());
            thisNode.setChildren(childList);

            thisNode.getChildren().forEach(child -> {
                if (!IndexingService.deactivation) {
                    ThreadSite threadSite = new ThreadSite(child, repositoryComponent, firstUrl, visited, processingLemmas);
                    threadSite.fork();
                    taskList.add(threadSite);
                }
            });
        }

        for (ThreadSite threadSite : taskList) {
            if (!IndexingService.deactivation) {
                threadSite.join();
            }
        }

        return thisNode;
    }

    public static boolean isLinkAccessible(String link) {
        try {
            Thread.sleep(200);
            Document document = Jsoup.connect(link).get();
            return true;

        } catch (Exception e) {
            System.out.println("Конечная ссылка");
            return false;
        }
    }

    public Set<Page> getPathHeshSetList(Set<Page> pathHeshSetList){
        return pathHeshSetList;
    }
}


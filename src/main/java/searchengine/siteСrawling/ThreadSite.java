package searchengine.siteСrawling;

import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import searchengine.model.Page;
import searchengine.model.SiteModel;
import searchengine.repository.PageRepository;
import searchengine.repository.SiteRepository;
import searchengine.services.IndexingService;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.RecursiveTask;
import java.util.stream.Collectors;

@Slf4j
public class ThreadSite extends RecursiveTask<Node> {

    private Node thisNode;
    private Set<Node> childList;
    List<ThreadSite> taskList = new ArrayList<>();
    private final PageRepository pageRepository;
    private final SiteRepository siteRepository;
    private Set<String> visited;
    private String firstUrl;


    public ThreadSite(Node node, PageRepository pageRepository, SiteRepository siteRepository, String firstUrl, Set<String> visitetCheck) {
        this.thisNode = node;
        this.pageRepository = pageRepository;
        this.siteRepository = siteRepository;
        this.firstUrl = firstUrl;
        this.visited = visitetCheck;


    }

    protected Node compute() {
        // Проверка на деактивацию в начале метода
        if (IndexingService.deactivation) {
            return thisNode;
        }

        ParsingSite parsingSite = new ParsingSite(thisNode.getElement(), firstUrl);
        Set<String> refer = parsingSite.getChildUrls();

        log.info("Получено ОТ:  " + thisNode.getElement() + " Размер: " + refer.size());

        synchronized (thisNode) {
            // Проверка на деактивацию перед выполнением основной логики
            if (!refer.isEmpty() && !IndexingService.deactivation) {
                Set<Page> pathHeshSetList = parsingSite.getSetPath().stream()
                        .filter(path -> !visited.contains(thisNode.getElement() + path))
                        .map(path -> {
                            if (IndexingService.deactivation) {
                                return null; // Прекращаем выполнение, если требуется
                            }
                            Page page = parsingSite.tryConnectTyPathSite(thisNode.getElement(), path);
                            page.setSite(siteRepository.getByUrl(firstUrl));
                            SiteModel siteModel = page.getSite();
                            siteModel.setDateTime(LocalDateTime.now());
                            siteRepository.save(siteModel);
                            return page;
                        }).filter(Objects::nonNull) // Отфильтровываем null значения
                        .collect(Collectors.toSet());

                log.info("ОТ " + thisNode.getElement() + ": Добавлено: " + pathHeshSetList.size() + " Шт страниц");
                pageRepository.saveAll(pathHeshSetList);
            }
        }

        // Проверка на деактивацию перед запуском дочерних потоков
        if (thisNode.getChildren() != null && !thisNode.getChildren().isEmpty()) {
            thisNode.getChildren().forEach(child -> {
                if (!IndexingService.deactivation) {
                    ThreadSite threadSite = new ThreadSite(child, pageRepository, siteRepository, firstUrl, visited);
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
                    ThreadSite threadSite = new ThreadSite(child, pageRepository, siteRepository, firstUrl, visited);
                    threadSite.fork();
                    taskList.add(threadSite);
                }
            });
        }

        // Ожидание завершения потоков, только если deactivation не активирована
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
}


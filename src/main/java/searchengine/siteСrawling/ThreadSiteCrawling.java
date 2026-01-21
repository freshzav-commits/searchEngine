package searchengine.siteСrawling;

import com.sun.tools.javac.Main;
import lombok.Synchronized;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.annotations.Synchronize;
import searchengine.Application;
import searchengine.dto.DtoConversion;
import searchengine.dto.indexing.PageDto;
import searchengine.dto.indexing.SiteDto;
import searchengine.model.Page;
import searchengine.model.SiteModel;
import searchengine.repository.PageRepository;
import searchengine.repository.SiteRepository;
import searchengine.services.IndexingService;
import searchengine.utils.CheckingTheCorrectSpelling;
import searchengine.utils.ComparatorSites;
import searchengine.config.Site;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RecursiveTask;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

@Slf4j
public class ThreadSiteCrawling extends RecursiveTask<Node> {

    private final Node thisNode;
    private Set<Node> childList;
    private List<ThreadSiteCrawling> taskList = new ArrayList<>();
    private final SiteRepository siteRepository;
    private final PageRepository pageRepository;
    private SiteModel siteModel;
    private ConcurrentHashMap<String, String> concurrentHashMapUrlPage = new ConcurrentHashMap<>();

    public ThreadSiteCrawling(Node node, SiteRepository siteRepository, PageRepository pageRepository){
        this.thisNode = node;
        this.siteRepository = siteRepository;
        this.pageRepository = pageRepository;
    }


    @Override
    protected Node compute() {

//        ConnectionToSite connectionToSite = new ConnectionToSite(
//                "HeliontSearchBot/1.0", "http://www.google.com");

        if (concurrentHashMapUrlPage.containsKey(thisNode.getElement())){
            return thisNode;
        }
        ConnectionToSite parsingSite = new ConnectionToSite(thisNode.getElement());
        parsingSite.setReferrer("http://www.google.com");
        parsingSite.setUserAgent("HeliontSearchBot/1.0");
        if (thisNode.getPrevElement() != null){
            thisNode.setFullUrl(thisNode.getPrevElement() + thisNode.getElement());
            parsingSite.setUrl(thisNode.getFullUrl());
        }

        HashSet<String> parsingSiteListUrl = parsingSite.connectingWebSite();
        log.info("ПОТОК" + Thread.currentThread().getName());


        if (thisNode.getChildren() != null && !thisNode.getChildren().isEmpty()) {
            thisNode.getChildren().forEach(child -> {
                System.out.println("ПЕрвый ДЕТИ: " + child);
                ThreadSiteCrawling threadSiteCrawling = new ThreadSiteCrawling(child, siteRepository, pageRepository);
                threadSiteCrawling.fork();
                taskList.add(threadSiteCrawling);
            });
        } else {
            if (!parsingSiteListUrl.isEmpty()) {
                log.info("Получен список от " + Thread.currentThread().getName() + "Размер: " + parsingSiteListUrl.size());
            }
            synchronized (thisNode) {
                if (thisNode.getFirstUrl().isEmpty()){
                    thisNode.setFirstUrl(thisNode.getElement());
                }
                thisNode.setFullUrl(thisNode.getFirstUrl() + thisNode.getElement());

                List<Page> pageList = parsingSiteListUrl
                        .stream()
                        .map(pageUrl -> {

                            thisNode.setFullUrl(thisNode.getFirstUrl());
                            concurrentHashMapUrlPage.put(thisNode.getElement(), pageUrl);
                            thisNode.setFullUrl(thisNode.getFullUrl() + pageUrl);
                            Page page = ConnectionToSite.tryConnectingWebSite(thisNode.getFullUrl(), pageUrl);



//                            Page page = ConnectionToSite.tryConnectingWebSite(thisNode.getFullUrl(), pageUrl); здесь нужно изменить гетфулурл
                            if (thisNode.getPrevElement() == null) {
                                page.setSite(siteRepository.getByUrl(thisNode.getElement()));
                            } else {
                                page.setSite(siteRepository.getByUrl(thisNode.getPrevElement().getElement()));
                            }

                            SiteModel siteModel = page.getSite();
                            siteModel.setDateTime(LocalDateTime.now());
                            siteRepository.save(siteModel);
//                            pageRepository.existsByPath(page.getPath());
                            log.info("Регистрация страницы: " + page.getCode() + page.getPath());
                            return page;
                        }).filter(page -> page.getContent() != null)
                        .collect(Collectors.toList());

                    if (!pageList.isEmpty()) {
                        SiteModel siteModel = pageList.get(0).getSite();
                        siteModel.setDateTime(LocalDateTime.now());
                        siteRepository.save(siteModel);
                    }
                pageRepository.saveAll(pageList);
                log.info("В Page сохранен список страниц" + pageList.size() + "шт.");
                }
            childList = parsingSiteListUrl
                    .stream()
                    .map(pageUrl -> {
                        Node nextNode;
                        nextNode = new Node(pageUrl);
                        nextNode.setPrevElement(thisNode);
                        if (thisNode.getPrevElement() != null) {
                            nextNode.setFullUrl(thisNode.getFirstUrl() + thisNode.getPrevElement() + pageUrl);
                        }

                        return nextNode;
                    })
                    .collect(Collectors.toSet());
            thisNode.setChildren(childList);

            thisNode.getChildren().forEach(child -> {
                System.out.println("Дети: " + child.toString());
                ThreadSiteCrawling threadSiteCrawling = new ThreadSiteCrawling(child, siteRepository, pageRepository);
                threadSiteCrawling.fork();
                taskList.add(threadSiteCrawling);
            });
            }
        for (ThreadSiteCrawling threadSiteCrawling : taskList) {
            threadSiteCrawling.join();
            System.out.println("Завершено в ThreadSite, вроде все дети");
        }
        return thisNode;
    }
}

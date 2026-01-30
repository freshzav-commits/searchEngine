package searchengine;

import ch.qos.logback.classic.boolex.MarkerList;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import searchengine.config.SitesList;
import searchengine.services.IndexingService;
import searchengine.siteСrawling.ConnectionToSite;
import searchengine.siteСrawling.Node;


import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.ForkJoinPool;

@SpringBootApplication
public class Application {
    public static List<String> visited = new ArrayList<>();

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}

package searchengine.siteСrawling;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import searchengine.config.Site;
import searchengine.dto.indexing.PageDto;
import searchengine.dto.indexing.SiteDto;
import searchengine.model.Page;
import searchengine.model.SiteModel;
import searchengine.repository.PageRepository;
import searchengine.repository.SiteRepository;
import searchengine.services.IndexingService;
import searchengine.utils.CheckingTheCorrectSpelling;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


@Slf4j
@Component
@Getter
@Setter
public class ConnectionToSite {

    @Value("${scraper.user-agent}")
    private  String userAgent;

    @Value("${scraper.referrer}")
    private  String referrer;

    private String url;
    private HashSet<String> urlListFromSite;
    private PageRepository pageRepository;
    private SiteRepository siteRepository;

    public ConnectionToSite() {
    }
    public ConnectionToSite(String url){
        this.url = url;
        this.urlListFromSite = new HashSet<>();
    }

    public ConnectionToSite(String url, HashSet<String> siteList){
        this.url = url;
        this.urlListFromSite = siteList;
    }

    public ConnectionToSite(String userAgent, String referrer) {
        this.userAgent = userAgent;
        this.referrer = referrer;
    }


    public  HashSet<String> connectingWebSite() {

        /*
        Метод получает сайт на вход. Парсит сайт при положительном ответе
        выдает HashSet со списком сайтов хранящиеся на этом сайте
         */

        HashSet<String> setSites = new HashSet<>();
        String threadName = Thread.currentThread().getName();
        log.info("ПОТОК: " + threadName + " заходит на сайт " + url);

        try {
            Thread.sleep(400);
            Connection.Response response = Jsoup.connect(url)
                    .userAgent(userAgent)
                    .referrer(referrer)
                    .execute();


            int httpCode = response.statusCode();
            log.info("ПОТОК: " + threadName +" Код ответа: " + httpCode);


            if (httpCode == 200) {
                Document document = response.parse();
                Elements elements = document.select("a[href]");
                for (Element element : elements) {

                    String href = element.attr("href");
                    if (href.startsWith("http")) {
                        continue;
                    }
                    if (urlListFromSite.contains(href) || url.equals(href)) {
                        continue;
                    }
                    if (href.startsWith("/") && href.endsWith("/")) {
                        href = href.substring(0, href.length() - 1);
                    }
                    String regexSymbol = "[!@#$%^&*;]";
                    Pattern patternSymbols = Pattern.compile(regexSymbol);

                    Matcher matcherSymbols = patternSymbols.matcher(href);

                    if (!urlListFromSite.contains(href)
                            && !href.endsWith(".pdf")
                            && !matcherSymbols.find()) {
                        urlListFromSite.add(href);
                    }
                }
            } else {
                log.warn("Не удалось получить доступ к: " + url + ". Код ответа: " + httpCode);
                return new HashSet<>();
            }
        } catch (IOException e) {
            log.error("Не удалось подключиться к сайту: " + url + ". Причина: " + e.getMessage(), e);
        } catch (InterruptedException interruptedException) {
            log.error("ПОТОК: " + threadName + " " + interruptedException.getMessage());
            Thread.currentThread().interrupt(); // Восстанавливаем состояние прерывания
        }
        return urlListFromSite;
    }

    public static Page tryConnectingWebSite(String fullUrl, String path) {
        Connection.Response response = null;
        Page page = new Page();

        try {
            Thread.sleep(300);
            Connection.Response responseCheck = Jsoup.connect(fullUrl)
                    .userAgent("http://www.google.com")
                    .referrer("HeliontSearchBot/1.0")
                    .execute();

            page.setPath(path);
            page.setCode(responseCheck.statusCode());
            page.setContent(responseCheck.body());
        } catch (Exception e) {
            log.error("Сайт: " + fullUrl + " ERROR: " + e.getMessage());
            page.setContent("Ошибка подключения к сайту: " + e.getMessage());
        }
        return page;
    }
}

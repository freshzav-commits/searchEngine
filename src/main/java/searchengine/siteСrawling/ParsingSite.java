package searchengine.siteСrawling;

import lombok.extern.slf4j.Slf4j;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import searchengine.model.Page;
import searchengine.services.IndexingService;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class ParsingSite {
    Set<String> urlListFromSite;
    private String url;
    public Document document;
    private String firstUrl;
    private final Set<String> setPath;


    public ParsingSite(String url, String firstUrl) {
        this.url = url;
        this.urlListFromSite = new HashSet<>();
        this.firstUrl = firstUrl;
        this.setPath = ConcurrentHashMap.newKeySet();
    }

    public ParsingSite(String url, Set<String> siteList, String firstUrl) {
        this.url = url;
        this.urlListFromSite = siteList;
        this.firstUrl = firstUrl;
        this.setPath = ConcurrentHashMap.newKeySet();
    }


    public Set<String> getChildUrls() {
        if(IndexingService.deactivation){
            return new HashSet<>();
        }

        try {
            document = Jsoup.connect(url).get();
            Thread.sleep(300);
            Elements elements = document.select("a[href]");
            Thread.sleep(200);

            if (elements.isEmpty()){
                return new HashSet<>();
            }

            for (Element element : elements) {
                String href = element.attr("href");

                if (urlListFromSite.contains(href) || url.equals(href)) {
                    continue;
                }


                if (href.startsWith("/") && href.endsWith("/")) {
                    setPath.add(href);
                    href = firstUrl + href.substring(0, href.length() - 1);
                }

                String regex = "[0-9]";

                String regexSymbol = "[!@#$%^&*;]";
                Pattern patternDigits = Pattern.compile(regex);
                Pattern patternSymbols = Pattern.compile(regexSymbol);

                Matcher matcherDigits = patternDigits.matcher(href);
                Matcher matcherSymbols = patternSymbols.matcher(href);

                if (!urlListFromSite.contains(href)
                        && href.startsWith(firstUrl)
                        && !href.endsWith(".pdf")
                        && !href.matches(regex)
                        && !matcherDigits.find()
                        && !matcherSymbols.find()) {
                    urlListFromSite.add(href);
//                    log.info(Thread.currentThread().getName() + "Добавляем ссылку: " + "ИЗ (" + url + ")" + href);
                }
            }

            } catch (Exception e) {
                log.error("Сайт: " + url + " ERROR: " + e.getMessage());
            }
            System.out.println("Следующий");

            return urlListFromSite;
    }


    // РАБОЧИЙ МЕТОД!!!
    public Page tryConnectTyPathSite(String url, String path) {

        Page page = new Page();

        try {
            Thread.sleep(300);
            Connection.Response responseCheck = Jsoup.connect(url)
                    .userAgent("http://www.google.com")
                    .referrer("HeliontSearchBot/1.0")
                    .execute();

            page.setPath(path);
            page.setCode(responseCheck.statusCode());
            page.setContent(responseCheck.body());
            log.info(page.getCode() + "Все хорошо с " + path);
        } catch (Exception e) {
            log.error("Сайт: " + url + " ERROR: " + e.getMessage());
            page.setContent("Ошибка подключения к сайту: " + e.getMessage());
        }
        return page;
    }

    public Set<String> getSetPath(){
        return setPath;
    }

}
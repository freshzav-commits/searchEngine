package searchengine.utils;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CheckingTheCorrectSpelling {

    private static final String URL_REGEX =
            "^(https?://)?" + // Протокол (http или https, необязательно)
                    "((([a-z0-9\\-]+\\.)+[a-z]{2,})|localhost|" + // Доменное имя
                    "\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}|" + // IP-адрес
                    "\\[([0-9a-fA-F]{1,4}:){7}[0-9a-fA-F]{1,4}\\])" + // IPv6
                    "(:\\d+)?(/.*)?$"; // Порт и путь (необязательно)

    private static final Pattern pattern = Pattern.compile(URL_REGEX);


    public static boolean isValidUrl(String url) {
        if (url == null || url.isEmpty()) {
            return false; // Проверка на null и пустую строку
        }

        Matcher matcher = pattern.matcher(url);
        return matcher.matches(); // Возвращает true если URL валидный
    }

    public static boolean isValidUrlSite(String url){
        String regexSymbol ="[!@#$%^&*;]";
        Pattern patternSymbols = Pattern.compile(regexSymbol);

        Matcher matcherSymbols = patternSymbols.matcher(url);

        if (!url.endsWith(".pdf")
                && !matcherSymbols.find())  {
            return true;
        }
        return false;
    }

    public static String getBaseUrl(String urlString) {
        try {
            URL url = new URL(urlString);
            return url.getProtocol() + "://" + url.getHost();
        } catch (MalformedURLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String getPath(String urlString) {
        try {
            URL url = new URL(urlString);
            String path = url.getPath();

            if (path.isEmpty()) {
                path = "/";
            }

            return path;
        } catch (MalformedURLException e) {
            e.printStackTrace();
            return null;
        }
    }
}

package searchengine.controllers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import searchengine.config.Site;
import searchengine.dto.indexing.IndexingDto;
import searchengine.dto.statistics.StatisticsResponse;
import searchengine.services.IndexingService;
import searchengine.services.StatisticsService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@RestController
@RequestMapping("/api")
public class ApiController {

    private final StatisticsService statisticsService;
    private final IndexingService indexingService;
    private final AtomicBoolean startIndexing = new AtomicBoolean(false);

    public ApiController(StatisticsService statisticsService, IndexingService indexingService) {
        this.statisticsService = statisticsService;
        this.indexingService = indexingService;
    }

    @GetMapping("/statistics")
    public ResponseEntity<StatisticsResponse> statistics() {
        return ResponseEntity.ok(statisticsService.getStatistics());
    }

    @GetMapping("/startindexing")
    public ResponseEntity<Map<String, Object>> startIndexing() throws Exception{
        Map<String, Object> response = new HashMap<>();
        indexingService.setIndexingInProgress(true);
        IndexingService.deactivation = false;

        if (startIndexing.get()) {
            response.put("result", false);
            response.put("error", "Индексация уже запущена");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response); // Возвращаем 409 Conflict
        }

        try {
            startIndexing.set(true);
            indexingService.crawlingSite();

            response.put("result", true);
        } catch (Exception e) {
            response.put("result", false);
            response.put("error", "Ошибка при запуске индексации: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response); // Возвращаем 500 Internal Server Error
        } finally {
            startIndexing.set(false);
        }

        return ResponseEntity.ok(response); // Возвращаем статус 200 OK
    }

    @GetMapping("/stopindexing")
    public boolean stopsTheIndexingProcess() throws Exception{
        IndexingService.deactivation = true;
        return true;
    }

    @PostMapping("/indexPage")
    public ResponseEntity<Object> addOrUpdatePage(@RequestParam String url) {
        try {
            if (!isUrlValid(url)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(createErrorResponse("Данная страница находится за пределами сайтов, указанных в конфигурационном файле"));
            }

            // Запускаем индексацию страницы
            indexingService.crawlingPage(url);
            return ResponseEntity.ok(createSuccessResponse(true));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Ошибка при индексации: " + e.getMessage()));
        }
    }

    private boolean isUrlValid(String url) {
        List<Site> sites = indexingService.getSitesList().getSites();


        for (Site site : sites) {
            if (url.startsWith(site.getUrl())) { // Проверяем, начинается ли URL с базового URL сайта
                return true;
            }
        }
        return false;
    }

    private Object createSuccessResponse(boolean result) {
        return Map.of("result", result);
    }

    private Object createErrorResponse(String errorMessage) {
        return Map.of("result", false, "error", errorMessage);
    }

    @GetMapping("/search")
    public void pageSearch(String query, String site, int offset, int limit ){

    }



}

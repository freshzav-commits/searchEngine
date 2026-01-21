package searchengine.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import searchengine.config.Site;
import searchengine.dto.indexing.IndexingDto;
import searchengine.dto.statistics.StatisticsResponse;
import searchengine.services.IndexingService;
import searchengine.services.StatisticsService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final StatisticsService statisticsService;
    private final IndexingService indexingService;

    public ApiController(StatisticsService statisticsService, IndexingService indexingService) {
        this.statisticsService = statisticsService;
        this.indexingService = indexingService;
    }

    @GetMapping("/statistics")
    public ResponseEntity<StatisticsResponse> statistics() {
        return ResponseEntity.ok(statisticsService.getStatistics());
    }

//    @GetMapping("/startindexing")
//    public ResponseEntity<IndexingDto>startIndexing() throws Exception{
//
//        return ResponseEntity.ok();
//
//    }

    @GetMapping("/stopindexing")
    public boolean stopsTheIndexingProcess() throws Exception{
        indexingService.setIndexingInProgress(true);
        return true;
    }

    @GetMapping("/indexPage")
    public void addingToTheIndex(String url)throws Exception{
        indexingService.setIndexingInProgress(false);
        indexingService.crawlingSite();
    }

    @GetMapping("/search")
    public void pageSearch(String query, String site, int offset, int limit ){

    }

// Для перегрузки метода, с разными параметрами "Получение данных по поисковому запросу — GET /api/search"
//    @GetMapping("/search")
//    public void pageSearch(String query, String site, int limit ){
//
//    }
//
//    @GetMapping("/search")
//    public void pageSearch(String query, String site){
//
//    }



}

import org.apache.lucene.morphology.LuceneMorphology;
import org.apache.lucene.morphology.russian.RussianLuceneMorphology;
import searchengine.services.IndexingService;

import java.io.IOException;
import java.util.List;
import java.util.Map;


public class main {
    public static void main(String[] args) {

//        try {
//            LuceneMorphology luceneMorph =
//                    new RussianLuceneMorphology();
//            List<String> wordBaseForms =
//                    luceneMorph.getNormalForms("леса");
//            wordBaseForms.forEach(System.out::println);
//            searchengine.PageProcessingLemmas.LemmaFinder lemmaFinder = searchengine.PageProcessingLemmas.LemmaFinder.getInstance();
//
//            String text = "Повторное появление леопарда в Осетии позволяет предположить, что леопард постоянно обитает в некоторых районах Северного Кавказа.";
//            Map<String, Integer> lemmas = lemmaFinder.collectLemmas(text);
//            for (Map.Entry<String, Integer> entry : lemmas.entrySet()) {
//                System.out.println("Лемма: " + entry.getKey() + ", Количество: " + entry.getValue());
//            }
//        } catch (IOException e){
//            System.out.println(e);
//        }



    }
}

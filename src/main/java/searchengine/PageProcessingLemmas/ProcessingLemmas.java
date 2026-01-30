package searchengine.PageProcessingLemmas;


import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import searchengine.dto.DtoConversion;
import searchengine.dto.indexing.PageDto;
import searchengine.model.Index;
import searchengine.model.Lemma;
import searchengine.model.Page;
import searchengine.model.SiteModel;
import searchengine.repository.IndexRepository;
import searchengine.repository.LemmaRepository;
import searchengine.repository.RepositoryComponent;
import searchengine.services.IndexingService;

import java.util.*;

@Slf4j
@Component
public class ProcessingLemmas {
    private final LemmaRepository lemmaRepository;
    private final IndexRepository indexRepository;
    private final RepositoryComponent repositoryComponent;
    private LemmaFinder lemmaFinder;
    @Autowired
    private EntityManagerFactory entityManagerFactory;

    public ProcessingLemmas(RepositoryComponent repositoryComponent) {
        this.indexRepository = repositoryComponent.getIndexRepository();
        this.lemmaRepository = repositoryComponent.getLemmaRepository();
        this.repositoryComponent = repositoryComponent;
        try {
            this.lemmaFinder = LemmaFinder.getInstance();
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }


    public void lemmaTransformationAndSaveBD(Set<Page> pathHashSetList, String firstUrl) {
        // создаем список для хранения новых и обновленных лемм
        List<Lemma> lemmasToSave = new ArrayList<>();
        List<Index> indexesToSave = new ArrayList<>();

        pathHashSetList.forEach(page -> {
            String pageContentPreparation = LemmaFinder.removeHtmlTags(page.getContent());
            Map<String, Integer> lemmasInPageContent = lemmaFinder.collectLemmas(pageContentPreparation);
            Set<String> mass = lemmaFinder.getLemmaSet(pageContentPreparation);
            System.out.println(mass.size());


            for (Map.Entry<String, Integer> entry : lemmasInPageContent.entrySet()) {
                String key = entry.getKey();
                Integer value = entry.getValue();

                // Проверяем существование леммы
                Lemma lemma;
                if (lemmaRepository.existsByLemma(key)) {
                    Optional<Lemma> lemmaOptional = lemmaRepository.findByLemma(key);
                    lemmaRepository.flush();
                    lemma = lemmaOptional.get();

                    lemma.setFrequency(lemma.getFrequency() + 1);
                } else {
                    lemma = new Lemma();
                    lemma.setLemma(key);
                    lemma.setFrequency(1);
                }
                SiteModel siteModel = repositoryComponent.getSiteRepository().getByUrl(firstUrl);

                lemma.setSite(siteModel);
                repositoryComponent.getSiteRepository().saveAndFlush(siteModel);

                lemmasToSave.add(lemma); // Добавляем лемму для сохранения

                // Создаем индекс для этой леммы и страницы
                Index index = new Index();
                index.setLemma(lemma);
                index.setPage(page);
                index.setLemmaRank(value);
                indexesToSave.add(index); // Добавляем индекс для сохранения
            }
        });
        lemmaRepository.flush();
        indexRepository.flush();
        repositoryComponent.getSiteRepository().flush();
        repositoryComponent.getPageRepository().flush();


        saveLemmsAndIndex(lemmasToSave, indexesToSave);


    }


    @Transactional
    private void saveLemmsAndIndex(List<Lemma> lemmaList, List<Index> indexList) {
        log.info("Получен список для добавления в БД - " + lemmaList.size() + " шт. Лемм");
        log.info("Получен список для добавления в БД - " + indexList.size() + " шт. Индексов");
        try {
            lemmaRepository.saveAll(lemmaList);

            log.info("Успешно сохранено " + lemmaList.size() + " лемм.");
        } catch (Exception e) {
            log.error("Ошибка при сохранении лемм: " + e.getMessage(), e);
        }

        try {
            indexRepository.saveAll(indexList);
            log.info("Успешно сохранено " + indexList.size() + " индексов.");
        } catch (Exception e) {
            log.error("Ошибка при сохранении индексов: " + e.getMessage(), e);
        }

        try {
            lemmaRepository.flush();
            indexRepository.flush();
        } catch (Exception e) {
            log.error("Ошибка при выполнении flush: " + e.getMessage(), e);
        }
    }


        private void saveLemmsAndIndexPacks (List < Lemma > lemmaList, List < Index > indexList){
            EntityManager em = entityManagerFactory.createEntityManager();
            final int batchSize = 10; // размер пакета для сохранения

            try {
                em.getTransaction().begin();

                // Сохранение лемм по частям
                for (int i = 0; i < lemmaList.size(); i += batchSize) {
                    List<Lemma> batch = lemmaList.subList(i, Math.min(i + batchSize, lemmaList.size()));
                    lemmaRepository.saveAll(batch);
                    em.flush(); // Принудительный сброс, чтобы освободить память
                    em.clear(); // Очистка контекста, чтобы избежать перегрузки
                }
                log.info("Успешно сохранено " + lemmaList.size() + " лемм.");

                // Сохранение индексов по частям
                for (int i = 0; i < indexList.size(); i += batchSize) {
                    List<Index> batch = indexList.subList(i, Math.min(i + batchSize, indexList.size()));
                    indexRepository.saveAll(batch);
                    em.flush(); // Принудительный сброс, чтобы освободить память
                    em.clear(); // Очистка контекста, чтобы избежать перегрузки
                }
                log.info("Успешно сохранено " + indexList.size() + " индексов.");

                em.getTransaction().commit(); // Зафиксируем транзакцию
            } catch (Exception e) {
                em.getTransaction().rollback(); // Откат транзакции в случае ошибки
                log.error("Ошибка при сохранении: " + e.getMessage(), e);
            } finally {
                em.close(); // Закроем EntityManager
            }
            log.info("Метод сохранения завершился");
        }
    }

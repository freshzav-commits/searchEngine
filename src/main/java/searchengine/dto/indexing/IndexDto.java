package searchengine.dto.indexing;

import searchengine.model.Lemma;
import searchengine.model.Page;

public class IndexDto {
    private Integer id;
    private Page page;
    private Lemma lemma;
    private float count;
}

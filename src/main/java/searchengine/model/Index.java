package searchengine.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "search_index")
public class Index {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;


    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "page_id")
    private Page page;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "lemma_id")
    private Lemma lemma;

   @Column(name = "lemma_rank", nullable = false)
    private float lemmaRank;
}

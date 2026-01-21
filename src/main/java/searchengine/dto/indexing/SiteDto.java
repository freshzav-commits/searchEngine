package searchengine.dto.indexing;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import searchengine.model.Status;

import java.time.LocalDateTime;

@NoArgsConstructor
@Getter
@Setter
public class SiteDto {
    private Integer id;
    private Status status;
    private LocalDateTime dateTime;
    private String lastError;
    private String url;
    private String name;
}

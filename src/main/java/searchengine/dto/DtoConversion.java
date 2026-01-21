package searchengine.dto;

import searchengine.dto.indexing.PageDto;
import searchengine.model.Page;

public class DtoConversion {

    public static Page mapToPage(PageDto pageDto){
        Page page = new Page();
        page.setContent(pageDto.getContent());
        page.setPath(pageDto.getPath());
        page.setSite(pageDto.getSite());
        page.setCode(pageDto.getCode());
        return page;
    }

    public static PageDto mapToPageDto(Page page){
        PageDto pageDto = new PageDto();
        pageDto.setPath(page.getPath());
        pageDto.setContent(page.getContent());
        pageDto.setCode(pageDto.getCode());
        pageDto.setSite(page.getSite());
        return pageDto;
    }


}

package com.workflow.office.common.paging;

import java.util.List;

import lombok.Getter;

@Getter
public class PageResponse<T> {
    private final List<T> content; // 실제 조회된 데이터 목록
    private final int page; // 현재 페이지 번호
    private final int size; // 페이지당 개수
    private final long totalElements; // 전체 데이터 수
    private final int totalPages; // 전체 페이지 수
    private final int startPage;
    private final int endPage;
    private final boolean hasPrev;
    private final boolean hasNext;

    public PageResponse(List<T> content, PageRequest pageRequest, long totalElements){
        this.content = content;
        this.page = pageRequest.getPage();
        this.size = pageRequest.getSize();
        this.totalElements = totalElements;

        this.totalPages = (int) Math.ceil((double) totalElements / this.size);

        if(this.totalPages == 0){
            this.startPage = 1;
            this.endPage = 1;
            this.hasPrev = false;
            this.hasNext = false;
            return;
        }

        int blockSize = 10;
        int tempEnd = (int) (Math.ceil((double) this.page / blockSize)) * blockSize;

        this.startPage = tempEnd - (blockSize - 1);
        this.endPage = Math.min(tempEnd, this.totalPages);
        this.hasPrev = this.startPage > 1;
        this.hasNext = this.endPage < this.totalPages;
    }
}

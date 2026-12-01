package com.workflow.office.common.paging;

import java.util.List;

import lombok.Getter;

@Getter
public class PageResponse<T> {
    private final List<T> content;      // 실제 DB에서 조회된 데이터 목록
    private final int page;             // 현재 페이지 번호
    private final int size;             // 페이지당 보여줄 데이터 개수
    private final long totalElements;   // 검색 조건에 해당하는 전체 데이터 개수
    private final int totalPages;       // 전체 페이지 수
    private final int startPage;        // 하단 페이지 블록 시작 번호
    private final int endPage;          // 하단 페이지 블록 끝 번호
    private final boolean hasPrev;      // 이전 버튼 활성화 여부
    private final boolean hasNext;      // 다음 버튼 활성화 여부

    /**
     * 페이징 메타데이터 일관 계산 생성자
     * @param content       조회된 데이터 리스트
     * @param pageRequest   요청된 페이징 정보(page, size)
     * @param totalElements 전체 데이터 건수
     */
    public PageResponse(List<T> content, PageRequest pageRequest, long totalElements){
        this.content = content;
        this.page = pageRequest.getPage();
        this.size = pageRequest.getSize();
        this.totalElements = totalElements;

        // 1. 전체 페이지 수 계산 (자투리 데이터 1개라도 있으면 페이지가 추가되어야 하므로 무조건 올림처리)
        // 예: 전체 23건 / 10개씩 = 2.3 -> 올림하여 총 3페이지
        this.totalPages = (int) Math.ceil((double) totalElements / this.size);

        // 2. 조회된 데이터가 0건일 때의 예외(초기화) 처리
        if(this.totalPages == 0){ 
            this.startPage = 1;
            this.endPage = 1;
            this.hasPrev = false;
            this.hasNext = false;
            return;
        }

        // 3. 하단 페이지 번호표 블록 계산 (한 번에 10개씩 페이지 번호 누출 기준: [1..10], [11..20])
        int blockSize = 10;

        // 현재 페이지가 속한 블록의 이론상 마지막 번호 계산
        // 예: 현재 3페이지 -> ceil(3/ 10.0) * 10 = 1 * 10 = 10
        // 예: 현재 14페이지 -> ceil(14/ 10.0) * 10 = 2 * 10 = 20
        int tempEnd = (int) (Math.ceil((double) this.page / blockSize)) * blockSize;

        // 현재 블록의 시작 페이지 번호 = 이론상 끝 번호에서 (블록크기 - 1)만큼 뺌
        // 예: 끝이 10이면 10 - 9 = 1 / 끝이 20이면 20 - 9 = 11
        this.startPage = tempEnd - (blockSize - 1);

        // 실제 전체 페이지 수 (totalPages)가 이론상 끝 번호(tempEnd)보다 작을 수 있으므로 보정
        // 예: 이론상 끝은 10인데 실제 데이터가 7페이지까지만 있다면 endPage는 7이 됨
        this.endPage = Math.min(tempEnd, this.totalPages);

        // 4. 이전/다음 블록 이동 버튼 노출 여부 판별
        this.hasPrev = this.startPage > 1;
        this.hasNext = this.endPage < this.totalPages;
    }
}

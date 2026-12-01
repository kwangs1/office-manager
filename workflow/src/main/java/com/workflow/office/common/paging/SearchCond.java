package com.workflow.office.common.paging;

import lombok.Getter;
import lombok.Setter;

/**
 * 목록 조회 시 페이징 정보(PageRequest)오 ㅏ검색 조건을 한 번에 받기 위한 통합DTO
 * PageRequest를 상속받으므로 page, size, getOffset() 기능 그대로 보유
 * 특정 도메인 추가 필터(예: 날짜범위, 상태값 등)가 필요하면 이 클래스를 상속받아 확장 가능
 */
@Getter
@Setter
public class SearchCond extends PageRequest{
    private String searchType;
    private String keyword;
}

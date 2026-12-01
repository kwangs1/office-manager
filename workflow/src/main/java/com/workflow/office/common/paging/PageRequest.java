package com.workflow.office.common.paging;

import lombok.Getter;
/**
 * 클라이언트로부터 전달받는 요청 파라미터 객체
 * (기본값: 1페이지, 10개씩 조회)
 */
@Getter
public class PageRequest {
    private int page = 1; // 현재 요청한 페이지 번호
    private int size = 10; // 한 페이지당 보여줄 데이터 개수

    /**
     * 페이지 번호 세팅
     * - 0이나 음수가 들어오면 최소값인 1페이지로 보정
     */
    public void setPage(int page){
        this.page = Math.max(page, 1);
    }

    /**
     * 페이지당 조회 개수 세팅
     * 0 이하의 비정상적인 값이 들어오면 기본값(10) 셋팅
     * 대량 조회공격(?size=999999) 방지하기 위해 최대 100개로 상한선 제한
     */
    public void setSize(int size){
        if(size <= 0){
            this.size = 10;
        } else if(size > 100){
            this.size = 100;
        } else{
            this.size = size;
        }
    }

    /**
     * SQL 쿼리의 OFFSET(건너뛸 행의 수) 계산 메서드
     * MyBatis XML에서 #{offset}으로 호출되어 사용
     * 예: 1페이지(size 10) -> (1 - 1) * 10 = 0 (처음부터 10개조회)
     * 예: 3페이지(size 10) -> (3 - 1) * 10 = 20 (앞 20개 건너뛰고 21번째부터 10개 조회)
     */
    public int getOffset(){
        return (this.page - 1) * this.size;
    }
}

package com.workflow.office.common.paging;

import lombok.Getter;

@Getter
public class PageRequest {
    private int page = 1;
    private int size = 10;

    public void setPage(int page){
        this.page = Math.max(page, 1);
    }

    public void setSize(int size){
        if(size <= 0){
            this.size = 10;
        } else if(size > 100){
            this.size = 100;
        } else{
            this.size = size;
        }
    }

    public int getOffset(){
        return (this.page - 1) * this.size;
    }
}

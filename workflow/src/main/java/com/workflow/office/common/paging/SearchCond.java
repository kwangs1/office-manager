package com.workflow.office.common.paging;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SearchCond extends PageRequest{
    private String searchType;
    private String keyword;
}

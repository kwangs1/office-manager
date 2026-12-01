package com.workflow.office.calendar.service;

import java.util.List;

import com.workflow.office.calendar.dto.CalendarDTO;

public interface CalendarService {

	List<CalendarDTO.Response> list();
	
	CalendarDTO.Response info(Integer calendarId);
	
	CalendarDTO.Response register(CalendarDTO.MasterCreateRequest requestDto);
	
	CalendarDTO.Response update(Integer calendarId, CalendarDTO.MasterUpdateRequest updateDto, Integer loginUserId, Integer loginDeptId);
	
	CalendarDTO.Response delYnUpdate(Integer calendarId, Integer modId, String delYn, Integer loginUserId, Integer loginDeptId);

	CalendarDTO.Response useYnUpdate(Integer calendarId, Integer modId, String useYn, Integer loginUserId, Integer loginDeptId);
	
}

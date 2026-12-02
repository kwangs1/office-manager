package com.workflow.office.schedule.service;

import java.time.LocalDateTime;
import java.util.List;

import com.workflow.office.schedule.dto.ScheduleDTO;

public interface ScheduleService {

    public List<ScheduleDTO.Response> list();
    
    public ScheduleDTO.Response info(Integer eventId);

    public ScheduleDTO.Response register(ScheduleDTO.CreateRequest dto);

    public ScheduleDTO.Response update(Integer eventId, ScheduleDTO.UpdateRequest dto);

    public ScheduleDTO.Response dateUpdate(Integer eventId, Integer modId, LocalDateTime startDt, LocalDateTime endDt);
}


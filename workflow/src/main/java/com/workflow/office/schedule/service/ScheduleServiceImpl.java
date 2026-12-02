package com.workflow.office.schedule.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.workflow.office.schedule.domain.Schedule;
import com.workflow.office.schedule.dto.ScheduleDTO;
import com.workflow.office.schedule.dto.ScheduleDTO.CreateRequest;
import com.workflow.office.schedule.dto.ScheduleDTO.Response;
import com.workflow.office.schedule.dto.ScheduleDTO.UpdateRequest;
import com.workflow.office.schedule.mapper.ScheduleMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl implements ScheduleService{

    private final ScheduleMapper mapper;
    
    @Override
    public List<ScheduleDTO.Response> list() {
        List<ScheduleDTO.Response> list = mapper.list();

        if (list == null || list.isEmpty()){
            list = new ArrayList<>();
        }
        return list;
    }

    @Override
    public ScheduleDTO.Response info(Integer eventId) {
        if (eventId == null) {
            throw new IllegalArgumentException("schedule.eventId.required");
        }
        Schedule info = mapper.info(eventId);
        if (info == null) {
            throw new IllegalArgumentException("common.err.not_found");
        }
        return new ScheduleDTO.Response(info);
    }

    @Override
    @Transactional
    public Response register(CreateRequest dto) {
        if (dto == null) {
            throw new IllegalArgumentException("schedule.createRequest.required");
        }
        Schedule schedule = dto.toEntity();
        schedule.validateEventCreate();

        if (mapper.register(dto) <= 0) {
            throw new IllegalArgumentException("common.err.server_error");
        }

        return info(schedule.getEventId());
    }

    @Override
    @Transactional
    public Response update(Integer eventId, UpdateRequest dto) {
        Schedule currentData = mapper.info(eventId);
        if (currentData == null) {
            throw new IllegalArgumentException("common.err.not_found");
        }
        currentData.validateEventUpdate(dto);

        if (mapper.update(dto) <= 0) {
            throw new IllegalArgumentException("common.err.server_error");
        }
        return new ScheduleDTO.Response(currentData);
    }

    @Override
    @Transactional
    public Response dateUpdate(Integer eventId, Integer modId, LocalDateTime startDt, LocalDateTime endDt) {
        Schedule currentData = mapper.info(eventId);
        if (currentData == null) {
            throw new IllegalArgumentException("common.err.not_found");
        }

        currentData.updateDate(startDt, endDt, modId);

        if (mapper.dateUpdate(currentData) <= 0) {
            throw new IllegalArgumentException("common.err.server_error");
        }
        return new ScheduleDTO.Response(currentData);        
    }

}

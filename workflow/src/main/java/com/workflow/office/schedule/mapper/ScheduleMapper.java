package com.workflow.office.schedule.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.workflow.office.schedule.domain.Schedule;
import com.workflow.office.schedule.dto.ScheduleDTO;
import com.workflow.office.schedule.dto.ScheduleDTO.CreateRequest;
import com.workflow.office.schedule.dto.ScheduleDTO.UpdateRequest;

@Mapper
public interface ScheduleMapper {

    public List<ScheduleDTO.Response> list();

    public Schedule info(Integer eventId);

    public int register(CreateRequest dto);

    public int update(UpdateRequest dto);

    public int dateUpdate(Schedule currentData);
}

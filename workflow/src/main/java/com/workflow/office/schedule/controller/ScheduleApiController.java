package com.workflow.office.schedule.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import org.springframework.context.MessageSource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.workflow.office.calendar.dto.CalendarDTO;
import com.workflow.office.global.response.ApiResult;
import com.workflow.office.schedule.dto.ScheduleDTO;
import com.workflow.office.schedule.service.ScheduleService;

import lombok.RequiredArgsConstructor;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/schedule")
public class ScheduleApiController {

    private final MessageSource messageSource;
    private final ScheduleService service;

    @GetMapping("/list")
    public ResponseEntity<ApiResult<List<ScheduleDTO.Response>>> getMethodName() {
        List<ScheduleDTO.Response> resDto = service.list();
        String msg = messageSource.getMessage("common.success",null,Locale.KOREA);
        return ResponseEntity.ok(ApiResult.success(msg, resDto));
    }
    
    @GetMapping("/{eventId}")
    public ResponseEntity<ApiResult<ScheduleDTO.Response>> info(@PathVariable("eventId") Integer eventId) {
        ScheduleDTO.Response resDto = service.info(eventId);
        String msg = messageSource.getMessage("common.success",null,Locale.KOREA);
        return ResponseEntity.ok(ApiResult.success(msg, resDto));
    }
    
    @PostMapping
    public ResponseEntity<ApiResult<ScheduleDTO.Response>> register(@RequestBody ScheduleDTO.CreateRequest dto){
        ScheduleDTO.Response resDto = service.register(dto);
        String msg = messageSource.getMessage("common.success",null,Locale.KOREA);
        return ResponseEntity.ok(ApiResult.success(msg, resDto));       
    }

    @PatchMapping("/{eventId}/{modId}")
    public ResponseEntity<ApiResult<ScheduleDTO.Response>> update(
        @PathVariable("eventId") Integer eventId,
        @RequestBody ScheduleDTO.UpdateRequest dto
    ){
        ScheduleDTO.Response resDto = service.update(eventId, dto);
        String msg = messageSource.getMessage("common.success",null,Locale.KOREA);
        return ResponseEntity.ok(ApiResult.success(msg, resDto));
    }

    @PatchMapping("/{eventId}/{modId}/dateUpdate")
    public ResponseEntity<ApiResult<ScheduleDTO.Response>> dateUpdate(
        @PathVariable("eventId") Integer eventId,
        @PathVariable("modId") Integer modId,
        @PathVariable("startDt") LocalDateTime startDt,
        @PathVariable("endDt") LocalDateTime endDt
    ){
        ScheduleDTO.Response resDto = service.dateUpdate(eventId, modId, startDt, endDt);
        String msg = messageSource.getMessage("common.success",null,Locale.KOREA);
		return ResponseEntity.ok(ApiResult.success(msg, resDto));  
    }
}

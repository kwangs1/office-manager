package com.workflow.office.schedule.domain;

import java.time.LocalDateTime;

import com.workflow.office.schedule.dto.ScheduleDTO;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Schedule {
	private Integer eventId;
	private Integer calMasterId;
	private String title;
	private String content;
	private LocalDateTime startDt;
	private LocalDateTime endDt;
	private String allDayYn;
	private String colorCode;
	private String isRepeat;
	private String repeatType;
	private LocalDateTime repeatEndDt;
	private Integer regId;
	private LocalDateTime regDt;
	private Integer modId;
	private LocalDateTime modDt;

    @Builder
    public Schedule(Integer calMasterId, String title, String content, LocalDateTime startDt,LocalDateTime endDt, 
        String allDayYn, String colorCode, String isRepeat, String repeatType, LocalDateTime repeatEndDt, Integer regId, LocalDateTime regDt){
        this.calMasterId = calMasterId;
        this.title = title;
        this.content = content;
        this.startDt = startDt;
        this.endDt = endDt;
        this.allDayYn = (allDayYn != null && !allDayYn.isBlank()) ? allDayYn : "N";
        this.colorCode = colorCode;
        this.isRepeat = (isRepeat != null && !isRepeat.isBlank()) ? isRepeat : "N";
        this.repeatType = (repeatType != null && !repeatType.isBlank()) ? repeatType : "NONE";
        this.repeatEndDt = repeatEndDt;
        this.regId = regId;
        this.regDt = LocalDateTime.now();
    }
    public void validateEventCreate(){
        if(this.calMasterId == null){
            throw new IllegalArgumentException("schedule.calId.required");
        }
        if(this.title == null || this.title.isBlank()){
            throw new IllegalArgumentException("schedule.title.required");
        }
        if(this.startDt != null && this.endDt != null && this.endDt.isBefore(this.startDt)){
            throw new IllegalArgumentException("schedule.endDt.beforeStart");
        }
        if("Y".equals(this.isRepeat)){
            validateRepeatRule(this.startDt, this.repeatType, this.repeatEndDt);
        }else if (!"N".equals(this.isRepeat)) {
            throw new IllegalArgumentException("schedule.isRepeat.invalid");
        }
    }

    public void validateEventUpdate(ScheduleDTO.UpdateRequest request){
        if (request == null) {
            throw new IllegalArgumentException("schedule.updateRequest.required");
        }
        if (request.getEventId() == null) {
            throw new IllegalArgumentException("schedule.eventId.required");
        }
        if(request.getTitle() == null || request.getTitle().isBlank()){
            throw new IllegalArgumentException("schedule.title.required");
        }
        if(request.getStartDt() != null && request.getEndDt() != null && request.getEndDt().isBefore(request.getStartDt())){
            throw new IllegalArgumentException("schedule.endDt.beforeStart");
        }

        String nextIsRepeat = (request.getIsRepeat() != null && !request.getIsRepeat().isBlank())? request.getIsRepeat() : "N";
        String nextRepeatType = (request.getRepeatType() != null && !request.getRepeatType().isBlank())? request.getRepeatType() : "NONE";
        if("Y".equals(nextIsRepeat)){
            validateRepeatRule(request.getStartDt(), nextRepeatType, request.getRepeatEndDt());
        }else if (!"N".equals(nextIsRepeat)) {
            throw new IllegalArgumentException("schedule.isRepeat.invalid");
        }else{
            nextRepeatType = "NONE";
        }

        this.calMasterId = request.getCalMasterId();
        this.title = request.getTitle();
        this.content = request.getContent();
        this.startDt = request.getStartDt();
        this.endDt = request.getEndDt();
        this.allDayYn = (request.getAllDayYn() != null && !request.getAllDayYn().isBlank()) ? request.getAllDayYn() : "N";
        this.colorCode = request.getColorCode();
        this.isRepeat = nextIsRepeat;
        this.repeatType = nextRepeatType;
        this.repeatEndDt = "Y".equals(nextIsRepeat) ? request.getRepeatEndDt() : null;
        this.modId = request.getModId();
        this.modDt = LocalDateTime.now();
    }

    public void updateDate(LocalDateTime newStartDt, LocalDateTime newEndDt, Integer modId) {
        if (newStartDt != null && newEndDt != null && newEndDt.isBefore(newStartDt)) {
            throw new IllegalArgumentException("schedule.endDt.beforeStart");
        }
        if ("Y".equals(this.isRepeat)) {
            validateRepeatRule(newStartDt, this.repeatType, this.repeatEndDt);
        }
        this.startDt = newStartDt;
        this.endDt = newEndDt;
        this.modId = modId;
        this.modDt = LocalDateTime.now();
    }

    public void validateRepeatRule(LocalDateTime targetStartDt, String targetRepeatType, LocalDateTime targetRepeatEndDt){
        if(targetRepeatType == null || targetRepeatType.isBlank() || "NONE".equals(targetRepeatType)){
            throw new IllegalArgumentException("schedule.repeatType.required");
        }
        if(targetRepeatEndDt == null){
            throw new IllegalArgumentException("schedule.repeatEndDt.required");
        }
        if(targetStartDt != null && targetRepeatEndDt.isBefore(targetStartDt)){
            throw new IllegalArgumentException("schedule.repeatEndDt.beforeStart");
        }
    }
}

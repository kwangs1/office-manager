package com.workflow.office.schedule.dto;

import java.time.LocalDateTime;

import com.workflow.office.schedule.domain.Schedule;

import lombok.Getter;
import lombok.NoArgsConstructor;

public class ScheduleDTO {

    @Getter
    @NoArgsConstructor
    public static class CreateRequest{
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

        public Schedule toEntity(){
            return Schedule.builder()
                        .calMasterId(calMasterId)
                        .title(title)
                        .content(content)
                        .startDt(startDt)
                        .endDt(endDt)
                        .allDayYn(allDayYn)
                        .colorCode(colorCode)
                        .isRepeat(isRepeat)
                        .repeatType(repeatType)
                        .repeatEndDt(repeatEndDt)
                        .regId(regId)
                        .build();
        }
    }

    @Getter
    @NoArgsConstructor
    public static class UpdateRequest{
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
        private Integer modId;
    }

    @Getter
    public static class Response{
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

        public Response(Schedule schedule){
            this.eventId = schedule.getEventId();
            this.calMasterId = schedule.getCalMasterId();
            this.title = schedule.getTitle();
            this.content = schedule.getContent();
            this.startDt = schedule.getStartDt();
            this.endDt = schedule.getEndDt();
            this.allDayYn = schedule.getAllDayYn();
            this.colorCode = schedule.getColorCode();
            this.isRepeat = schedule.getIsRepeat();
            this.repeatType = schedule.getRepeatType();
            this.repeatEndDt = schedule.getRepeatEndDt();
            this.regId = schedule.getRegId();         
        }
    }
}

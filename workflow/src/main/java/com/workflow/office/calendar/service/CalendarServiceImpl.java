package com.workflow.office.calendar.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.workflow.office.calendar.domain.CalendarMaster;
import com.workflow.office.calendar.domain.CalendarShare;
import com.workflow.office.calendar.dto.CalendarDTO;
import com.workflow.office.calendar.mapper.CalendarMapper;
import com.workflow.office.global.response.dto.DataNotFoundException;
import com.workflow.office.org.dept.service.DeptService;
import com.workflow.office.user.service.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor 
public class CalendarServiceImpl implements CalendarService{

	private final CalendarMapper calendarMapper;
	private final UserService userService;
	private final DeptService deptService;

	@Override
	public List<CalendarDTO.Response> list() {
		List<CalendarMaster> calList = calendarMapper.list();
		if (calList == null || calList.isEmpty()) {
			return new ArrayList<>();
		}

		List<Integer> masterIds = new ArrayList<>();
		for (CalendarMaster master : calList) {
			if (master.getCalMasterId() != null){
				masterIds.add(master.getCalMasterId());
			}		
		}
		Map<Integer, List<CalendarDTO.ShareResponse>> shareMap = new HashMap<>();
		if (!masterIds.isEmpty()){
			List<CalendarShare> allShares = calendarMapper.findShareListByMasterIds(masterIds);
			if (allShares != null){
				for(CalendarShare share : allShares){
					CalendarDTO.ShareResponse shareResponse = toShareResponse(share);
					List<CalendarDTO.ShareResponse> list = shareMap.get(share.getCalMasterId());
					if (list == null){
						list = new ArrayList<>();
						shareMap.put(share.getCalMasterId(), list);
					}
					list.add(shareResponse);
				}
			}
		}

		List<CalendarDTO.Response> result = new ArrayList<>();
		for (CalendarMaster master : calList){
			List<CalendarDTO.ShareResponse> shares = shareMap.get(master.getCalMasterId());
			if (shares == null){
				shares = new ArrayList<>();
			}
			result.add(new CalendarDTO.Response(master, shares));
		}
		
		return result;
	}

	@Override
	public CalendarDTO.Response info(Integer calendarId) {
		if (calendarId == null) {
			throw new IllegalArgumentException("calendar.not.found");
		}
		CalendarMaster info = calendarMapper.info(calendarId);
		if (info == null) {
			throw new DataNotFoundException("calendar.not.found");
		}

		String ownerNm = resolveOwnerName(info);

		List<CalendarShare> shareList = calendarMapper.findShareMasterId(calendarId);
		List<CalendarDTO.ShareResponse> shareResponseList = new ArrayList<>();
		if (shareList != null){
			for (CalendarShare share : shareList) {
				shareResponseList.add(toShareResponse(share));
			}
		}

		CalendarDTO.Response response = new CalendarDTO.Response(info, shareResponseList);
		response.setOwnerName(ownerNm);
		return response;
	}

	@Override
	@Transactional
	public CalendarDTO.Response register(CalendarDTO.MasterCreateRequest requestDto) {
		if (requestDto == null){
			throw new IllegalArgumentException("common.invalid.param");
		}

		CalendarMaster master = requestDto.toEntity();
		master.validateCalendarCreate();
		
		if (calendarMapper.register(master) <= 0) {
			throw new IllegalStateException("common.err.server_error");
		} 
		
		saveShareList(master.getCalMasterId(), master.getRegId(), requestDto.getShareList());
		return info(master.getCalMasterId());
	}

	@Override
	@Transactional
	public CalendarDTO.Response update(Integer calendarId, CalendarDTO.MasterUpdateRequest updateDto, Integer loginUserId, Integer loginDeptId) {
		if (calendarId == null) {
			throw new IllegalArgumentException("calendar.not.found");
		}
		if (updateDto == null) {
			throw new IllegalArgumentException("common.invalid.param");
		}

		CalendarMaster currentData = calendarMapper.findById(calendarId);
		if (currentData == null) {
			throw new DataNotFoundException("calendar.not.found");
		}
		currentData.validateManagePermission(loginUserId, loginDeptId);
		currentData.updateMaster(updateDto);
		
		if (calendarMapper.update(currentData) <= 0) {
			throw new IllegalStateException("common.err.server_error");
		}
		
		calendarMapper.deleteShareByMasterId(calendarId);
		saveShareList(calendarId, updateDto.getModId(), updateDto.getShareList());

		return info(calendarId);
	}

	@Override
	@Transactional
	public CalendarDTO.Response delYnUpdate(Integer calendarId, Integer modId, String delYn, Integer loginUserId, Integer loginDeptId) {
		if (calendarId == null) {
			throw new IllegalArgumentException("calendar.not.found");
		}
		CalendarMaster currentData = calendarMapper.findById(calendarId);
		if (currentData == null) {
			throw new DataNotFoundException("calendar.not.found");
		}
		
		currentData.validateManagePermission(loginUserId, loginDeptId);
		currentData.changeDelYn(delYn, modId);
		if (calendarMapper.delYnUpdate(currentData) <= 0) {
			throw new IllegalStateException("common.err.server_error");
		}
		calendarMapper.deleteShareByMasterId(calendarId);
		return new CalendarDTO.Response(currentData);
	}

	@Override
	@Transactional
	public CalendarDTO.Response useYnUpdate(Integer calendarId, Integer modId, String useYn, Integer loginUserId, Integer loginDeptId){
		if (calendarId == null) {
			throw new IllegalArgumentException("calendar.not.found");
		}
		CalendarMaster currentData = calendarMapper.findById(calendarId);
		if (currentData == null) {
			throw new DataNotFoundException("calendar.not.found");
		}
		currentData.validateManagePermission(loginUserId, loginDeptId);
		currentData.changeUseYn(useYn, modId);
		if (calendarMapper.useYnUpdate(currentData) <= 0) {
			throw new IllegalStateException("common.err.server_error");
		}
		return new CalendarDTO.Response(currentData);					
	}
	
	private String resolveOwnerName(CalendarMaster master) {
		if ("DEPT".equals(master.getCalType())) {
			return deptService.getDeptName(master.getDeptId());
		}
		if ("PERSONAL".equals(master.getCalType())) {
			return userService.getUserName(master.getOwnerId());
		}
		return null;
	}

	private void saveShareList(Integer calMasterId, Integer actorId, List<CalendarDTO.ShareCreateRequest> shareList){
		if (shareList == null || shareList.isEmpty()){
			return;
		}
		for (CalendarDTO.ShareCreateRequest shareDto : shareList){
			CalendarShare share = CalendarShare.from(calMasterId, actorId, shareDto);
			calendarMapper.insertShare(share);
		}
	}
	private CalendarDTO.ShareResponse toShareResponse(CalendarShare share){
		String name;
		if ("USER".equals(share.getTargetType())){
			name = userService.getUserName(share.getTargetId());
		} else {
			name = deptService.getDeptName(share.getTargetId());
		}
		return new CalendarDTO.ShareResponse(share, name);
	}
}

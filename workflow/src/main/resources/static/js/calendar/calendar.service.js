// paging
const PAGE_SIZE = 5;
let limitState = { // 섹션별
	dept: 5,
	my: 5,
	shared: 5
}

let cachedCals = { // 전역 데이터 보관용
	dept: [],
	my: [],
	shared: []
}

const CalendarService = {
	save : async function() {
		const calNameInput = document.getElementById('calName');
		if (!calNameInput.checkValidity()) {
			calNameInput.reportValidity();
			return;
		}

		const data = this.collectCalendarData('write');
		const result = await CalendarAPI.save(data);

		if (result) {
			ModalManager.close('MasterModal');
			alert("캘린더가 등록되었습니다.");
			this.initList();
		}		
	},
	
	getAuthData: function(row, prefix) {
		return {
			targetId: parseInt(row.getAttribute('data-id')),
			targetType: row.getAttribute('data-type'),
			read_auth: row.querySelector(`.${prefix}-read`)?.checked ? 'Y' : '',
			write_auth: row.querySelector(`.${prefix}-write`)?.checked ? 'Y' : '',
			modify_auth: row.querySelector(`.${prefix}-modify`)?.checked ? 'Y' : ''		
		}		
	},
	
	collectCalendarData: function(type, jsonData={}) {
		const calNameInput = type === 'write' ?document.getElementById('calName') : document.getElementById('info-calName');
		const calType = document.querySelector('input[name="calType"]:checked')?.value;
		let finalOwnerId = null;
		let finalDeptId = null;

		if (calType === 'PERSONAL') {
			finalOwnerId = loginUserId;
		} else {
			finalDeptId = logindeptId;
		}

		const shareList = [];

		document.querySelectorAll('.share-user-item').forEach(row => {
		    shareList.push(this.getAuthData(row, 'user'));
		},this);

		document.querySelectorAll('.share-dept-item').forEach(row => {
		    shareList.push(this.getAuthData(row, 'dept'));
		},this);
		
		const commonData = {
			calName: calNameInput.value.trim(),
			calType: calType,
			shareList: shareList
		}
		if(type === 'write'){
			return {
				...commonData,
				ownerId: finalOwnerId,
				deptId: finalDeptId,
				regId: loginUserId
			};			
		}else{
			return {
				...commonData,
				modId: loginUserId,
				useYn : jsonData.useYn,
				delYn : jsonData.delYn
			};
		}
	},
	
	initList: async function() {
		const res = await CalendarAPI.list();

		if (res && res.data) {
			cachedCals.my = res.data.filter(cal => cal.calType === 'PERSONAL' && cal.ownerId === loginUserId);
			cachedCals.dept = res.data.filter(cal => cal.calType === 'DEPT' && cal.deptId === logindeptId);
			cachedCals.shared = res.data.filter(cal => {
				if (cal.ownerId === loginUserId) return false;
				
				const isSharedToMe = cal.shareList.some(share => {
					if (share.targetType === 'USER') {
						return share.targetId === loginUserId;
					} else if (share.targetType === 'DEPT') {
						return share.targetId === logindeptId;
					}
					return false;
				});
				return isSharedToMe;
			});
			this.renderAll();
		}		
	},

	renderAll: function(){
		this.renderSection('dept', $('.master-dept-list'), $('#deptMoreBtn'), $('#deptCloseBtn'));
		this.renderSection('my', $('.master-list'), $('#myMoreBtn'), $('#myCloseBtn'));
		this.renderSection('shared', $('.share-list'), $('#sharedMoreBtn'), $('#sharedCloseBtn'));
	},

	renderSection: function(type, $container, $moreBtn, $closeBtn){
		const allItems = cachedCals[type];
		const currentLimit = limitState[type];

		const visibleItems = allItems.slice(0, currentLimit);
		console.log("visibleItems", visibleItems)
		CalendarRender.MasterRender($container, visibleItems);

		if(allItems.length > currentLimit) {
			$moreBtn.show();
		}else{
			$moreBtn.hide();
		}
		
		if(currentLimit > PAGE_SIZE){
			$closeBtn.show();
		}else{
			$closeBtn.hide();
		}
	},

	increaseLimit: function(type){
		limitState[type] += PAGE_SIZE;
		this.renderAll();
	},
	
	resetLimit: function(type){
		limitState[type] = PAGE_SIZE;
		this.renderAll();
	},

	getInfo: async function(id, isEditMode) {
		const res = await CalendarAPI.info(id);
		if (res && res.data) {
			CalendarRender.MasterInfoRender(res.data, isEditMode);
		}
		
	},
	
	update: async function(id, jsonData) {
		const data = this.collectCalendarData('update', jsonData);
		const result = await CalendarAPI.update(id, data);
		
		if(result){
			this.getInfo(id, false);
			alert("캘린더정보가 수정되었습니다.");
			this.initList();
		};
	},

	delete: async function(id, loginUserId, delYn) {
		const result = await CalendarAPI.delete(id, loginUserId, delYn);
		if(result){
			ModalManager.close('MasterInfoModal');
			alert("캘린더정보가 수정되었습니다.");
			this.initList();
		}
	},

	activeUpdate: async function(id, loginUserId, useYn) {
		const result = await CalendarAPI.activeUpdate(id, loginUserId, useYn);
		if(result){
			ModalManager.close('MasterInfoModal');
			alert("캘린더정보가 수정되었습니다.");
			this.initList();
		}
	},
	// 더보기 버튼 이벤트 바인딩.
	bindEvents: function() {
        // 부서 캘린더 버튼
        $(document).on('click', '#deptMoreBtn', () => this.increaseLimit('dept'));
        $(document).on('click', '#deptCloseBtn', () => this.resetLimit('dept'));

        // 나의 캘린더 버튼
        $(document).on('click', '#myMoreBtn', () => this.increaseLimit('my'));
        $(document).on('click', '#myCloseBtn', () => this.resetLimit('my'));

        // 공유 캘린더 버튼
        $(document).on('click', '#sharedMoreBtn', () => this.increaseLimit('shared'));
        $(document).on('click', '#sharedCloseBtn', () => this.resetLimit('shared'));
    }
}
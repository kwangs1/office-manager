const CalendarAPI = {
	save: async (data) => {
		return await callApi("/api/calendars", "POST", data);
	},
	
	list: async () => {
		return await callApi("/api/calendars/list", "GET");
	},
	
	info: async (id) => {
		return await callApi(`/api/calendars/${id}`,"GET");
	},
	
	update: async (id, data) => {
		return await callApi(`/api/calendars/${id}`, "PATCH", data);
	},

	delete: async (id, modId, delYn) => {
		return await callApi(`/api/calendars/${id}/delete/${modId}/${delYn}`, "PATCH");
	},

	activeUpdate: async (id, modId, useYn) => {
		return await callApi(`/api/calendars/${id}/active/${modId}/${useYn}`, "PATCH");
	}
}
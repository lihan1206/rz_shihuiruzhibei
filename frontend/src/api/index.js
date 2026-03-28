import http from "./http";

export const authApi = {
  login: (payload) => http.post("/auth/login", payload),
  me: () => http.get("/auth/me")
};

export const dashboardApi = {
  overview: () => http.get("/dashboard/overview")
};

export const materialApi = {
  list: () => http.get("/materials"),
  create: (payload) => http.post("/materials", payload),
  update: (id, payload) => http.put(`/materials/${id}`, payload),
  remove: (id) => http.delete(`/materials/${id}`)
};

export const prepApi = {
  taskList: () => http.get("/preparations/tasks"),
  createTask: (payload) => http.post("/preparations/tasks", payload),
  updateTask: (id, payload) => http.put(`/preparations/tasks/${id}`, payload),
  removeTask: (id) => http.delete(`/preparations/tasks/${id}`),
  logList: () => http.get("/preparations/logs"),
  createLog: (payload) => http.post("/preparations/logs", payload),
  updateLog: (id, payload) => http.put(`/preparations/logs/${id}`, payload),
  removeLog: (id) => http.delete(`/preparations/logs/${id}`)
};

export const tankApi = {
  list: () => http.get("/tanks"),
  create: (payload) => http.post("/tanks", payload),
  update: (id, payload) => http.put(`/tanks/${id}`, payload),
  remove: (id) => http.delete(`/tanks/${id}`)
};

export const addApi = {
  taskList: () => http.get("/additions/tasks"),
  createTask: (payload) => http.post("/additions/tasks", payload),
  updateTask: (id, payload) => http.put(`/additions/tasks/${id}`, payload),
  removeTask: (id) => http.delete(`/additions/tasks/${id}`),
  logList: () => http.get("/additions/logs"),
  createLog: (payload) => http.post("/additions/logs", payload),
  updateLog: (id, payload) => http.put(`/additions/logs/${id}`, payload),
  removeLog: (id) => http.delete(`/additions/logs/${id}`)
};

export const reportApi = {
  summary: () => http.get("/reports/summary"),
  exportFile: (type) =>
    http.get(`/reports/export?type=${type}`, {
      responseType: "blob"
    })
};

export const userApi = {
  list: () => http.get("/users"),
  create: (payload) => http.post("/users", payload),
  update: (id, payload) => http.put(`/users/${id}`, payload),
  remove: (id) => http.delete(`/users/${id}`)
};


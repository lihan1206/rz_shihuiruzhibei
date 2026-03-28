import axios from "axios";
import { ElNotification } from "element-plus";
import { useAuthStore } from "../stores/auth";

const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || "/api",
  timeout: 15000
});

http.interceptors.request.use((config) => {
  const auth = useAuthStore();
  if (auth.token) {
    config.headers.Authorization = `Bearer ${auth.token}`;
  }
  return config;
});

http.interceptors.response.use(
  (resp) => resp,
  (error) => {
    const auth = useAuthStore();
    const msg = error?.response?.data?.message || "服务连接失败，请稍后重试";
    if (error?.response?.status === 401) {
      auth.logout();
    }
    ElNotification({
      title: "操作提醒",
      message: msg,
      type: "error",
      duration: 2800
    });
    return Promise.reject(error);
  }
);

export default http;


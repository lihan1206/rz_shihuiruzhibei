import { defineStore } from "pinia";
import { authApi } from "../api";

export const useAuthStore = defineStore("rz-auth", {
  state: () => ({
    token: localStorage.getItem("rz-token") || "",
    profile: JSON.parse(localStorage.getItem("rz-profile") || "null")
  }),
  getters: {
    isLogin: (state) => Boolean(state.token),
    isAdmin: (state) => state.profile?.role === "ADMIN"
  },
  actions: {
    async login(payload) {
      const { data } = await authApi.login(payload);
      this.token = data.data.token;
      this.profile = {
        username: data.data.username,
        displayName: data.data.displayName,
        role: data.data.role
      };
      localStorage.setItem("rz-token", this.token);
      localStorage.setItem("rz-profile", JSON.stringify(this.profile));
    },
    async loadMe() {
      if (!this.token) return;
      const { data } = await authApi.me();
      this.profile = data.data;
      localStorage.setItem("rz-profile", JSON.stringify(this.profile));
    },
    logout() {
      this.token = "";
      this.profile = null;
      localStorage.removeItem("rz-token");
      localStorage.removeItem("rz-profile");
      if (location.pathname !== "/login") {
        location.href = "/login";
      }
    }
  }
});


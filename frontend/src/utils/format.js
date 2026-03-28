import dayjs from "dayjs";

export function fmtTime(value) {
  if (!value) return "-";
  return dayjs(value).format("YYYY-MM-DD HH:mm");
}

export function toApiTime(value) {
  if (!value) return "";
  return dayjs(value).format("YYYY-MM-DDTHH:mm:ss");
}

export function taskStateLabel(state) {
  return {
    PENDING: "待执行",
    IN_PROGRESS: "执行中",
    COMPLETED: "已完成"
  }[state] || state;
}

export function tankStateLabel(state) {
  return {
    NORMAL: "正常",
    WARNING: "预警",
    FULL: "接近满罐"
  }[state] || state;
}

export function roleLabel(role) {
  return {
    ADMIN: "管理员",
    OPERATOR: "操作员"
  }[role] || role;
}

export function stateTagType(state) {
  return {
    PENDING: "info",
    IN_PROGRESS: "warning",
    COMPLETED: "success",
    NORMAL: "success",
    WARNING: "warning",
    FULL: "danger",
    ADMIN: "danger",
    OPERATOR: "primary"
  }[state] || "info";
}

export function numText(value, suffix = "") {
  if (value === null || value === undefined || value === "") return "-";
  return `${value}${suffix}`;
}

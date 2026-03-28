import { z } from "zod";
import { ElMessage } from "element-plus";

export { z };

export function checkSchema(schema, data) {
  const res = schema.safeParse(data);
  if (!res.success) {
    ElMessage.warning(res.error.issues[0]?.message || "表单内容不完整");
    return false;
  }
  return true;
}


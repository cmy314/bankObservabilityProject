import { gatewayPost } from "./index.js";

/** 当前会话手机号（登录后写入 bank_username） */
export function riskOperatorPhone() {
  return localStorage.getItem("bank_username") || "";
}

/** 风控管理类接口统一附带 operatorPhone，由服务端校验管理员 */
export function riskAdminPost(path, body = {}) {
  return gatewayPost("risk", path, { ...body, operatorPhone: riskOperatorPhone() });
}

import axios from "axios";

export const GATEWAY = "http://localhost:8080";

/**
 * 登录会话中的业务客户号（users.user_id，10 位数字）。localStorage key：bank_user_id。
 * @returns {string | null}
 */
export function getBizUserId() {
  const s = localStorage.getItem("bank_user_id");
  if (s == null || s === "") {
    return null;
  }
  const t = String(s).trim();
  if (/^\d{10}$/.test(t)) {
    return t;
  }
  return null;
}

export function parseBody(data) {
  if (data == null) {
    return data;
  }
  if (typeof data === "string") {
    try {
      return JSON.parse(data);
    } catch {
      return data;
    }
  }
  return data;
}

function pickMessageFromObject(obj) {
  if (!obj || typeof obj !== "object") {
    return null;
  }
  if (obj.message) {
    return String(obj.message);
  }
  const errs = obj.errors;
  if (Array.isArray(errs) && errs.length) {
    const f = errs[0];
    if (f?.defaultMessage) {
      return String(f.defaultMessage);
    }
  }
  return null;
}

/**
 * 从网关 / 各服务返回的 body 中取出可读说明（4xx/5xx 时 axios 会走 reject，body 在 response.data）
 */
function extractErrorMessageFromResponseData(raw) {
  const parsed = parseBody(raw);
  if (typeof parsed === "string") {
    return parsed || "请求失败";
  }
  return pickMessageFromObject(parsed) || (parsed ? JSON.stringify(parsed) : "请求失败");
}

/**
 * 统一经 Gateway 代理调用各微服务（避免浏览器直连多端口 CORS 问题）。
 * 4xx/5xx 时抛出带业务 message 的 Error，便于页面上直接展示原因。
 */
export async function gatewayPost(service, path, body = {}) {
  try {
    const res = await axios.post(`${GATEWAY}/api/request`, body, {
      params: { service, path, method: "POST" },
      headers: { "Content-Type": "application/json" }
    });
    return parseBody(res.data);
  } catch (e) {
    if (e.response) {
      const text = extractErrorMessageFromResponseData(e.response.data);
      const err = new Error(text);
      err.status = e.response.status;
      err.data = parseBody(e.response.data);
      throw err;
    }
    const err = new Error(e?.message || "网络异常，请检查网络与 Gateway");
    err.cause = e;
    throw err;
  }
}

/** @deprecated 使用 gatewayPost */
export const requestByGateway = gatewayPost;

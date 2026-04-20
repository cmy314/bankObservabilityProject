import axios from "axios";

const GATEWAY = "http://localhost:8080";

function parseBody(data) {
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

/**
 * 统一经 Gateway 代理调用各微服务（避免浏览器直连多端口 CORS 问题）。
 */
export async function gatewayPost(service, path, body = {}) {
  const res = await axios.post(`${GATEWAY}/api/request`, body, {
    params: { service, path, method: "POST" },
    headers: { "Content-Type": "application/json" }
  });
  return parseBody(res.data);
}

/** @deprecated 使用 gatewayPost */
export const requestByGateway = gatewayPost;

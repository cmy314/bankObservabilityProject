import axios from "axios";
import { parseBody, GATEWAY } from "./index.js";

const DB_TOKEN = "db_admin_token";

/**
 * 经 Gateway 调用 db-admin-service；需配置网关转发 X-Db-Admin-Token
 */
export function getDbAdminToken() {
  return sessionStorage.getItem(DB_TOKEN) || "";
}

export function setDbAdminToken(token) {
  if (token) {
    sessionStorage.setItem(DB_TOKEN, token);
  } else {
    sessionStorage.removeItem(DB_TOKEN);
  }
}

function pickMessage(obj) {
  if (obj && typeof obj === "object" && obj.message) {
    return String(obj.message);
  }
  return null;
}

export async function dbAdminCall(path, body = {}) {
  const token = getDbAdminToken();
  const isLogin = path === "/db/login";
  try {
    const res = await axios.post(`${GATEWAY}/api/request`, body, {
      params: { service: "dbadmin", path, method: "POST" },
      headers: {
        "Content-Type": "application/json",
        ...(isLogin || !token ? {} : { "X-Db-Admin-Token": token })
      }
    });
    return parseBody(res.data);
  } catch (e) {
    if (e.response) {
      const d = parseBody(e.response.data);
      const msg = pickMessage(d) || (typeof d === "string" ? d : e.message);
      const err = new Error(msg);
      err.status = e.response.status;
      err.data = d;
      throw err;
    }
    throw e;
  }
}

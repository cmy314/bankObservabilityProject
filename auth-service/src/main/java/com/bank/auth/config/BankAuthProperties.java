package com.bank.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "bank")
public class BankAuthProperties {
    /**
     * 管理员手机号（与登录手机号一致），拥有风控菜单等权限。
     */
    private List<String> adminPhones = new ArrayList<>();

    public List<String> getAdminPhones() {
        return adminPhones;
    }

    public void setAdminPhones(List<String> adminPhones) {
        this.adminPhones = adminPhones;
    }

    public boolean isAdminPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return false;
        }
        String p = phone.trim();
        return adminPhones.stream().anyMatch(a -> a != null && a.trim().equals(p));
    }
}

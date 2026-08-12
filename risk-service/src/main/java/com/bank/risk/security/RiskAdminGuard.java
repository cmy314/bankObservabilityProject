package com.bank.risk.security;

import com.bank.risk.config.BankRiskProperties;
import org.springframework.stereotype.Component;

@Component
public class RiskAdminGuard {
    private final BankRiskProperties props;

    public RiskAdminGuard(BankRiskProperties props) {
        this.props = props;
    }

    public void assertAdmin(String operatorPhone) {
        if (!props.isAdminPhone(operatorPhone)) {
            throw new IllegalArgumentException("无管理员权限（需在 risk-service 配置 bank.admin-phones）");
        }
    }
}

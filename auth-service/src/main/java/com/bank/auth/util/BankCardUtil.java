package com.bank.auth.util;

import java.security.SecureRandom;

public final class BankCardUtil {
    private static final SecureRandom RANDOM = new SecureRandom();

    private BankCardUtil() {}

    /** 生成指定位数的数字卡号（首位 1–9，避免过短前导零语义问题）。 */
    public static String randomNumericCard(int digits) {
        if (digits < 12 || digits > 19) {
            throw new IllegalArgumentException("卡号位数应在 12~19 之间");
        }
        StringBuilder sb = new StringBuilder(digits);
        sb.append(1 + RANDOM.nextInt(9));
        for (int i = 1; i < digits; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }

    public static String normalizeCardNo(String cardNo) {
        if (cardNo == null) {
            return "";
        }
        String s = cardNo.replace(" ", "");
        if (!s.matches("\\d+")) {
            throw new IllegalArgumentException("卡号只能包含数字");
        }
        return s;
    }
}

package com.example.datn_su26.util;

import java.util.List;

public final class HoanTienOptions {

    public static final String WALLET = "Hoàn vào ví nội bộ";
    public static final String CASH = "Hoàn tiền mặt tại cửa hàng";
    public static final String BANK_ACCOUNT = "Hoàn qua tài khoản ngân hàng";
    public static final List<String> METHODS = List.of(WALLET, CASH, BANK_ACCOUNT);

    private HoanTienOptions() {
    }

    public static boolean isValidMethod(String method) {
        return method != null && METHODS.contains(method);
    }

    public static String normalizeMethod(String method) {
        return isValidMethod(method) ? method : WALLET;
    }
}

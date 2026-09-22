package com.example.datn_su26.util;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ThanhToanOptions {

    public static final String CASH = "TIEN_MAT";
    public static final String QR_CODE = "QR_CODE";
    public static final String WALLET = "VI_DIEN_TU";

    public static final String UNPAID = "CHUA_THANH_TOAN";
    public static final String PENDING = "CHO_THANH_TOAN";
    public static final String PAID = "DA_THANH_TOAN";
    public static final String CANCELLED = "DA_HUY";
    public static final String REFUNDED = "DA_HOAN_TIEN";

    public static final Map<String, String> METHODS = createMethods();
    public static final Map<String, String> ONLINE_METHODS = createOnlineMethods();
    public static final Map<String, String> STATUSES = createStatuses();

    private ThanhToanOptions() {
    }

    public static boolean isValidMethod(String method) {
        return method != null && METHODS.containsKey(method);
    }

    public static boolean isValidOnlineMethod(String method) {
        return method != null && ONLINE_METHODS.containsKey(method);
    }

    public static String normalizeMethod(String method) {
        return isValidMethod(method) ? method : CASH;
    }

    public static String normalizeOnlineMethod(String method) {
        return isValidOnlineMethod(method) ? method : CASH;
    }

    public static String getMethodLabel(String method) {
        return METHODS.getOrDefault(method, "Không xác định");
    }

    public static String getOnlineMethodLabel(String method) {
        return ONLINE_METHODS.getOrDefault(method, "Không xác định");
    }

    public static String getStatusLabel(String status) {
        return STATUSES.getOrDefault(status, "Không xác định");
    }

    public static boolean isOnlineMethod(String method) {
        return QR_CODE.equals(method);
    }

    private static Map<String, String> createMethods() {
        Map<String, String> methods = new LinkedHashMap<>();
        methods.put(CASH, "Trả bằng tiền mặt");
        methods.put(QR_CODE, "Quét mã QR");
        return Collections.unmodifiableMap(methods);
    }

    private static Map<String, String> createOnlineMethods() {
        Map<String, String> methods = new LinkedHashMap<>();
        methods.put(CASH, "Thanh toán khi nhận hàng");
        methods.put(QR_CODE, "Thanh toán QR");
        return Collections.unmodifiableMap(methods);
    }

    private static Map<String, String> createStatuses() {
        Map<String, String> statuses = new LinkedHashMap<>();
        statuses.put(UNPAID, "Chưa thanh toán");
        statuses.put(PENDING, "Chờ thanh toán");
        statuses.put(PAID, "Đã thanh toán");
        statuses.put(CANCELLED, "Đã hủy");
        statuses.put(REFUNDED, "Đã hoàn tiền");
        return Collections.unmodifiableMap(statuses);
    }
}

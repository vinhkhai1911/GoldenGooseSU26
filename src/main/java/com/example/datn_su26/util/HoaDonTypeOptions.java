package com.example.datn_su26.util;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.util.StringUtils;

public final class HoaDonTypeOptions {

    public static final String ALL = "";
    public static final String COUNTER = "TAI_QUAY";
    public static final String ONLINE = "MUA_ONLINE";
    public static final Map<String, String> FILTER_OPTIONS = createFilterOptions();

    private HoaDonTypeOptions() {
    }

    public static String normalizeFilter(String invoiceType) {
        if (!StringUtils.hasText(invoiceType)) {
            return ALL;
        }
        return FILTER_OPTIONS.containsKey(invoiceType) ? invoiceType : ALL;
    }

    public static boolean isCounter(String invoiceType) {
        return COUNTER.equals(invoiceType);
    }

    public static boolean isOnline(String invoiceType) {
        return ONLINE.equals(invoiceType);
    }

    public static String getType(boolean online) {
        return online ? ONLINE : COUNTER;
    }

    public static String getLabel(boolean online) {
        return online ? "Mua online" : "Tại quầy";
    }

    private static Map<String, String> createFilterOptions() {
        Map<String, String> options = new LinkedHashMap<>();
        options.put(ALL, "Tất cả");
        options.put(COUNTER, "Tại quầy");
        options.put(ONLINE, "Mua online");
        return Collections.unmodifiableMap(options);
    }
}

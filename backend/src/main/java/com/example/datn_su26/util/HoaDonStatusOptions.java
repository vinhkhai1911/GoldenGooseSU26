package com.example.datn_su26.util;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.util.StringUtils;

public final class HoaDonStatusOptions {

    public static final String DEFAULT_STATUS = "CHO_XAC_NHAN";
    public static final Map<String, String> OPTIONS = createOptions();

    /**
     * Trạng thái admin được phép chọn khi xử lý đơn của khách: chỉ xác nhận,
     * giao hàng hoặc hủy. Các trạng thái còn lại ("Chờ xác nhận" là trạng thái
     * khởi tạo, "Hoàn thành"/"Hoàn trả" do hệ thống/khách hàng quyết định) vẫn
     * tồn tại trong {@link #OPTIONS} để hiển thị và kiểm tra hợp lệ.
     */
    public static final Map<String, String> MANAGEMENT_OPTIONS = createManagementOptions();
    public static final Map<String, String> CREATE_OPTIONS = createCreateOptions();

    private HoaDonStatusOptions() {
    }

    public static boolean isValid(String status) {
        return StringUtils.hasText(status) && OPTIONS.containsKey(status);
    }

    public static boolean isManagementStatus(String status) {
        return StringUtils.hasText(status) && MANAGEMENT_OPTIONS.containsKey(status);
    }

    public static boolean isCreateStatus(String status) {
        return StringUtils.hasText(status) && CREATE_OPTIONS.containsKey(status);
    }

    public static Map<String, String> managementOptions(boolean hasEnoughStock) {
        if (hasEnoughStock) {
            return MANAGEMENT_OPTIONS;
        }

        Map<String, String> options = new LinkedHashMap<>(MANAGEMENT_OPTIONS);
        options.remove("DA_XAC_NHAN");
        options.remove("DANG_GIAO");
        return Collections.unmodifiableMap(options);
    }

    private static Map<String, String> createOptions() {
        Map<String, String> options = new LinkedHashMap<>();
        options.put(DEFAULT_STATUS, "Chờ xác nhận");
        options.put("DA_XAC_NHAN", "Đã xác nhận");
        options.put("DANG_GIAO", "Đang giao");
        options.put("HOAN_THANH", "Hoàn thành");
        options.put("HUY", "Hủy");
        options.put("HOAN_TRA", "Hoàn trả");
        options.put("DA_HOAN_TIEN", "Đã hoàn tiền");
        return Collections.unmodifiableMap(options);
    }

    private static Map<String, String> createManagementOptions() {
        Map<String, String> options = new LinkedHashMap<>();
        options.put("DA_XAC_NHAN", "Đã xác nhận");
        options.put("DANG_GIAO", "Đang giao");
        options.put("HUY", "Hủy");
        return Collections.unmodifiableMap(options);
    }

    private static Map<String, String> createCreateOptions() {
        Map<String, String> options = new LinkedHashMap<>();
        options.put(DEFAULT_STATUS, "Chờ xác nhận");
        options.putAll(MANAGEMENT_OPTIONS);
        return Collections.unmodifiableMap(options);
    }
}

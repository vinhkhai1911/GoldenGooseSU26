package com.example.datn_su26.service;

import com.example.datn_su26.entity.Huyen;
import com.example.datn_su26.entity.Xa;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class ShippingFeeService {

    // Mức phí dự phòng khi chưa cấu hình báo giá trực tiếp từ đơn vị vận chuyển.
    public static final BigDecimal INNER_CITY_FEE = BigDecimal.valueOf(20_000);
    public static final BigDecimal SUBURBAN_FEE = BigDecimal.valueOf(30_000);

    private static final Set<String> INNER_HANOI_DISTRICTS = Set.of(
            "BA_DINH",
            "HOAN_KIEM",
            "TAY_HO",
            "LONG_BIEN",
            "CAU_GIAY",
            "DONG_DA",
            "HAI_BA_TRUNG",
            "HOANG_MAI",
            "THANH_XUAN",
            "NAM_TU_LIEM",
            "BAC_TU_LIEM",
            "HA_DONG");

    public BigDecimal calculateShippingFee(Xa xa) {
        if (xa == null) {
            return BigDecimal.ZERO;
        }
        return calculateShippingFee(xa.getHuyen());
    }

    public BigDecimal calculateShippingFee(Huyen huyen) {
        return isInnerCityDistrict(huyen) ? INNER_CITY_FEE : SUBURBAN_FEE;
    }

    public boolean isInnerCityDistrict(Huyen huyen) {
        if (huyen == null || huyen.getTenHuyen() == null) {
            return false;
        }

        String districtCode = normalize(huyen.getTenHuyen());
        String districtNameOnly = removeAdministrativePrefix(districtCode);
        if (districtCode.startsWith("QUAN_")) {
            return true;
        }

        String provinceCode = huyen.getTinh() == null ? "" : normalize(huyen.getTinh().getTenTinh());
        if (provinceCode.contains("HA_NOI") && INNER_HANOI_DISTRICTS.contains(districtNameOnly)) {
            return true;
        }

        return provinceCode.contains("HO_CHI_MINH") && "THU_DUC".equals(districtNameOnly);
    }

    public BigDecimal getInnerCityFee() {
        return INNER_CITY_FEE;
    }

    public BigDecimal getSuburbanFee() {
        return SUBURBAN_FEE;
    }

    private String removeAdministrativePrefix(String districtCode) {
        return districtCode
                .replaceFirst("^(QUAN|HUYEN|THI_XA|THANH_PHO)_", "")
                .replaceFirst("^TP_", "");
    }

    private String normalize(String value) {
        return Normalizer.normalize(value == null ? "" : value, Normalizer.Form.NFD)
                .replace('\u0110', 'D')
                .replace('\u0111', 'd')
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9]+", "_")
                .replaceAll("^_|_$", "");
    }
}

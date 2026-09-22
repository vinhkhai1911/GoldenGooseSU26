package com.example.datn_su26.service;

import com.example.datn_su26.entity.Huyen;
import com.example.datn_su26.entity.Tinh;
import com.example.datn_su26.entity.Xa;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class GhnShippingGateway {
    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String token;
    private final String shopId;
    private final String fromDistrictId;
    private final String fromWardCode;
    private final Map<Integer, Destination> destinationCache = new ConcurrentHashMap<>();
    private final Map<String, LegacyAddress> legacyAddressMappings;

    public GhnShippingGateway(
            ObjectMapper objectMapper,
            @Value("${ghn.api-url:https://online-gateway.ghn.vn/shiip/public-api}") String apiUrl,
            @Value("${ghn.token:}") String token,
            @Value("${ghn.shop-id:}") String shopId,
            @Value("${ghn.from-district-id:}") String fromDistrictId,
            @Value("${ghn.from-ward-code:}") String fromWardCode) {
        this.restClient = RestClient.builder().baseUrl(apiUrl).build();
        this.objectMapper = objectMapper;
        this.token = token;
        this.shopId = shopId;
        this.fromDistrictId = fromDistrictId;
        this.fromWardCode = fromWardCode;
        this.legacyAddressMappings = loadLegacyAddressMappings();
    }

    public Quote calculate(Tinh province, Huyen district, Xa ward, BigDecimal totalWeight, String method) {
        requireConfiguration();
        Destination destination = destinationCache.computeIfAbsent(ward.getId(), ignored -> resolveDestination(province, district, ward));
        JsonNode services = post("/v2/shipping-order/available-services", Map.of(
                "shop_id", Integer.parseInt(shopId),
                "from_district", Integer.parseInt(fromDistrictId),
                "to_district", destination.districtId()));
        JsonNode service = selectService(services.path("data"), method);
        if (service == null) throw new IllegalStateException("GHN chưa hỗ trợ dịch vụ giao hàng cho địa chỉ này.");
        int serviceId = service.path("service_id").asInt();
        Map<String, Object> body = new HashMap<>();
        body.put("service_id", serviceId);
        body.put("from_district_id", Integer.parseInt(fromDistrictId));
        body.put("from_ward_code", fromWardCode);
        body.put("to_district_id", destination.districtId());
        body.put("to_ward_code", destination.wardCode());
        body.put("height", 10); body.put("length", 20); body.put("width", 15);
        body.put("weight", Math.max(100, totalWeight.multiply(BigDecimal.valueOf(1000)).intValue()));
        body.put("insurance_value", 0);
        JsonNode feeResponse = post("/v2/shipping-order/fee", body);
        BigDecimal fee = feeResponse.path("data").path("total").decimalValue();
        if (fee.signum() < 0) throw new IllegalStateException("GHN trả về phí vận chuyển không hợp lệ.");
        boolean express = "GIAO_NHANH".equalsIgnoreCase(method);
        return new Quote(fee, express ? LocalDate.now().plusDays(1) : LocalDate.now().plusDays(2), express ? LocalDate.now().plusDays(2) : LocalDate.now().plusDays(5));
    }

    public boolean isConfigured() {
        return StringUtils.hasText(token)
                && StringUtils.hasText(shopId)
                && StringUtils.hasText(fromDistrictId)
                && StringUtils.hasText(fromWardCode);
    }

    private Destination resolveDestination(Tinh province, Huyen district, Xa ward) {
        LegacyAddress legacyAddress = legacyAddressMappings.get(addressKey(province.getTenTinh(), ward.getTenXa()));
        String provinceName = legacyAddress == null ? province.getTenTinh() : legacyAddress.provinceName();
        String districtName = legacyAddress == null ? district.getTenHuyen() : legacyAddress.districtName();
        String wardName = legacyAddress == null ? ward.getTenXa() : legacyAddress.wardName();
        JsonNode provinces = get("/master-data/province").path("data");
        int provinceId = findIdByName(provinces, "ProvinceID", "ProvinceName", provinceName);
        if (provinceId <= 0) throw new IllegalStateException("Không tìm thấy tỉnh/thành tương ứng trên GHN.");
        JsonNode districts = get("/master-data/district?province_id=" + provinceId).path("data");
        int districtId = findIdByName(districts, "DistrictID", "DistrictName", districtName);
        if (districtId > 0) {
            JsonNode wards = get("/master-data/ward?district_id=" + districtId).path("data");
            String wardCode = findCodeByName(wards, "WardCode", "WardName", wardName);
            if (StringUtils.hasText(wardCode)) return new Destination(districtId, wardCode);
        }
        for (JsonNode candidate : districts) {
            int candidateId = candidate.path("DistrictID").asInt();
            JsonNode wards = get("/master-data/ward?district_id=" + candidateId).path("data");
            String wardCode = findCodeByName(wards, "WardCode", "WardName", wardName);
            if (StringUtils.hasText(wardCode)) return new Destination(candidateId, wardCode);
        }
        throw new IllegalStateException("Không tìm thấy phường/xã tương ứng trên GHN. Vui lòng kiểm tra lại địa chỉ.");
    }

    private Map<String, LegacyAddress> loadLegacyAddressMappings() {
        Map<String, LegacyAddress> legacyAddressesByCode = new HashMap<>();
        Map<String, LegacyAddress> mappings = new HashMap<>();
        try (InputStream legacyData = new ClassPathResource("data/vietnam-administrative-divisions.json").getInputStream();
             InputStream currentData = new ClassPathResource("data/vietnam-administrative-divisions-new.json").getInputStream()) {
            JsonNode legacyProvinces = objectMapper.readTree(legacyData);
            for (JsonNode legacyProvince : legacyProvinces) {
                String provinceName = legacyProvince.path("name").asText();
                for (JsonNode legacyDistrict : legacyProvince.path("districts")) {
                    String districtName = legacyDistrict.path("name").asText();
                    for (JsonNode legacyWard : legacyDistrict.path("wards")) {
                        legacyAddressesByCode.put(legacyWard.path("code").asText(),
                                new LegacyAddress(provinceName, districtName, legacyWard.path("name").asText()));
                    }
                }
            }
            JsonNode currentProvinces = objectMapper.readTree(currentData);
            for (JsonNode currentProvince : currentProvinces) {
                String provinceName = currentProvince.path("name").asText();
                for (JsonNode currentWard : currentProvince.path("wards")) {
                    LegacyAddress legacyAddress = legacyAddressesByCode.get(currentWard.path("code").asText());
                    if (legacyAddress != null) {
                        mappings.put(addressKey(provinceName, currentWard.path("name").asText()), legacyAddress);
                    }
                }
            }
            return Map.copyOf(mappings);
        } catch (IOException exception) {
            return Map.of();
        }
    }

    private JsonNode selectService(JsonNode services, String method) {
        JsonNode fallback = null;
        for (JsonNode service : services) {
            if (fallback == null) fallback = service;
            String shortName = service.path("short_name").asText("").toUpperCase(Locale.ROOT);
            if ("GIAO_NHANH".equalsIgnoreCase(method) && (shortName.contains("NHANH") || shortName.contains("EXPRESS"))) return service;
            if ("TIEU_CHUAN".equalsIgnoreCase(method) && !shortName.contains("NHANH")) return service;
        }
        return fallback;
    }

    private JsonNode get(String path) {
        try {
            return parse(restClient.get().uri(path).header("Token", token).retrieve().body(String.class));
        } catch (RestClientResponseException exception) {
            throw ghnRequestException(exception);
        } catch (RestClientException exception) {
            throw new IllegalStateException("Không thể kết nối đến Giao Hàng Nhanh. Vui lòng thử lại sau.");
        }
    }

    private JsonNode post(String path, Map<String, Object> body) {
        try {
            return parse(restClient.post().uri(path).header("Token", token).header("ShopId", shopId).contentType(MediaType.APPLICATION_JSON).body(body).retrieve().body(String.class));
        } catch (RestClientResponseException exception) {
            throw ghnRequestException(exception);
        } catch (RestClientException exception) {
            throw new IllegalStateException("Không thể kết nối đến Giao Hàng Nhanh. Vui lòng thử lại sau.");
        }
    }

    private IllegalStateException ghnRequestException(RestClientResponseException exception) {
        if (exception.getStatusCode().value() == 401 || exception.getStatusCode().value() == 403) {
            return new IllegalStateException("GHN từ chối xác thực. Vui lòng kiểm tra GHN_TOKEN, GHN_SHOP_ID và GHN_API_URL.");
        }
        return new IllegalStateException("GHN chưa thể tính phí vận chuyển (mã lỗi " + exception.getStatusCode().value() + "). Vui lòng thử lại sau.");
    }
    private JsonNode parse(String body) { try { JsonNode node = objectMapper.readTree(body); if (node.path("code").asInt(200) != 200) throw new IllegalStateException(node.path("message").asText("GHN không thể tính phí vận chuyển.")); return node; } catch (Exception exception) { if (exception instanceof IllegalStateException stateException) throw stateException; throw new IllegalStateException("Không thể đọc phản hồi từ GHN.", exception); } }
    private int findIdByName(JsonNode values, String idField, String nameField, String name) { for (JsonNode value : values) if (sameName(value.path(nameField).asText(), name)) return value.path(idField).asInt(); return -1; }
    private String findCodeByName(JsonNode values, String codeField, String nameField, String name) { for (JsonNode value : values) if (sameName(value.path(nameField).asText(), name)) return value.path(codeField).asText(); return null; }
    private String addressKey(String provinceName, String wardName) { return normalize(provinceName) + ':' + normalize(wardName); }
    private boolean sameName(String first, String second) { return normalize(first).equals(normalize(second)); }
    private String normalize(String value) { return Normalizer.normalize(value == null ? "" : value, Normalizer.Form.NFD).replace('Đ','D').replace('đ','d').replaceAll("\\p{M}", "").toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "_").replaceAll("^_|_$", "").replaceFirst("^(THANH_PHO|TP|TINH|QUAN|HUYEN|THI_XA|PHUONG|XA|THI_TRAN)_", ""); }
    private void requireConfiguration() { if (!StringUtils.hasText(token) || !StringUtils.hasText(shopId) || !StringUtils.hasText(fromDistrictId) || !StringUtils.hasText(fromWardCode)) throw new IllegalStateException("Chưa cấu hình GHN_TOKEN, GHN_SHOP_ID hoặc địa chỉ kho gửi."); }
    private record LegacyAddress(String provinceName, String districtName, String wardName) { }
    private record Destination(int districtId, String wardCode) { }

    public record Quote(BigDecimal fee, LocalDate estimatedFrom, LocalDate estimatedTo) { }
}

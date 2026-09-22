package com.example.datn_su26.config;

import com.example.datn_su26.entity.Huyen;
import com.example.datn_su26.entity.Tinh;
import com.example.datn_su26.entity.Xa;
import com.example.datn_su26.repository.HuyenRepository;
import com.example.datn_su26.repository.TinhRepository;
import com.example.datn_su26.repository.XaRepository;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
public class VietnamAdministrativeDataInitializer implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(VietnamAdministrativeDataInitializer.class);
    private static final String DATA_FILE = "data/vietnam-administrative-divisions-new.json";
    private static final String DIRECT_WARD_DISTRICT_NAME = "Cấp xã trực thuộc";

    private final DataSource dataSource;
    private final ObjectMapper objectMapper;
    private final TinhRepository tinhRepository;
    private final HuyenRepository huyenRepository;
    private final XaRepository xaRepository;

    public VietnamAdministrativeDataInitializer(
            DataSource dataSource,
            ObjectMapper objectMapper,
            TinhRepository tinhRepository,
            HuyenRepository huyenRepository,
            XaRepository xaRepository) {
        this.dataSource = dataSource;
        this.objectMapper = objectMapper;
        this.tinhRepository = tinhRepository;
        this.huyenRepository = huyenRepository;
        this.xaRepository = xaRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!isSqlServer()) {
            return;
        }
        try (InputStream input = new ClassPathResource(DATA_FILE).getInputStream()) {
            JsonNode provinces = objectMapper.readTree(input);
            importAdministrativeData(provinces);
        } catch (Exception exception) {
            LOGGER.error("Khong the nhap du lieu tinh/huyen/xa.", exception);
        }
    }

    private void importAdministrativeData(JsonNode provinces) {
        List<Tinh> existingProvinces = tinhRepository.findAll();
        existingProvinces.forEach(province -> province.setTrangThai(false));
        tinhRepository.saveAll(existingProvinces);
        List<Huyen> existingDistricts = huyenRepository.findAll();
        existingDistricts.forEach(district -> district.setTrangThai(false));
        huyenRepository.saveAll(existingDistricts);
        List<Xa> existingWards = xaRepository.findAll();
        existingWards.forEach(ward -> ward.setTrangThai(false));
        xaRepository.saveAll(existingWards);

        Map<String, Tinh> provincesByName = new HashMap<>();
        tinhRepository.findAll().forEach(province -> provincesByName.putIfAbsent(key(province.getTenTinh()), province));
        int addedProvinces = 0;
        for (JsonNode provinceNode : provinces) {
            String provinceName = provinceNode.path("name").asText();
            Tinh province = provincesByName.get(key(provinceName));
            if (province == null) {
                province = new Tinh();
                province.setTenTinh(provinceName);
                provincesByName.put(key(provinceName), province);
                addedProvinces++;
            }
            province.setTrangThai(true);
            provincesByName.put(key(provinceName), tinhRepository.save(province));
        }

        Map<String, Huyen> districtsByName = new HashMap<>();
        huyenRepository.findAll().forEach(district -> {
            if (district.getTinh() != null) {
                districtsByName.putIfAbsent(districtKey(district.getTinh().getId(), district.getTenHuyen()), district);
            }
        });
        int addedDistricts = 0;
        for (JsonNode provinceNode : provinces) {
            Tinh province = provincesByName.get(key(provinceNode.path("name").asText()));
            String districtKey = districtKey(province.getId(), DIRECT_WARD_DISTRICT_NAME);
            Huyen district = districtsByName.get(districtKey);
            if (district == null) {
                district = new Huyen();
                district.setTinh(province);
                district.setTenHuyen(DIRECT_WARD_DISTRICT_NAME);
                districtsByName.put(districtKey, district);
                addedDistricts++;
            }
            district.setTrangThai(true);
            districtsByName.put(districtKey, huyenRepository.save(district));
        }

        Map<String, Xa> wardsByName = new HashMap<>();
        xaRepository.findAll().forEach(ward -> {
            if (ward.getHuyen() != null) {
                wardsByName.putIfAbsent(wardKey(ward.getHuyen().getId(), ward.getTenXa()), ward);
            }
        });
        List<Xa> wardsToSave = new ArrayList<>();
        for (JsonNode provinceNode : provinces) {
            Tinh province = provincesByName.get(key(provinceNode.path("name").asText()));
            Huyen district = districtsByName.get(districtKey(province.getId(), DIRECT_WARD_DISTRICT_NAME));
            for (JsonNode wardNode : provinceNode.path("wards")) {
                String wardName = wardNode.path("name").asText();
                String wardKey = wardKey(district.getId(), wardName);
                Xa ward = wardsByName.get(wardKey);
                if (ward == null) {
                    ward = new Xa();
                    ward.setHuyen(district);
                    ward.setTenXa(wardName);
                    wardsByName.put(wardKey, ward);
                }
                ward.setTrangThai(true);
                wardsToSave.add(ward);
            }
        }
        xaRepository.saveAll(wardsToSave);
        LOGGER.info("Da cap nhat du lieu dia gioi moi: {} tinh/thanh moi, {} cap trung gian, {} phuong/xa.", addedProvinces, addedDistricts, wardsToSave.size());
    }

    private String districtKey(Integer provinceId, String name) { return provinceId + "|" + key(name); }
    private String wardKey(Integer districtId, String name) { return districtId + "|" + key(name); }
    private String key(String value) {
        String normalized = Normalizer.normalize(value == null ? "" : value, Normalizer.Form.NFD)
                .replace('Đ', 'D').replace('đ', 'd').replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "_").replaceAll("^_|_$", "");
        return normalized.replaceFirst("^(THANH_PHO|TP|TINH)_", "")
                .replaceFirst("^(QUAN|HUYEN|THI_XA)_", "")
                .replaceFirst("^(PHUONG|XA|THI_TRAN)_", "");
    }

    private boolean isSqlServer() {
        try (Connection connection = dataSource.getConnection()) {
            String productName = connection.getMetaData().getDatabaseProductName();
            return productName != null && productName.toLowerCase(Locale.ROOT).contains("sql server");
        } catch (SQLException exception) {
            return false;
        }
    }
}

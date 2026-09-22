package com.example.datn_su26.config;

import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.VaiTro;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.VaiTroRepository;
import jakarta.transaction.Transactional;
import java.text.Normalizer;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DemoAccountInitializer implements ApplicationRunner {

    private static final String ADMIN_EMAIL = "admin@goldgoose.com";
    private static final String ADMIN_NAME = "Admin Gold Goose";
    private static final String ADMIN_ROLE = "ADMIN";
    private static final String STAFF_EMAIL = "nhanvien@beesport.com";
    private static final String STAFF_PASSWORD = "123456";
    private static final String STAFF_ROLE = "NHAN_VIEN";

    private final NguoiDungRepository nguoiDungRepository;
    private final VaiTroRepository vaiTroRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean seedDemoAccounts;

    public DemoAccountInitializer(
            NguoiDungRepository nguoiDungRepository,
            VaiTroRepository vaiTroRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.seed-demo-accounts:true}") boolean seedDemoAccounts) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.vaiTroRepository = vaiTroRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedDemoAccounts = seedDemoAccounts;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!seedDemoAccounts) {
            return;
        }

        updateAdminEmail();

        VaiTro staffRole = findRoleByCode(STAFF_ROLE);
        NguoiDung staff = nguoiDungRepository.findByEmailIgnoreCase(STAFF_EMAIL)
                .orElseGet(NguoiDung::new);

        staff.setVaiTro(staffRole);
        staff.setHoTen("Nhan vien BeeSport");
        staff.setEmail(STAFF_EMAIL);
        staff.setMatKhau(passwordEncoder.encode(STAFF_PASSWORD));
        staff.setTrangThai(true);

        nguoiDungRepository.save(staff);
    }

    private void updateAdminEmail() {
        VaiTro adminRole = findRoleByCode(ADMIN_ROLE);
        nguoiDungRepository.findByVaiTroOrderByIdDesc(adminRole).stream()
                .findFirst()
                .ifPresent(admin -> {
                    boolean emailAlreadyAssigned = nguoiDungRepository.findByEmailIgnoreCase(ADMIN_EMAIL)
                            .filter(account -> !account.getId().equals(admin.getId()))
                            .isPresent();
                    if (!emailAlreadyAssigned) {
                        admin.setEmail(ADMIN_EMAIL);
                    }
                    admin.setHoTen(ADMIN_NAME);
                    nguoiDungRepository.save(admin);
                });
    }

    private VaiTro findRoleByCode(String roleCode) {
        return vaiTroRepository.findAll().stream()
                .filter(vaiTro -> roleCode.equals(normalizeRole(vaiTro.getTenVaiTro())))
                .findFirst()
                .map(vaiTro -> {
                    vaiTro.setTrangThai(true);
                    return vaiTroRepository.save(vaiTro);
                })
                .orElseGet(() -> {
                    VaiTro vaiTro = new VaiTro();
                    vaiTro.setTenVaiTro(roleCode);
                    vaiTro.setTrangThai(true);
                    return vaiTroRepository.save(vaiTro);
                });
    }

    private String normalizeRole(String tenVaiTro) {
        if (tenVaiTro == null) {
            return "";
        }

        String normalizedRole = Normalizer.normalize(tenVaiTro, Normalizer.Form.NFD)
                .replace('\u0110', 'D')
                .replace('\u0111', 'd')
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9]+", "_")
                .replaceAll("^_|_$", "");
        String compactRole = normalizedRole.replace("_", "");

        if ("NHANVIEN".equals(compactRole) || "STAFF".equals(compactRole)) {
            return "NHAN_VIEN";
        }
        if ("ADMIN".equals(compactRole)) {
            return "ADMIN";
        }
        if ("KHACHHANG".equals(compactRole) || "CUSTOMER".equals(compactRole)) {
            return "KHACH_HANG";
        }
        return normalizedRole;
    }
}

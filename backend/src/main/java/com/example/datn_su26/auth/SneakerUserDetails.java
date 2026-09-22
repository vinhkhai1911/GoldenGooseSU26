package com.example.datn_su26.auth;

import com.example.datn_su26.entity.NguoiDung;
import java.text.Normalizer;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class SneakerUserDetails implements UserDetails {

    private final Integer id;
    private final String hoTen;
    private final String email;
    private final String matKhau;
    private final Boolean trangThai;
    private final String roleCode;
    private final List<GrantedAuthority> authorities;

    public SneakerUserDetails(NguoiDung nguoiDung) {
        this.id = nguoiDung.getId();
        this.hoTen = nguoiDung.getHoTen();
        this.email = nguoiDung.getEmail();
        this.matKhau = nguoiDung.getMatKhau();
        this.trangThai = nguoiDung.getTrangThai();
        this.roleCode = normalizeRole(nguoiDung.getVaiTro().getTenVaiTro());
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + roleCode));
    }

    public Integer getId() {
        return id;
    }

    public String getHoTen() {
        return hoTen;
    }

    public String getEmail() {
        return email;
    }

    public String getRoleCode() {
        return roleCode;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return matKhau;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return Boolean.TRUE.equals(trangThai);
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

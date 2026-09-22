package com.example.datn_su26.auth;

import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.repository.NguoiDungRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final NguoiDungRepository nguoiDungRepository;

    public DatabaseUserDetailsService(NguoiDungRepository nguoiDungRepository) {
        this.nguoiDungRepository = nguoiDungRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        String normalizedEmail = StringUtils.trimWhitespace(email);
        String loginIdentifier = normalizedEmail == null ? null : normalizedEmail.replaceAll("\\s+", "");
        NguoiDung nguoiDung = nguoiDungRepository.findActiveByEmailOrPhone(loginIdentifier)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản: " + normalizedEmail));
        return new SneakerUserDetails(nguoiDung);
    }
}

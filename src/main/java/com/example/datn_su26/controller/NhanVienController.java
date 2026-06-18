package com.example.datn_su26.controller;

import com.example.datn_su26.auth.SneakerUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class NhanVienController {

    @GetMapping("/nhan-vien")
    public String dashboard(@AuthenticationPrincipal SneakerUserDetails userDetails, Model model) {
        model.addAttribute("currentUser", userDetails);
        return "nhan-vien/dashboard";
    }
}

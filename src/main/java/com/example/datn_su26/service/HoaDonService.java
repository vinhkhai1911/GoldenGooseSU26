package com.example.datn_su26.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import com.example.datn_su26.dto.HoaDonDetailDTO;
import com.example.datn_su26.dto.HoaDonResponseDTO;
import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.HoaDonChiTiet;
import com.example.datn_su26.entity.LichSuHoaDon;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.repository.HoaDonRepository;
import com.example.datn_su26.repository.LichSuHoaDonRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HoaDonService {
    @Autowired
    private HoaDonRepository hoaDonRepository;
    @Autowired
    private LichSuHoaDonRepository lichSuHoaDonRepository; // Để lưu lịch sử thay đổi
    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;

    public List<HoaDon> layDanhSachTheoTrangThai(String trangThai) {
        if (trangThai == null || trangThai.equals("TAT_CA")) {
            return hoaDonRepository.findAll();
        }
        return hoaDonRepository.findByTrangThaiDonOrderByNgayTaoDesc(trangThai);
    }

    public HoaDon layChiTiet(Integer id) {
        return hoaDonRepository.findById(id).orElse(null);
    }

    @Transactional
    public void capNhatTrangThai(Integer idHoaDon, String trangThaiMoi) {
        HoaDon hd = hoaDonRepository.findById(idHoaDon)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hóa đơn"));

        String trangThaiCu = hd.getTrangThaiDon();

        if (trangThaiCu.equals("HUY") || trangThaiCu.equals("DA_GIAO")) {
            throw new RuntimeException("Không thể thay đổi trạng thái của đơn hàng đã Hoàn thành hoặc đã Hủy.");
        }

        if (trangThaiMoi.equals("HUY")) {

            for (HoaDonChiTiet ct : hd.getChiTietHoaDon()) {
                SanPhamChiTiet spct = ct.getIdSpct();
                if (spct != null) {
                    // Lấy tồn kho hiện tại + Số lượng khách đã đặt (hoàn trả)
                    int soLuongMoi = spct.getSoLuong() + ct.getSoLuong();
                    spct.setSoLuong(soLuongMoi);

                    // Lưu lại số lượng mới vào DB
                    sanPhamChiTietRepository.save(spct);
                }
            }
        }

        // 3. CẬP NHẬT TRẠNG THÁI MỚI
        hd.setTrangThaiDon(trangThaiMoi);
        hoaDonRepository.save(hd);

        // 4. LƯU LỊCH SỬ THAY ĐỔI
        LichSuHoaDon lichSu = new LichSuHoaDon();
        lichSu.setHoaDon(hd);
        lichSu.setTrangThai(trangThaiMoi);
        lichSu.setNgayCapNhat(Instant.now()); // Sử dụng Instant.now() như đã sửa
        lichSuHoaDonRepository.save(lichSu);
    }

    public List<HoaDonResponseDTO> layDanhSachDtoTheoTrangThai(String trangThai) {
        List<HoaDon> danhSachEntity = layDanhSachTheoTrangThai(trangThai);

        return danhSachEntity.stream().map(hd -> {
            HoaDonResponseDTO dto = new HoaDonResponseDTO();
            dto.setIdHoaDon(hd.getIdHoaDon());
            dto.setTenKhachHang(hd.getNguoiDung() != null ? hd.getNguoiDung().getHoTen() : "Khách lẻ");
            dto.setTongTien(hd.getTongTien());
            dto.setTrangThaiDon(hd.getTrangThaiDon());

            dto.setNgayTaoFormatted(hd.getNgayTao().toString());
            return dto;
        }).toList();
    }

    @Transactional(readOnly = true)
    public HoaDonDetailDTO layChiTietDto(Integer id) {
        HoaDon hd = hoaDonRepository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy hóa đơn"));

        // Format thời gian
        DateTimeFormatter
                formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss").withZone(
                ZoneId.systemDefault());

        HoaDonDetailDTO dto = new HoaDonDetailDTO();
        dto.setIdHoaDon(hd.getIdHoaDon());
        dto.setTongTien(hd.getTongTien());
        dto.setTrangThaiDon(hd.getTrangThaiDon());
        dto.setNgayTaoFormatted(hd.getNgayTao() != null ? formatter.format(hd.getNgayTao()) : "N/A");

        if (hd.getNguoiDung() != null) {
            dto.setTenKhachHang(hd.getNguoiDung().getHoTen());
            dto.setEmailKhachHang(hd.getNguoiDung().getEmail());
        }

        // Map danh sách sản phẩm chi tiết
        if (hd.getChiTietHoaDon() != null) {
            List<HoaDonDetailDTO.SanPhamChiTietDTO> dsSanPham = hd.getChiTietHoaDon().stream().map(ct -> {
                HoaDonDetailDTO.SanPhamChiTietDTO spDto = new HoaDonDetailDTO.SanPhamChiTietDTO();
                spDto.setSoLuong(ct.getSoLuong());
                spDto.setGiaThoiDiemMua(ct.getGia());
                spDto.setThanhTien(ct.getGia().multiply(new BigDecimal(ct.getSoLuong())));

                // Lấy tên SP, Màu, Size (Cần đảm bảo bạn đã map đúng quan hệ ở các Entity này)
                if (ct.getIdSpct() != null) {
                    // Đổi getIdSanPham() thành getSanPham()
                    spDto.setTenSanPham(ct.getIdSpct().getSanPham() != null ? ct.getIdSpct().getSanPham().getTenSanPham() : "Sản phẩm không xác định");

                    // Đổi getIdMauSac() thành getMauSac()
                    spDto.setMauSac(ct.getIdSpct().getMauSac() != null ? ct.getIdSpct().getMauSac().getTenMau() : "");

                    // Đổi getIdKichThuoc() thành getKichThuoc()
                    spDto.setKichThuoc(ct.getIdSpct().getKichThuoc() != null ? ct.getIdSpct().getKichThuoc().getTenKichThuoc() : "");
                }
                return spDto;
            }).collect(Collectors.toList());
            dto.setDanhSachSanPham(dsSanPham);
        }

        // Lấy lịch sử hóa đơn
        List<LichSuHoaDon> lichSu = lichSuHoaDonRepository.findByHoaDon_IdHoaDonOrderByNgayCapNhatDesc(id);
        List<HoaDonDetailDTO.LichSuDTO> lichSuDtos = lichSu.stream().map(ls -> {
            HoaDonDetailDTO.LichSuDTO lsDto = new HoaDonDetailDTO.LichSuDTO();
            lsDto.setTrangThai(ls.getTrangThai());
            lsDto.setNgayCapNhatFormatted(ls.getNgayCapNhat() != null ? formatter.format(ls.getNgayCapNhat()) : "");
            return lsDto;
        }).collect(Collectors.toList());

        dto.setLichSuCapNhat(lichSuDtos);

        return dto;
    }
}
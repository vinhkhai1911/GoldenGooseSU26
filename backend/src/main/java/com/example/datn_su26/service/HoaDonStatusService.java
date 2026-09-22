package com.example.datn_su26.service;

import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.HoaDonChiTiet;
import com.example.datn_su26.entity.MaGiamGia;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.repository.HoaDonChiTietRepository;
import com.example.datn_su26.repository.HoaDonRepository;
import com.example.datn_su26.repository.MaGiamGiaRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.util.ThanhToanOptions;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HoaDonStatusService {

    public static final String CANCELLED_STATUS = "HUY";
    public static final String RETURNED_STATUS = "HOAN_TRA";
    public static final String REFUNDED_STATUS = "DA_HOAN_TIEN";
    public static final String COMPLETED_STATUS = "HOAN_THANH";
    public static final String CONFIRMED_STATUS = "DA_XAC_NHAN";
    public static final String SHIPPING_STATUS = "DANG_GIAO";
    public static final String SHIPPING_STOCK_BLOCK_MESSAGE =
            "Không thể xác nhận hoặc chuyển sang Đang giao vì tồn kho của sản phẩm trong đơn chưa đủ số lượng. Vui lòng nhập đủ hàng rồi chuyển trạng thái.";

    private static final Set<String> STOCK_RESTORED_STATUSES = Set.of(CANCELLED_STATUS, RETURNED_STATUS);
    private static final Set<String> TERMINAL_STATUSES = Set.of(CANCELLED_STATUS, RETURNED_STATUS, REFUNDED_STATUS);
    private static final Set<String> INVENTORY_DEDUCTED_STATUSES =
            Set.of(CONFIRMED_STATUS, SHIPPING_STATUS, COMPLETED_STATUS);
    private static final int MAX_BACKORDER_STOCK_DEFICIT = 100;

    private final HoaDonRepository hoaDonRepository;
    private final HoaDonChiTietRepository hoaDonChiTietRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final MaGiamGiaRepository maGiamGiaRepository;
    private final InventoryHistoryService inventoryHistoryService;

    public HoaDonStatusService(
            HoaDonRepository hoaDonRepository,
            HoaDonChiTietRepository hoaDonChiTietRepository,
            SanPhamChiTietRepository sanPhamChiTietRepository,
            MaGiamGiaRepository maGiamGiaRepository,
            InventoryHistoryService inventoryHistoryService) {
        this.hoaDonRepository = hoaDonRepository;
        this.hoaDonChiTietRepository = hoaDonChiTietRepository;
        this.sanPhamChiTietRepository = sanPhamChiTietRepository;
        this.maGiamGiaRepository = maGiamGiaRepository;
        this.inventoryHistoryService = inventoryHistoryService;
    }

    @Transactional
    public boolean updateStatus(HoaDon hoaDon, String newStatus) {
        if (hoaDon == null) {
            return false;
        }

        String currentStatus = hoaDon.getTrangThaiDon();
        if (hoaDon.isTaiQuayDaThanhToan() && !java.util.Objects.equals(currentStatus, newStatus)) {
            throw new IllegalStateException("Hóa đơn tại quầy đã thanh toán, không thể thay đổi trạng thái.");
        }
        if (TERMINAL_STATUSES.contains(currentStatus) && !currentStatus.equals(newStatus)) {
            throw new IllegalStateException("Đơn hàng đã hủy, hoàn trả hoặc hoàn tiền không thể chuyển sang trạng thái khác.");
        }

        if ((CONFIRMED_STATUS.equals(newStatus) || SHIPPING_STATUS.equals(newStatus)) && !canShip(hoaDon)) {
            throw new IllegalStateException(SHIPPING_STOCK_BLOCK_MESSAGE);
        }

        boolean shouldDeductInventory = !isInventoryDeductedStatus(currentStatus)
                && isInventoryDeductedStatus(newStatus);
        if (shouldDeductInventory) {
            deductInventory(hoaDon);
        }

        boolean shouldRestoreInventory = isInventoryDeductedStatus(currentStatus)
                && STOCK_RESTORED_STATUSES.contains(newStatus);
        if (shouldRestoreInventory) {
            restoreInventory(hoaDon, CANCELLED_STATUS.equals(newStatus) ? "HỦY ĐƠN" : "HOÀN TRẢ VỀ KHO");
        }

        boolean shouldRestoreDiscountUsage = !STOCK_RESTORED_STATUSES.contains(currentStatus)
                && STOCK_RESTORED_STATUSES.contains(newStatus);
        if (shouldRestoreDiscountUsage) {
            restoreDiscountUsage(hoaDon.getMaGiamGia());
        }

        hoaDon.setTrangThaiDon(newStatus);
        updatePaymentStatusForOrderStatus(hoaDon, newStatus);
        hoaDonRepository.save(hoaDon);
        return shouldRestoreInventory;
    }

    public boolean canShip(HoaDon hoaDon) {
        if (hoaDon == null) {
            return false;
        }

        boolean inventoryAlreadyDeducted = isInventoryDeductedStatus(hoaDon.getTrangThaiDon());
        for (HoaDonChiTiet item : hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(hoaDon)) {
            SanPhamChiTiet sanPhamChiTiet = item.getSanPhamChiTiet();
            Integer quantity = item.getSoLuong();
            if (sanPhamChiTiet == null || quantity == null || quantity <= 0) {
                continue;
            }

            int stock = sanPhamChiTiet.getSoLuong() == null ? 0 : sanPhamChiTiet.getSoLuong();
            int stockAvailableForShipping = inventoryAlreadyDeducted ? stock : stock - quantity;
            if (stockAvailableForShipping < 0) {
                return false;
            }
        }
        return true;
    }

    @Transactional
    public boolean deleteWithRestoredStock(HoaDon hoaDon) {
        if (hoaDon == null) {
            return false;
        }

        boolean shouldRestore = isInventoryDeductedStatus(hoaDon.getTrangThaiDon());
        if (shouldRestore) {
            restoreInventory(hoaDon, "XÓA HÓA ĐƠN");
        }
        if (!STOCK_RESTORED_STATUSES.contains(hoaDon.getTrangThaiDon())) {
            restoreDiscountUsage(hoaDon.getMaGiamGia());
        }

        hoaDonChiTietRepository.deleteAll(hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(hoaDon));
        hoaDonRepository.delete(hoaDon);
        return shouldRestore;
    }

    private boolean isInventoryDeductedStatus(String status) {
        return INVENTORY_DEDUCTED_STATUSES.contains(status);
    }

    private void deductInventory(HoaDon hoaDon) {
        List<HoaDonChiTiet> items = hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(hoaDon);
        for (HoaDonChiTiet item : items) {
            SanPhamChiTiet sanPhamChiTiet = item.getSanPhamChiTiet();
            Integer quantity = item.getSoLuong();
            if (sanPhamChiTiet == null || quantity == null || quantity <= 0) {
                continue;
            }

            int stock = sanPhamChiTiet.getSoLuong() == null ? 0 : sanPhamChiTiet.getSoLuong();
            int remainingStock = stock - quantity;
            if (!hoaDon.isMuaOnline() && remainingStock < 0) {
                throw new IllegalStateException("Tồn kho không đủ để xác nhận đơn hàng.");
            }
            if (hoaDon.isMuaOnline() && remainingStock < -MAX_BACKORDER_STOCK_DEFICIT) {
                throw new IllegalStateException("Tồn kho sau khi xác nhận không được âm quá 100 sản phẩm.");
            }
        }

        for (HoaDonChiTiet item : items) {
            SanPhamChiTiet sanPhamChiTiet = item.getSanPhamChiTiet();
            Integer quantity = item.getSoLuong();
            if (sanPhamChiTiet == null || quantity == null || quantity <= 0) {
                continue;
            }

            int stock = sanPhamChiTiet.getSoLuong() == null ? 0 : sanPhamChiTiet.getSoLuong();
            sanPhamChiTiet.setSoLuong(stock - quantity);
            sanPhamChiTietRepository.save(sanPhamChiTiet);
            inventoryHistoryService.record(
                    sanPhamChiTiet,
                    hoaDon.isMuaOnline() ? "BÁN ONLINE" : "BÁN TẠI QUẦY",
                    -quantity);
        }
    }

    private void restoreInventory(HoaDon hoaDon, String historyType) {
        for (HoaDonChiTiet item : hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(hoaDon)) {
            SanPhamChiTiet sanPhamChiTiet = item.getSanPhamChiTiet();
            Integer quantity = item.getSoLuong();
            if (sanPhamChiTiet == null || quantity == null || quantity <= 0) {
                continue;
            }

            int stock = sanPhamChiTiet.getSoLuong() == null ? 0 : sanPhamChiTiet.getSoLuong();
            sanPhamChiTiet.setSoLuong(stock + quantity);
            sanPhamChiTietRepository.save(sanPhamChiTiet);
            inventoryHistoryService.record(sanPhamChiTiet, historyType, quantity);
        }
    }

    private void restoreDiscountUsage(MaGiamGia maGiamGia) {
        if (maGiamGia == null) {
            return;
        }

        int used = maGiamGia.getSoLuongDaDung() == null ? 0 : maGiamGia.getSoLuongDaDung();
        if (used <= 0) {
            return;
        }

        maGiamGia.setSoLuongDaDung(used - 1);
        maGiamGiaRepository.save(maGiamGia);
    }

    private void updatePaymentStatusForOrderStatus(HoaDon hoaDon, String newStatus) {
        if (RETURNED_STATUS.equals(newStatus) || REFUNDED_STATUS.equals(newStatus)) {
            hoaDon.setTrangThaiThanhToan(ThanhToanOptions.REFUNDED);
            return;
        }
        if (COMPLETED_STATUS.equals(newStatus)) {
            hoaDon.setTrangThaiThanhToan(ThanhToanOptions.PAID);
            return;
        }
        if (CONFIRMED_STATUS.equals(newStatus)
                && (ThanhToanOptions.UNPAID.equals(hoaDon.getTrangThaiThanhToan())
                || ThanhToanOptions.PENDING.equals(hoaDon.getTrangThaiThanhToan()))) {
            hoaDon.setTrangThaiThanhToan(ThanhToanOptions.PAID);
            return;
        }
        if (!CANCELLED_STATUS.equals(newStatus)) {
            return;
        }

        if (ThanhToanOptions.PAID.equals(hoaDon.getTrangThaiThanhToan())) {
            hoaDon.setTrangThaiThanhToan(ThanhToanOptions.REFUNDED);
        } else {
            hoaDon.setTrangThaiThanhToan(ThanhToanOptions.CANCELLED);
        }
    }
}

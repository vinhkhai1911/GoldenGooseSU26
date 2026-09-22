package com.example.datn_su26;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.example.datn_su26.dto.ChatbotProductSuggestion;
import com.example.datn_su26.dto.ChatbotRecommendationResponse;
import com.example.datn_su26.entity.DanhMuc;
import com.example.datn_su26.entity.KichThuoc;
import com.example.datn_su26.entity.KieuDang;
import com.example.datn_su26.entity.MauSac;
import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.repository.HinhAnhSanPhamRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.service.ProductRecommendationChatbotService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductRecommendationChatbotServiceTests {

    @Mock
    private SanPhamChiTietRepository sanPhamChiTietRepository;

    @Mock
    private HinhAnhSanPhamRepository hinhAnhSanPhamRepository;

    @Test
    void recommendsVariantMatchingBrandColorSizeAndBudget() {
        ProductRecommendationChatbotService service = new ProductRecommendationChatbotService(
                sanPhamChiTietRepository, hinhAnhSanPhamRepository);
        SanPhamChiTiet matchingVariant = variant(
                1, 101, "Giày Nike Air Force 1 07", "Nike", "42", "Trắng", "Cổ thấp", "4500000", 8);
        SanPhamChiTiet overBudgetVariant = variant(
                2, 102, "Giày Nike Air Jordan 1 High", "Nike", "42", "Trắng", "Cổ cao", "6200000", 6);
        SanPhamChiTiet otherVariant = variant(
                3, 103, "Giày Adidas Samba", "Adidas", "42", "Đen", "Cổ thấp", "3800000", 12);
        when(sanPhamChiTietRepository.findActiveForSale()).thenReturn(List.of(overBudgetVariant, otherVariant, matchingVariant));

        ChatbotRecommendationResponse response = service.recommend("Tôi muốn Nike trắng size 42 dưới 5 triệu");

        assertThat(response.suggestions()).hasSize(1);
        assertThat(response.suggestions().get(0).productName()).isEqualTo("Giày Nike Air Force 1 07");
        assertThat(response.suggestions().get(0).variantSummary()).contains("42", "Trắng");
        assertThat(response.suggestions().get(0).productUrl()).isEqualTo("/mua-hang/san-pham/101");
    }

    @Test
    void emptyQuestionReturnsAvailableProducts() {
        ProductRecommendationChatbotService service = new ProductRecommendationChatbotService(
                sanPhamChiTietRepository, hinhAnhSanPhamRepository);
        SanPhamChiTiet nikeVariant = variant(
                1, 101, "Giày Nike Air Force 1 07", "Nike", "42", "Trắng", "Cổ thấp", "4500000", 8);
        SanPhamChiTiet adidasVariant = variant(
                2, 102, "Giày Adidas Samba", "Adidas", "41", "Đen", "Cổ thấp", "3800000", 12);
        when(sanPhamChiTietRepository.findActiveForSale()).thenReturn(List.of(nikeVariant, adidasVariant));

        ChatbotRecommendationResponse response = service.recommend("");

        assertThat(response.suggestions()).hasSize(2);
        assertThat(response.message()).contains("gợi ý");
    }

    @Test
    void goodPriceQuestionSortsSuggestionsFromLowToHigh() {
        ProductRecommendationChatbotService service = new ProductRecommendationChatbotService(
                sanPhamChiTietRepository, hinhAnhSanPhamRepository);
        SanPhamChiTiet expensiveVariant = variant(
                1, 101, "Giày Nike Air Jordan 1 High", "Nike", "42", "Trắng", "Cổ cao", "6200000", 6);
        SanPhamChiTiet cheapVariant = variant(
                2, 102, "Giày Adidas Samba", "Adidas", "41", "Đen", "Cổ thấp", "3800000", 12);
        when(sanPhamChiTietRepository.findActiveForSale()).thenReturn(List.of(expensiveVariant, cheapVariant));

        ChatbotRecommendationResponse response = service.recommend("Gợi ý giá tốt");

        assertThat(response.suggestions())
                .extracting(ChatbotProductSuggestion::price)
                .containsExactly(new BigDecimal("3800000"), new BigDecimal("6200000"));
    }

    @Test
    void ignoresOutOfStockVariants() {
        ProductRecommendationChatbotService service = new ProductRecommendationChatbotService(
                sanPhamChiTietRepository, hinhAnhSanPhamRepository);
        SanPhamChiTiet outOfStockVariant = variant(
                1, 101, "Giày Nike Air Force 1 07", "Nike", "42", "Trắng", "Cổ thấp", "4500000", 0);
        SanPhamChiTiet availableVariant = variant(
                2, 102, "Giày Nike Dunk Low", "Nike", "41", "Đen", "Cổ thấp", "3900000", 5);
        when(sanPhamChiTietRepository.findActiveForSale()).thenReturn(List.of(outOfStockVariant, availableVariant));

        ChatbotRecommendationResponse response = service.recommend("Nike");

        assertThat(response.suggestions()).extracting(ChatbotProductSuggestion::productName).containsExactly("Giày Nike Dunk Low");
    }

    private SanPhamChiTiet variant(
            Integer variantId,
            Integer productId,
            String productName,
            String categoryName,
            String sizeName,
            String colorName,
            String styleName,
            String price,
            int stock) {
        DanhMuc category = new DanhMuc();
        category.setId(productId + 1000);
        category.setTenDanhMuc(categoryName);
        category.setTrangThai(true);

        SanPham product = new SanPham();
        product.setId(productId);
        product.setDanhMuc(category);
        product.setTenSanPham(productName);
        product.setTrangThai(true);

        KichThuoc size = new KichThuoc();
        size.setId(variantId + 2000);
        size.setTenKichThuoc(sizeName);
        size.setTrangThai(true);

        MauSac color = new MauSac();
        color.setId(variantId + 3000);
        color.setTenMau(colorName);
        color.setTrangThai(true);

        KieuDang style = new KieuDang();
        style.setId(variantId + 4000);
        style.setTenKieuDang(styleName);
        style.setTrangThai(true);

        SanPhamChiTiet variant = new SanPhamChiTiet();
        variant.setId(variantId);
        variant.setSanPham(product);
        variant.setKichThuoc(size);
        variant.setMauSac(color);
        variant.setKieuDang(style);
        variant.setGiaBan(new BigDecimal(price));
        variant.setSoLuong(stock);
        variant.setTrangThai(true);
        return variant;
    }
}

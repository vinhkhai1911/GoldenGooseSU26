package com.example.datn_su26.service;

import com.example.datn_su26.dto.ChatbotProductSuggestion;
import com.example.datn_su26.dto.ChatbotRecommendationResponse;
import com.example.datn_su26.entity.DanhMuc;
import com.example.datn_su26.entity.HinhAnhSanPham;
import com.example.datn_su26.entity.KichThuoc;
import com.example.datn_su26.entity.KieuDang;
import com.example.datn_su26.entity.MauSac;
import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.repository.HinhAnhSanPhamRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ProductRecommendationChatbotService {

    private static final int MAX_SUGGESTIONS = 4;
    private static final BigDecimal ONE_THOUSAND = new BigDecimal("1000");
    private static final BigDecimal ONE_MILLION = new BigDecimal("1000000");
    private static final Pattern NUMBER_WITH_UNIT = Pattern.compile("(\\d+(?:[\\.,]\\d+)?)\\s*(trieu|tr|m|nghin|ngan|k)?\\b");
    private static final Set<String> STOP_WORDS = Set.of(
            "toi", "minh", "em", "anh", "chi", "ban", "can", "muon", "tim", "goi", "y", "cho",
            "san", "pham", "sneaker", "giay", "doi", "mua", "co", "khong", "voi", "la",
            "mau", "size", "kich", "thuoc", "kieu", "dang", "gia", "duoi", "tren", "tam", "khoang",
            "da", "re", "tot", "dep", "phu", "hop", "trieu", "nghin", "ngan", "vnd", "dong");

    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final HinhAnhSanPhamRepository hinhAnhSanPhamRepository;

    public ProductRecommendationChatbotService(
            SanPhamChiTietRepository sanPhamChiTietRepository,
            HinhAnhSanPhamRepository hinhAnhSanPhamRepository) {
        this.sanPhamChiTietRepository = sanPhamChiTietRepository;
        this.hinhAnhSanPhamRepository = hinhAnhSanPhamRepository;
    }

    public ChatbotRecommendationResponse recommend(String rawMessage) {
        String normalizedMessage = normalize(rawMessage);
        List<String> tokens = extractTokens(normalizedMessage);
        BigDecimal maxPrice = parseMaxPrice(normalizedMessage);

        boolean priceFirst = isPriceFirstQuestion(normalizedMessage);
        Comparator<ScoredVariant> comparator = priceFirst
                ? Comparator.<ScoredVariant, BigDecimal>comparing(scoredVariant -> safePrice(scoredVariant.variant()))
                        .thenComparing(Comparator.comparingInt(ScoredVariant::score).reversed())
                : Comparator.comparingInt(ScoredVariant::score).reversed()
                        .thenComparing(scoredVariant -> safePrice(scoredVariant.variant()));
        List<ScoredVariant> scoredVariants = sanPhamChiTietRepository.findActiveForSale().stream()
                .filter(this::isAvailableForRecommendation)
                .map(variant -> new ScoredVariant(variant, score(variant, tokens, normalizedMessage, maxPrice)))
                .filter(scoredVariant -> scoredVariant.score() > 0)
                .sorted(comparator)
                .toList();

        Map<Integer, ScoredVariant> bestByProduct = new LinkedHashMap<>();
        for (ScoredVariant scoredVariant : scoredVariants) {
            Integer productId = scoredVariant.variant().getSanPham().getId();
            if (productId != null && !bestByProduct.containsKey(productId)) {
                bestByProduct.put(productId, scoredVariant);
            }
            if (bestByProduct.size() >= MAX_SUGGESTIONS) {
                break;
            }
        }

        List<ChatbotProductSuggestion> suggestions = bestByProduct.values().stream()
                .map(scoredVariant -> toSuggestion(scoredVariant.variant()))
                .toList();

        return new ChatbotRecommendationResponse(responseMessage(rawMessage, suggestions), suggestions);
    }

    private boolean isAvailableForRecommendation(SanPhamChiTiet variant) {
        if (variant == null || !variant.isDangHoatDong()) {
            return false;
        }
        SanPham product = variant.getSanPham();
        if (product == null || !product.isDangHoatDong()) {
            return false;
        }
        DanhMuc category = product.getDanhMuc();
        if (category != null && !category.isDangHoatDong()) {
            return false;
        }
        return variant.getGiaBan() != null
                && variant.getGiaBan().compareTo(BigDecimal.ZERO) > 0
                && variant.getSoLuong() != null
                && variant.getSoLuong() > 0;
    }

    private int score(
            SanPhamChiTiet variant,
            List<String> tokens,
            String normalizedMessage,
            BigDecimal maxPrice) {
        BigDecimal price = safePrice(variant);
        if (maxPrice != null && price.compareTo(maxPrice) > 0) {
            return 0;
        }

        SanPham product = variant.getSanPham();
        DanhMuc category = product.getDanhMuc();
        String productText = normalize(text(product.getTenSanPham()) + " " + text(category != null ? category.getTenDanhMuc() : ""));
        String attributeText = normalize(variantSummary(variant));
        String allText = productText + " " + attributeText;
        int score = 0;
        int matchedTokenCount = 0;

        if (tokens.isEmpty()) {
            score += 6;
        }

        for (String token : tokens) {
            boolean matchedCurrentToken = false;
            if (productText.contains(token)) {
                score += 18;
                matchedCurrentToken = true;
            } else if (attributeText.contains(token)) {
                score += 14;
                matchedCurrentToken = true;
            } else if (allText.contains(token)) {
                score += 8;
                matchedCurrentToken = true;
            }
            if (matchedCurrentToken) {
                matchedTokenCount++;
            }
        }

        if (!productText.isBlank() && normalizedMessage.contains(productText.trim())) {
            score += 18;
            matchedTokenCount++;
        }
        if (maxPrice != null) {
            score += 12;
        }
        int requiredMatches = tokens.size() <= 2 ? 1 : 2;
        if (!tokens.isEmpty() && matchedTokenCount < requiredMatches) {
            return 0;
        }
        score += Math.min(variant.getSoLuong(), 20) / 4;
        return score;
    }

    private ChatbotProductSuggestion toSuggestion(SanPhamChiTiet variant) {
        SanPham product = variant.getSanPham();
        DanhMuc category = product.getDanhMuc();
        Integer productId = product.getId();
        return new ChatbotProductSuggestion(
                productId,
                variant.getId(),
                fallback(product.getTenSanPham(), "Sản phẩm"),
                category != null ? fallback(category.getTenDanhMuc(), "Sneaker") : "Sneaker",
                variantSummary(variant),
                variant.getGiaBan(),
                variant.getSoLuong(),
                productImageUrl(product),
                productId != null ? "/mua-hang/san-pham/" + productId : "/mua-hang/san-pham");
    }

    private String productImageUrl(SanPham product) {
        List<HinhAnhSanPham> images = hinhAnhSanPhamRepository.findBySanPhamOrderByIdDesc(product);
        if (images == null) {
            return null;
        }
        return images.stream()
                .filter(Objects::nonNull)
                .filter(HinhAnhSanPham::isDangHoatDong)
                .map(HinhAnhSanPham::getUrl)
                .filter(StringUtils::hasText)
                .findFirst()
                .orElse(null);
    }

    private String responseMessage(String rawMessage, List<ChatbotProductSuggestion> suggestions) {
        if (suggestions.isEmpty()) {
            return "Mình chưa tìm thấy mẫu thật khớp. Bạn thử nhập hãng, màu, size hoặc khoảng giá cụ thể hơn nhé.";
        }
        if (rawMessage == null || rawMessage.trim().isBlank()) {
            return "Mình gợi ý vài mẫu đang có sẵn hàng, giá tốt cho bạn.";
        }
        return "Mình tìm thấy vài mẫu phù hợp với nhu cầu của bạn.";
    }

    private boolean isPriceFirstQuestion(String normalizedMessage) {
        return normalizedMessage.contains("gia tot")
                || normalizedMessage.contains("gia re")
                || normalizedMessage.contains("tu thap den cao")
                || normalizedMessage.contains("re nhat")
                || normalizedMessage.contains("sap xep gia");
    }

    private List<String> extractTokens(String normalizedMessage) {
        if (normalizedMessage == null || normalizedMessage.isBlank()) {
            return List.of();
        }
        String[] rawTokens = normalizedMessage.split("[^a-z0-9]+");
        List<String> tokens = new ArrayList<>();
        for (String token : rawTokens) {
            if (token.isBlank() || STOP_WORDS.contains(token)) {
                continue;
            }
            if (token.matches("\\d+")) {
                long numericToken;
                try {
                    numericToken = Long.parseLong(token);
                } catch (NumberFormatException exception) {
                    continue;
                }
                if (numericToken < 30 || numericToken > 50) {
                    continue;
                }
            }
            tokens.add(token);
        }
        return tokens.stream().distinct().toList();
    }

    private BigDecimal parseMaxPrice(String normalizedMessage) {
        if (normalizedMessage == null || normalizedMessage.isBlank()) {
            return null;
        }
        boolean hasPriceCue = normalizedMessage.contains("gia")
                || normalizedMessage.contains("duoi")
                || normalizedMessage.contains("toi da")
                || normalizedMessage.contains("tam")
                || normalizedMessage.contains("khoang")
                || normalizedMessage.contains("trieu")
                || normalizedMessage.contains("nghin")
                || normalizedMessage.contains("ngan");
        BigDecimal maxPrice = null;
        Matcher matcher = NUMBER_WITH_UNIT.matcher(normalizedMessage);
        while (matcher.find()) {
            String unit = matcher.group(2);
            if (!hasPriceCue && unit == null) {
                continue;
            }
            BigDecimal amount = new BigDecimal(matcher.group(1).replace(',', '.'));
            if (unit == null && isLikelySizeNumber(normalizedMessage, matcher.start(), amount)) {
                continue;
            }
            BigDecimal price = convertToVnd(amount, unit, hasPriceCue);
            if (maxPrice == null || price.compareTo(maxPrice) > 0) {
                maxPrice = price;
            }
        }
        return maxPrice;
    }

    private boolean isLikelySizeNumber(String normalizedMessage, int matchStart, BigDecimal amount) {
        if (amount.compareTo(new BigDecimal("30")) < 0 || amount.compareTo(new BigDecimal("50")) > 0) {
            return false;
        }
        String prefix = normalizedMessage.substring(Math.max(0, matchStart - 16), matchStart);
        return prefix.contains("size") || prefix.contains("kich thuoc");
    }

    private BigDecimal convertToVnd(BigDecimal amount, String unit, boolean hasPriceCue) {
        if (unit == null) {
            return hasPriceCue && amount.compareTo(ONE_THOUSAND) < 0 ? amount.multiply(ONE_MILLION) : amount;
        }
        return switch (unit) {
            case "trieu", "tr", "m" -> amount.multiply(ONE_MILLION);
            case "nghin", "ngan", "k" -> amount.multiply(ONE_THOUSAND);
            default -> amount;
        };
    }

    private BigDecimal safePrice(SanPhamChiTiet variant) {
        return variant.getGiaBan() != null ? variant.getGiaBan() : BigDecimal.ZERO;
    }

    private String variantSummary(SanPhamChiTiet variant) {
        return String.join(" · ", List.of(
                fallback(name(variant.getKichThuoc()), "N/A"),
                fallback(name(variant.getMauSac()), "N/A"),
                fallback(name(variant.getKieuDang()), "N/A")));
    }

    private String name(KichThuoc kichThuoc) {
        return kichThuoc != null ? kichThuoc.getTenKichThuoc() : null;
    }

    private String name(MauSac mauSac) {
        return mauSac != null ? mauSac.getTenMau() : null;
    }

    private String name(KieuDang kieuDang) {
        return kieuDang != null ? kieuDang.getTenKieuDang() : null;
    }

    private String fallback(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private String text(String value) {
        return value == null ? "" : value;
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        return Normalizer.normalize(value, Normalizer.Form.NFD)
                .replace('\u0110', 'D')
                .replace('\u0111', 'd')
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }

    private record ScoredVariant(SanPhamChiTiet variant, int score) {
    }
}

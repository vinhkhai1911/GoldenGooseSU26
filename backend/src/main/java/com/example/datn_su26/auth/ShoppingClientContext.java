package com.example.datn_su26.auth;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import org.springframework.util.StringUtils;

public final class ShoppingClientContext {

    public static final String CLIENT_KEY_PARAM = "clientKey";
    public static final String CLIENT_KEY_HEADER = "X-Shopping-Client-Key";

    private static final int MAX_CLIENT_KEY_LENGTH = 64;
    private static final Pattern UNSAFE_CLIENT_KEY_CHARS = Pattern.compile("[^A-Za-z0-9_-]");

    private ShoppingClientContext() {
    }

    public static String resolveClientKey(HttpServletRequest request) {
        String clientKey = StringUtils.trimWhitespace(request.getParameter(CLIENT_KEY_PARAM));
        if (!StringUtils.hasText(clientKey)) {
            clientKey = StringUtils.trimWhitespace(request.getHeader(CLIENT_KEY_HEADER));
        }
        return sanitizeClientKey(clientKey);
    }

    public static String resolveOrCreateClientKey(HttpServletRequest request) {
        String clientKey = resolveClientKey(request);
        if (StringUtils.hasText(clientKey)) {
            return clientKey;
        }
        return sanitizeClientKey(request.getSession(true).getId());
    }

    public static String appendClientKey(HttpServletRequest request, String path) {
        String clientKey = resolveClientKey(request);
        if (!StringUtils.hasText(clientKey) || !StringUtils.hasText(path)) {
            return path;
        }

        int fragmentIndex = path.indexOf('#');
        String pathAndQuery = fragmentIndex >= 0 ? path.substring(0, fragmentIndex) : path;
        String fragment = fragmentIndex >= 0 ? path.substring(fragmentIndex) : "";

        if (hasClientKeyParameter(pathAndQuery)) {
            return path;
        }

        char separator = pathAndQuery.contains("?") ? '&' : '?';
        return pathAndQuery + separator + CLIENT_KEY_PARAM + "="
                + URLEncoder.encode(clientKey, StandardCharsets.UTF_8) + fragment;
    }

    private static boolean hasClientKeyParameter(String pathAndQuery) {
        int queryIndex = pathAndQuery.indexOf('?');
        if (queryIndex < 0 || queryIndex == pathAndQuery.length() - 1) {
            return false;
        }

        String query = pathAndQuery.substring(queryIndex + 1);
        for (String parameter : query.split("&")) {
            int valueIndex = parameter.indexOf('=');
            String parameterName = valueIndex >= 0 ? parameter.substring(0, valueIndex) : parameter;
            if (CLIENT_KEY_PARAM.equals(parameterName)) {
                return true;
            }
        }
        return false;
    }

    private static String sanitizeClientKey(String clientKey) {
        if (!StringUtils.hasText(clientKey)) {
            return "";
        }

        String safeClientKey = UNSAFE_CLIENT_KEY_CHARS.matcher(clientKey).replaceAll("");
        if (safeClientKey.length() > MAX_CLIENT_KEY_LENGTH) {
            return safeClientKey.substring(0, MAX_CLIENT_KEY_LENGTH);
        }
        return safeClientKey;
    }
}

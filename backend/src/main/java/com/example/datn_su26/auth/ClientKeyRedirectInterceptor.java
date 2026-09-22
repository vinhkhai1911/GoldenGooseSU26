package com.example.datn_su26.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

@Component
public class ClientKeyRedirectInterceptor implements HandlerInterceptor {

    private static final String REDIRECT_PREFIX = "redirect:";

    @Override
    public void postHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler,
            ModelAndView modelAndView) {
        if (modelAndView == null || modelAndView.wasCleared()) {
            return;
        }

        String viewName = modelAndView.getViewName();
        if (StringUtils.hasText(viewName) && viewName.startsWith(REDIRECT_PREFIX)) {
            String target = viewName.substring(REDIRECT_PREFIX.length());
            modelAndView.setViewName(REDIRECT_PREFIX + appendClientKey(request, target));
            return;
        }

        if (modelAndView.getView() instanceof RedirectView redirectView) {
            redirectView.setUrl(appendClientKey(request, redirectView.getUrl()));
        }
    }

    private String appendClientKey(HttpServletRequest request, String target) {
        if (!isInternalRedirect(target)) {
            return target;
        }
        return ShoppingClientContext.appendClientKey(request, target);
    }

    private boolean isInternalRedirect(String target) {
        return StringUtils.hasText(target)
                && !target.startsWith("//")
                && !target.contains("://");
    }
}

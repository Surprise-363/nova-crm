package com.nova.crm.security;

import com.nova.crm.common.BizException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static LoginUser current() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof LoginUser user) {
            return user;
        }
        throw new BizException(401, "登录状态失效，请重新登录");
    }

    public static Long userId() {
        return current().id();
    }

    public static boolean allScope() {
        return current().dataScope() == 1;
    }

    public static void ensureOwner(Long ownerId) {
        if (!allScope() && !userId().equals(ownerId)) {
            throw new BizException(403, "无权操作该数据");
        }
    }
}
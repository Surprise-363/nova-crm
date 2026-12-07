package com.nova.crm.system.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.nova.crm.common.BizException;
import com.nova.crm.security.JwtUtil;
import com.nova.crm.security.LoginUser;
import com.nova.crm.security.SecurityUtils;
import com.nova.crm.system.entity.SysRole;
import com.nova.crm.system.entity.SysUser;
import com.nova.crm.system.mapper.SysRoleMapper;
import com.nova.crm.system.mapper.SysUserMapper;
import io.jsonwebtoken.Claims;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    @Data
    public static class LoginReq {
        private String username;
        private String password;
    }

    public Map<String, Object> login(LoginReq req) {
        if (!StringUtils.hasText(req.getUsername()) || !StringUtils.hasText(req.getPassword())) {
            throw new BizException("请输入用户名和密码");
        }
        SysUser user = userMapper.selectOne(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUsername, req.getUsername().trim()));
        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BizException("用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException("账号已停用，请联系管理员");
        }
        SysRole role = user.getRoleId() == null ? null : roleMapper.selectById(user.getRoleId());
        List<String> perms = permsOf(role);
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getNickname(),
                role == null || role.getDataScope() == null ? 4 : role.getDataScope(), perms);

        SysUser touch = new SysUser();
        touch.setId(user.getId());
        touch.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(touch);

        Map<String, Object> data = new HashMap<>();
        data.put("accessToken", jwtUtil.createAccessToken(loginUser));
        data.put("refreshToken", jwtUtil.createRefreshToken(user.getId(), user.getUsername()));
        return data;
    }

    public Map<String, Object> refresh(String refreshToken) {
        if (!StringUtils.hasText(refreshToken)) {
            throw new BizException(401, "刷新令牌不能为空");
        }
        Claims claims;
        try {
            claims = jwtUtil.parse(refreshToken);
        } catch (Exception e) {
            throw new BizException(401, "登录已过期，请重新登录");
        }
        if (!JwtUtil.TYPE_REFRESH.equals(claims.get("type", String.class))) {
            throw new BizException(401, "无效的刷新令牌");
        }
        Long userId = Long.valueOf(claims.getSubject());
        SysUser user = userMapper.selectById(userId);
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException(401, "账号不可用，请重新登录");
        }
        SysRole role = user.getRoleId() == null ? null : roleMapper.selectById(user.getRoleId());
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getNickname(),
                role == null || role.getDataScope() == null ? 4 : role.getDataScope(), permsOf(role));
        return Map.of("accessToken", jwtUtil.createAccessToken(loginUser));
    }

    public Map<String, Object> me() {
        LoginUser current = SecurityUtils.current();
        SysUser user = userMapper.selectById(current.id());
        if (user == null) {
            throw new BizException(401, "用户不存在");
        }
        SysRole role = user.getRoleId() == null ? null : roleMapper.selectById(user.getRoleId());
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("nickname", user.getNickname());
        userInfo.put("phone", user.getPhone());
        userInfo.put("email", user.getEmail());
        userInfo.put("roleId", user.getRoleId());
        Map<String, Object> roleInfo = new HashMap<>();
        roleInfo.put("id", role == null ? 0L : role.getId());
        roleInfo.put("name", role == null ? "未分配" : role.getName());
        roleInfo.put("code", role == null ? "" : role.getCode());
        roleInfo.put("dataScope", role == null || role.getDataScope() == null ? 4 : role.getDataScope());
        Map<String, Object> data = new HashMap<>();
        data.put("user", userInfo);
        data.put("role", roleInfo);
        data.put("perms", permsOf(role));
        return data;
    }

    public void changePassword(String oldPassword, String newPassword) {
        if (!StringUtils.hasText(newPassword) || newPassword.length() < 6) {
            throw new BizException("新密码长度不能少于 6 位");
        }
        LoginUser current = SecurityUtils.current();
        SysUser user = userMapper.selectById(current.id());
        if (user == null || !passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BizException("原密码不正确");
        }
        SysUser update = new SysUser();
        update.setId(user.getId());
        update.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(update);
    }

    public List<String> permsOf(SysRole role) {
        if (role == null || role.getStatus() == null || role.getStatus() != 1) {
            return List.of();
        }
        if ("admin".equals(role.getCode())) {
            return PermCatalog.allCodes();
        }
        if (!StringUtils.hasText(role.getPerms())) {
            return List.of();
        }
        return List.of(role.getPerms().trim().split("\\s+"));
    }
}
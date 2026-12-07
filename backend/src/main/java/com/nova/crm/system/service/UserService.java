package com.nova.crm.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nova.crm.common.BizException;
import com.nova.crm.common.PageResult;
import com.nova.crm.security.SecurityUtils;
import com.nova.crm.system.entity.SysRole;
import com.nova.crm.system.entity.SysUser;
import com.nova.crm.system.mapper.SysRoleMapper;
import com.nova.crm.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;

    public PageResult<SysUser> page(long page, long size, String keyword) {
        LambdaQueryWrapper<SysUser> wrapper = Wrappers.<SysUser>lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysUser::getUsername, keyword.trim())
                    .or().like(SysUser::getNickname, keyword.trim())
                    .or().like(SysUser::getPhone, keyword.trim()));
        }
        wrapper.orderByAsc(SysUser::getId);
        Page<SysUser> result = userMapper.selectPage(new Page<>(page, size), wrapper);
        Map<Long, SysRole> roles = roleMapper.selectList(null).stream()
                .collect(Collectors.toMap(SysRole::getId, Function.identity()));
        result.getRecords().forEach(user -> {
            SysRole role = roles.get(user.getRoleId());
            if (role != null) {
                user.setRoleName(role.getName());
                user.setRoleCode(role.getCode());
            }
            user.setPassword(null);
        });
        return PageResult.of(result.getRecords(), result.getTotal());
    }

    public List<Map<String, Object>> options() {
        List<SysUser> users = userMapper.selectList(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getStatus, 1).orderByAsc(SysUser::getId));
        return users.stream()
                .<Map<String, Object>>map(u -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("id", u.getId());
                    item.put("nickname", u.getNickname());
                    item.put("username", u.getUsername());
                    return item;
                })
                .toList();
    }

    public void create(SysUser user) {
        if (!StringUtils.hasText(user.getUsername()) || !StringUtils.hasText(user.getNickname())) {
            throw new BizException("用户名与姓名不能为空");
        }
        String username = user.getUsername().trim();
        if (userMapper.selectCount(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, username)) > 0) {
            throw new BizException("用户名已存在");
        }
        if (!StringUtils.hasText(user.getPassword()) || user.getPassword().length() < 6) {
            throw new BizException("初始密码不能少于 6 位");
        }
        if (user.getRoleId() == null || roleMapper.selectById(user.getRoleId()) == null) {
            throw new BizException("请选择有效的角色");
        }
        user.setId(null);
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(user.getStatus() == null ? 1 : user.getStatus());
        userMapper.insert(user);
    }

    public void update(SysUser user) {
        SysUser exist = userMapper.selectById(user.getId());
        if (exist == null) {
            throw new BizException("用户不存在");
        }
        if (user.getRoleId() != null && roleMapper.selectById(user.getRoleId()) == null) {
            throw new BizException("请选择有效的角色");
        }
        if (exist.getId() == 1L) {
            user.setRoleId(1L);
            user.setStatus(1);
        }
        SysUser update = new SysUser();
        update.setId(exist.getId());
        update.setNickname(user.getNickname());
        update.setPhone(user.getPhone());
        update.setEmail(user.getEmail());
        update.setRoleId(user.getRoleId());
        update.setStatus(user.getStatus());
        update.setRemark(user.getRemark());
        userMapper.updateById(update);
    }

    public void delete(Long id) {
        if (id == 1L) {
            throw new BizException("内置管理员账号不可删除");
        }
        if (id.equals(SecurityUtils.userId())) {
            throw new BizException("不能删除当前登录账号");
        }
        userMapper.deleteById(id);
    }

    public void resetPassword(Long id, String password) {
        SysUser exist = userMapper.selectById(id);
        if (exist == null) {
            throw new BizException("用户不存在");
        }
        String raw = StringUtils.hasText(password) ? password : "admin123";
        if (raw.length() < 6) {
            throw new BizException("密码不能少于 6 位");
        }
        SysUser update = new SysUser();
        update.setId(id);
        update.setPassword(passwordEncoder.encode(raw));
        userMapper.updateById(update);
    }
}
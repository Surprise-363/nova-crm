package com.nova.crm.system.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.nova.crm.common.BizException;
import com.nova.crm.system.entity.SysRole;
import com.nova.crm.system.entity.SysUser;
import com.nova.crm.system.mapper.SysRoleMapper;
import com.nova.crm.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final SysRoleMapper roleMapper;
    private final SysUserMapper userMapper;

    public List<SysRole> list() {
        List<SysRole> roles = roleMapper.selectList(Wrappers.<SysRole>lambdaQuery().orderByAsc(SysRole::getId));
        roles.forEach(role -> role.setUserCount(
                userMapper.selectCount(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getRoleId, role.getId()))));
        return roles;
    }

    public void create(SysRole role) {
        validate(role, null);
        role.setId(null);
        role.setStatus(role.getStatus() == null ? 1 : role.getStatus());
        role.setDataScope(role.getDataScope() == null ? 4 : role.getDataScope());
        role.setPerms(normalizePerms(role.getPerms()));
        roleMapper.insert(role);
    }

    public void update(SysRole role) {
        SysRole exist = roleMapper.selectById(role.getId());
        if (exist == null) {
            throw new BizException("角色不存在");
        }
        if (exist.getId() == 1L) {
            throw new BizException("内置管理员角色不可修改");
        }
        validate(role, exist.getId());
        SysRole update = new SysRole();
        update.setId(exist.getId());
        update.setName(role.getName());
        update.setCode(role.getCode());
        update.setDataScope(role.getDataScope());
        update.setPerms(normalizePerms(role.getPerms()));
        update.setStatus(role.getStatus());
        update.setRemark(role.getRemark());
        roleMapper.updateById(update);
    }

    public void delete(Long id) {
        if (id == 1L) {
            throw new BizException("内置管理员角色不可删除");
        }
        long users = userMapper.selectCount(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getRoleId, id));
        if (users > 0) {
            throw new BizException("该角色下存在用户，无法删除");
        }
        roleMapper.deleteById(id);
    }

    private void validate(SysRole role, Long selfId) {
        if (!StringUtils.hasText(role.getName()) || !StringUtils.hasText(role.getCode())) {
            throw new BizException("角色名称与编码不能为空");
        }
        Long count = roleMapper.selectCount(Wrappers.<SysRole>lambdaQuery()
                .eq(SysRole::getCode, role.getCode().trim())
                .ne(selfId != null, SysRole::getId, selfId));
        if (count > 0) {
            throw new BizException("角色编码已存在");
        }
        role.setCode(role.getCode().trim());
        role.setName(role.getName().trim());
    }

    private String normalizePerms(String perms) {
        if (!StringUtils.hasText(perms)) {
            return "";
        }
        return String.join(" ", perms.trim().split("\\s+"));
    }
}
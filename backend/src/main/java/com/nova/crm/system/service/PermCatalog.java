package com.nova.crm.system.service;

import java.util.List;

public final class PermCatalog {

    public record Item(String code, String name) {
    }

    public record Group(String group, List<Item> items) {
    }

    public static final List<Group> GROUPS = List.of(
            new Group("工作台", List.of(
                    new Item("crm:dashboard:view", "查看工作台"))),
            new Group("客户管理", List.of(
                    new Item("crm:customer:list", "客户列表"),
                    new Item("crm:customer:add", "新增客户"),
                    new Item("crm:customer:edit", "编辑客户"),
                    new Item("crm:customer:delete", "删除客户"),
                    new Item("crm:customer:import", "导入客户"),
                    new Item("crm:customer:export", "导出客户"))),
            new Group("联系人", List.of(
                    new Item("crm:contact:list", "联系人列表"),
                    new Item("crm:contact:add", "新增联系人"),
                    new Item("crm:contact:edit", "编辑联系人"),
                    new Item("crm:contact:delete", "删除联系人"))),
            new Group("线索管理", List.of(
                    new Item("crm:lead:list", "线索列表"),
                    new Item("crm:lead:add", "新增线索"),
                    new Item("crm:lead:edit", "编辑线索"),
                    new Item("crm:lead:delete", "删除线索"),
                    new Item("crm:lead:convert", "转化线索"))),
            new Group("商机管理", List.of(
                    new Item("crm:opportunity:list", "商机列表"),
                    new Item("crm:opportunity:add", "新增商机"),
                    new Item("crm:opportunity:edit", "编辑商机"),
                    new Item("crm:opportunity:delete", "删除商机"))),
            new Group("跟进记录", List.of(
                    new Item("crm:followup:list", "跟进列表"),
                    new Item("crm:followup:add", "新增跟进"),
                    new Item("crm:followup:edit", "编辑跟进"),
                    new Item("crm:followup:delete", "删除跟进"))),
            new Group("合同管理", List.of(
                    new Item("crm:contract:list", "合同列表"),
                    new Item("crm:contract:add", "新增合同"),
                    new Item("crm:contract:edit", "编辑合同"),
                    new Item("crm:contract:delete", "删除合同"))),
            new Group("回款管理", List.of(
                    new Item("crm:payment:list", "回款列表"),
                    new Item("crm:payment:add", "新增回款计划"),
                    new Item("crm:payment:edit", "编辑回款计划"),
                    new Item("crm:payment:delete", "删除回款计划"))),
            new Group("系统管理", List.of(
                    new Item("system:user:list", "用户列表"),
                    new Item("system:user:add", "新增用户"),
                    new Item("system:user:edit", "编辑用户"),
                    new Item("system:user:delete", "删除用户"),
                    new Item("system:user:reset", "重置密码"),
                    new Item("system:role:list", "角色列表"),
                    new Item("system:role:add", "新增角色"),
                    new Item("system:role:edit", "编辑角色"),
                    new Item("system:role:delete", "删除角色")))
    );

    private PermCatalog() {
    }

    public static List<String> allCodes() {
        return GROUPS.stream()
                .flatMap(g -> g.items().stream())
                .map(Item::code)
                .toList();
    }
}
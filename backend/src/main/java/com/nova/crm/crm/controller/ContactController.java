package com.nova.crm.crm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nova.crm.common.BizException;
import com.nova.crm.common.PageResult;
import com.nova.crm.common.R;
import com.nova.crm.crm.entity.Contact;
import com.nova.crm.crm.entity.Customer;
import com.nova.crm.crm.mapper.ContactMapper;
import com.nova.crm.crm.mapper.CustomerMapper;
import com.nova.crm.crm.service.RefDataService;
import com.nova.crm.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/contacts")
@RequiredArgsConstructor
public class ContactController {

    private final ContactMapper contactMapper;
    private final CustomerMapper customerMapper;
    private final RefDataService refDataService;

    @GetMapping
    @PreAuthorize("hasAuthority('crm:contact:list')")
    public R<PageResult<Contact>> page(@RequestParam(defaultValue = "1") long page,
                                       @RequestParam(defaultValue = "10") long size,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) Long customerId) {
        LambdaQueryWrapper<Contact> wrapper = Wrappers.<Contact>lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Contact::getName, keyword.trim())
                    .or().like(Contact::getPhone, keyword.trim())
                    .or().like(Contact::getEmail, keyword.trim()));
        }
        wrapper.eq(customerId != null, Contact::getCustomerId, customerId);
        if (!SecurityUtils.allScope()) {
            wrapper.eq(Contact::getOwnerId, SecurityUtils.userId());
        }
        wrapper.orderByDesc(Contact::getIsPrimary).orderByDesc(Contact::getUpdateTime);
        Page<Contact> result = contactMapper.selectPage(new Page<>(page, size), wrapper);
        enrich(result.getRecords());
        return R.ok(PageResult.of(result.getRecords(), result.getTotal()));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('crm:contact:add')")
    public R<Long> create(@RequestBody Contact contact) {
        validate(contact);
        Customer customer = requireCustomer(contact.getCustomerId());
        contact.setId(null);
        contact.setOwnerId(customer.getOwnerId());
        contact.setIsPrimary(contact.getIsPrimary() == null ? 0 : contact.getIsPrimary());
        contactMapper.insert(contact);
        resetPrimaries(contact.getCustomerId(), contact.getId(), contact.getIsPrimary());
        return R.ok(contact.getId());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('crm:contact:edit')")
    public R<Void> update(@PathVariable Long id, @RequestBody Contact contact) {
        Contact exist = requireContact(id);
        validate(contact);
        Customer customer = requireCustomer(contact.getCustomerId());
        Contact update = new Contact();
        update.setId(exist.getId());
        update.setCustomerId(customer.getId());
        update.setName(contact.getName().trim());
        update.setTitle(contact.getTitle());
        update.setPhone(contact.getPhone());
        update.setEmail(contact.getEmail());
        update.setWechat(contact.getWechat());
        update.setRemark(contact.getRemark());
        update.setIsPrimary(contact.getIsPrimary() == null ? 0 : contact.getIsPrimary());
        update.setOwnerId(customer.getOwnerId());
        contactMapper.updateById(update);
        resetPrimaries(customer.getId(), exist.getId(), update.getIsPrimary());
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('crm:contact:delete')")
    public R<Void> delete(@PathVariable Long id) {
        requireContact(id);
        contactMapper.deleteById(id);
        return R.ok();
    }

    private void validate(Contact contact) {
        if (contact.getCustomerId() == null) {
            throw new BizException("请选择所属客户");
        }
        if (!StringUtils.hasText(contact.getName())) {
            throw new BizException("联系人姓名不能为空");
        }
    }

    private Customer requireCustomer(Long customerId) {
        Customer customer = customerMapper.selectById(customerId);
        if (customer == null) {
            throw new BizException("所属客户不存在");
        }
        SecurityUtils.ensureOwner(customer.getOwnerId());
        return customer;
    }

    private Contact requireContact(Long id) {
        Contact contact = contactMapper.selectById(id);
        if (contact == null) {
            throw new BizException(404, "联系人不存在");
        }
        SecurityUtils.ensureOwner(contact.getOwnerId());
        return contact;
    }

    private void resetPrimaries(Long customerId, Long selfId, Integer isPrimary) {
        if (isPrimary != null && isPrimary == 1) {
            contactMapper.update(null, Wrappers.<Contact>lambdaUpdate()
                    .eq(Contact::getCustomerId, customerId)
                    .ne(Contact::getId, selfId)
                    .set(Contact::getIsPrimary, 0));
        }
    }

    private void enrich(List<Contact> contacts) {
        Map<Long, Customer> customers = refDataService.customers(contacts.stream()
                .map(Contact::getCustomerId).filter(Objects::nonNull).collect(Collectors.toSet()));
        Map<Long, String> users = refDataService.userNames(contacts.stream()
                .map(Contact::getOwnerId).filter(Objects::nonNull).collect(Collectors.toSet()));
        contacts.forEach(c -> {
            Customer customer = customers.get(c.getCustomerId());
            c.setCustomerName(customer == null ? null : customer.getName());
            c.setOwnerName(users.get(c.getOwnerId()));
        });
    }
}
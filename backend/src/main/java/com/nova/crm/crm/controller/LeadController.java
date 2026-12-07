package com.nova.crm.crm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nova.crm.common.BizException;
import com.nova.crm.common.PageResult;
import com.nova.crm.common.R;
import com.nova.crm.crm.entity.Contact;
import com.nova.crm.crm.entity.Customer;
import com.nova.crm.crm.entity.Lead;
import com.nova.crm.crm.mapper.ContactMapper;
import com.nova.crm.crm.mapper.CustomerMapper;
import com.nova.crm.crm.mapper.LeadMapper;
import com.nova.crm.crm.service.RefDataService;
import com.nova.crm.security.SecurityUtils;
import lombok.Data;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/leads")
@RequiredArgsConstructor
public class LeadController {

    private final LeadMapper leadMapper;
    private final CustomerMapper customerMapper;
    private final ContactMapper contactMapper;
    private final RefDataService refDataService;

    @GetMapping
    @PreAuthorize("hasAuthority('crm:lead:list')")
    public R<PageResult<Lead>> page(@RequestParam(defaultValue = "1") long page,
                                    @RequestParam(defaultValue = "10") long size,
                                    @RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) Integer status,
                                    @RequestParam(required = false) String source) {
        LambdaQueryWrapper<Lead> wrapper = Wrappers.<Lead>lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Lead::getName, keyword.trim())
                    .or().like(Lead::getCompany, keyword.trim())
                    .or().like(Lead::getPhone, keyword.trim()));
        }
        wrapper.eq(status != null, Lead::getStatus, status);
        wrapper.eq(StringUtils.hasText(source), Lead::getSource, source);
        if (!SecurityUtils.allScope()) {
            wrapper.eq(Lead::getOwnerId, SecurityUtils.userId());
        }
        wrapper.orderByDesc(Lead::getUpdateTime);
        Page<Lead> result = leadMapper.selectPage(new Page<>(page, size), wrapper);
        enrich(result.getRecords());
        return R.ok(PageResult.of(result.getRecords(), result.getTotal()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('crm:lead:list')")
    public R<Lead> detail(@PathVariable Long id) {
        Lead lead = requireLead(id);
        enrich(List.of(lead));
        return R.ok(lead);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('crm:lead:add')")
    public R<Long> create(@RequestBody Lead lead) {
        validate(lead);
        lead.setId(null);
        lead.setStatus(lead.getStatus() == null ? 1 : lead.getStatus());
        lead.setOwnerId(resolveOwner(lead.getOwnerId()));
        lead.setConvertedCustomerId(null);
        leadMapper.insert(lead);
        return R.ok(lead.getId());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('crm:lead:edit')")
    public R<Void> update(@PathVariable Long id, @RequestBody Lead lead) {
        Lead exist = requireLead(id);
        validate(lead);
        Lead update = new Lead();
        update.setId(exist.getId());
        update.setName(lead.getName().trim());
        update.setCompany(lead.getCompany());
        update.setPhone(lead.getPhone());
        update.setEmail(lead.getEmail());
        update.setSource(lead.getSource());
        update.setStatus(lead.getStatus());
        update.setRemark(lead.getRemark());
        if (SecurityUtils.allScope() && lead.getOwnerId() != null) {
            update.setOwnerId(lead.getOwnerId());
        }
        leadMapper.updateById(update);
        return R.ok();
    }

    @Data
    public static class ConvertReq {
        private Long customerId;
    }

    @PostMapping("/{id}/convert")
    @PreAuthorize("hasAuthority('crm:lead:convert')")
    public R<Map<String, Object>> convert(@PathVariable Long id, @RequestBody(required = false) ConvertReq req) {
        Lead lead = requireLead(id);
        if (lead.getStatus() != null && lead.getStatus() == 3) {
            throw new BizException("该线索已转化，请勿重复操作");
        }
        if (lead.getStatus() != null && lead.getStatus() == 4) {
            throw new BizException("已丢弃的线索不能转化");
        }
        Long customerId = req == null ? null : req.getCustomerId();
        if (customerId != null) {
            Customer customer = customerMapper.selectById(customerId);
            if (customer == null) {
                throw new BizException("目标客户不存在");
            }
            SecurityUtils.ensureOwner(customer.getOwnerId());
        } else {
            Customer customer = new Customer();
            customer.setName(StringUtils.hasText(lead.getCompany()) ? lead.getCompany().trim() : lead.getName().trim());
            customer.setIndustry(null);
            customer.setLevel("B");
            customer.setSource(lead.getSource());
            customer.setPhone(lead.getPhone());
            customer.setOwnerId(lead.getOwnerId());
            customer.setStatus(1);
            customer.setTags("线索转化");
            customer.setRemark("由线索「" + lead.getName() + "」转化");
            customerMapper.insert(customer);
            customerId = customer.getId();

            Contact contact = new Contact();
            contact.setCustomerId(customerId);
            contact.setName(lead.getName());
            contact.setPhone(lead.getPhone());
            contact.setEmail(lead.getEmail());
            contact.setIsPrimary(1);
            contact.setOwnerId(lead.getOwnerId());
            contact.setRemark("由线索转化");
            contactMapper.insert(contact);
        }
        Lead update = new Lead();
        update.setId(lead.getId());
        update.setStatus(3);
        update.setConvertedCustomerId(customerId);
        update.setLastFollowTime(LocalDateTime.now());
        leadMapper.updateById(update);
        return R.ok(Map.of("customerId", customerId));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('crm:lead:delete')")
    public R<Void> delete(@PathVariable Long id) {
        requireLead(id);
        leadMapper.deleteById(id);
        return R.ok();
    }

    private void validate(Lead lead) {
        if (!StringUtils.hasText(lead.getName())) {
            throw new BizException("线索联系人不能为空");
        }
        if (lead.getStatus() != null && (lead.getStatus() < 1 || lead.getStatus() > 4)) {
            throw new BizException("线索状态不合法");
        }
    }

    private Lead requireLead(Long id) {
        Lead lead = leadMapper.selectById(id);
        if (lead == null) {
            throw new BizException(404, "线索不存在或已删除");
        }
        SecurityUtils.ensureOwner(lead.getOwnerId());
        return lead;
    }

    private Long resolveOwner(Long requested) {
        if (SecurityUtils.allScope() && requested != null) {
            if (!refDataService.userNames(List.of(requested)).containsKey(requested)) {
                throw new BizException("负责人不存在");
            }
            return requested;
        }
        return SecurityUtils.userId();
    }

    private void enrich(List<Lead> leads) {
        Map<Long, String> users = refDataService.userNames(leads.stream()
                .map(Lead::getOwnerId).filter(Objects::nonNull).collect(Collectors.toSet()));
        Map<Long, Customer> customers = refDataService.customers(leads.stream()
                .map(Lead::getConvertedCustomerId).filter(Objects::nonNull).collect(Collectors.toSet()));
        leads.forEach(l -> {
            l.setOwnerName(users.get(l.getOwnerId()));
            Customer customer = customers.get(l.getConvertedCustomerId());
            l.setConvertedCustomerName(customer == null ? null : customer.getName());
        });
    }
}
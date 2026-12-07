package com.nova.crm.crm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nova.crm.common.BizException;
import com.nova.crm.common.PageResult;
import com.nova.crm.common.R;
import com.nova.crm.crm.entity.Customer;
import com.nova.crm.crm.entity.Followup;
import com.nova.crm.crm.entity.Lead;
import com.nova.crm.crm.mapper.CustomerMapper;
import com.nova.crm.crm.mapper.FollowupMapper;
import com.nova.crm.crm.mapper.LeadMapper;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/followups")
@RequiredArgsConstructor
public class FollowupController {

    private final FollowupMapper followupMapper;
    private final CustomerMapper customerMapper;
    private final LeadMapper leadMapper;
    private final RefDataService refDataService;

    @GetMapping
    @PreAuthorize("hasAuthority('crm:followup:list')")
    public R<PageResult<Followup>> page(@RequestParam(defaultValue = "1") long page,
                                        @RequestParam(defaultValue = "10") long size,
                                        @RequestParam(required = false) Long customerId,
                                        @RequestParam(required = false) Long leadId,
                                        @RequestParam(required = false) Integer type) {
        LambdaQueryWrapper<Followup> wrapper = Wrappers.<Followup>lambdaQuery();
        wrapper.eq(customerId != null, Followup::getCustomerId, customerId);
        wrapper.eq(leadId != null, Followup::getLeadId, leadId);
        wrapper.eq(type != null, Followup::getType, type);
        if (!SecurityUtils.allScope()) {
            wrapper.eq(Followup::getOwnerId, SecurityUtils.userId());
        }
        wrapper.orderByDesc(Followup::getCreateTime);
        Page<Followup> result = followupMapper.selectPage(new Page<>(page, size), wrapper);
        enrich(result.getRecords());
        return R.ok(PageResult.of(result.getRecords(), result.getTotal()));
    }

    @GetMapping("/agenda")
    @PreAuthorize("hasAuthority('crm:followup:list')")
    public R<List<Followup>> agenda(@RequestParam(defaultValue = "7") int days) {
        int span = Math.max(1, Math.min(days, 90));
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<Followup> wrapper = Wrappers.<Followup>lambdaQuery()
                .isNotNull(Followup::getNextTime)
                .ge(Followup::getNextTime, now.minusDays(2))
                .le(Followup::getNextTime, now.plusDays(span));
        if (!SecurityUtils.allScope()) {
            wrapper.eq(Followup::getOwnerId, SecurityUtils.userId());
        }
        wrapper.orderByAsc(Followup::getNextTime).last("LIMIT 30");
        List<Followup> list = followupMapper.selectList(wrapper);
        enrich(list);
        return R.ok(list);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('crm:followup:add')")
    public R<Long> create(@RequestBody Followup followup) {
        validate(followup);
        followup.setId(null);
        followup.setOwnerId(SecurityUtils.userId());
        followup.setType(followup.getType() == null ? 1 : followup.getType());
        checkTarget(followup);
        followupMapper.insert(followup);
        touchTarget(followup);
        return R.ok(followup.getId());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('crm:followup:edit')")
    public R<Void> update(@PathVariable Long id, @RequestBody Followup followup) {
        Followup exist = requireFollowup(id);
        validate(followup);
        checkTarget(followup);
        Followup update = new Followup();
        update.setId(exist.getId());
        update.setCustomerId(followup.getCustomerId());
        update.setLeadId(followup.getLeadId());
        update.setType(followup.getType() == null ? 1 : followup.getType());
        update.setContent(followup.getContent());
        update.setNextTime(followup.getNextTime());
        followupMapper.updateById(update);
        touchTarget(update);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('crm:followup:delete')")
    public R<Void> delete(@PathVariable Long id) {
        requireFollowup(id);
        followupMapper.deleteById(id);
        return R.ok();
    }

    private void validate(Followup followup) {
        if (!StringUtils.hasText(followup.getContent())) {
            throw new BizException("跟进内容不能为空");
        }
        if (followup.getCustomerId() == null && followup.getLeadId() == null) {
            throw new BizException("请选择跟进客户或线索");
        }
        if (followup.getType() != null && (followup.getType() < 1 || followup.getType() > 5)) {
            throw new BizException("跟进方式不合法");
        }
    }

    private void checkTarget(Followup followup) {
        if (followup.getCustomerId() != null) {
            Customer customer = customerMapper.selectById(followup.getCustomerId());
            if (customer == null) {
                throw new BizException("跟进客户不存在");
            }
            SecurityUtils.ensureOwner(customer.getOwnerId());
        }
        if (followup.getLeadId() != null) {
            Lead lead = leadMapper.selectById(followup.getLeadId());
            if (lead == null) {
                throw new BizException("跟进线索不存在");
            }
            SecurityUtils.ensureOwner(lead.getOwnerId());
        }
    }

    private void touchTarget(Followup followup) {
        LocalDateTime now = LocalDateTime.now();
        if (followup.getCustomerId() != null) {
            Customer touch = new Customer();
            touch.setId(followup.getCustomerId());
            touch.setLastFollowTime(now);
            customerMapper.updateById(touch);
        }
        if (followup.getLeadId() != null) {
            Lead touch = new Lead();
            touch.setId(followup.getLeadId());
            touch.setLastFollowTime(now);
            leadMapper.updateById(touch);
        }
    }

    private Followup requireFollowup(Long id) {
        Followup followup = followupMapper.selectById(id);
        if (followup == null) {
            throw new BizException(404, "跟进记录不存在");
        }
        SecurityUtils.ensureOwner(followup.getOwnerId());
        return followup;
    }

    private void enrich(List<Followup> followups) {
        Map<Long, Customer> customers = refDataService.customers(followups.stream()
                .map(Followup::getCustomerId).filter(Objects::nonNull).collect(Collectors.toSet()));
        Map<Long, Lead> leads = refDataService.leads(followups.stream()
                .map(Followup::getLeadId).filter(Objects::nonNull).collect(Collectors.toSet()));
        Map<Long, String> users = refDataService.userNames(followups.stream()
                .map(Followup::getOwnerId).filter(Objects::nonNull).collect(Collectors.toSet()));
        followups.forEach(f -> {
            Customer customer = customers.get(f.getCustomerId());
            f.setCustomerName(customer == null ? null : customer.getName());
            Lead lead = leads.get(f.getLeadId());
            f.setLeadName(lead == null ? null : lead.getName());
            f.setOwnerName(users.get(f.getOwnerId()));
        });
    }
}
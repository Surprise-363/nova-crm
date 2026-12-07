package com.nova.crm.crm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nova.crm.common.BizException;
import com.nova.crm.common.PageResult;
import com.nova.crm.common.R;
import com.nova.crm.crm.entity.Customer;
import com.nova.crm.crm.entity.Opportunity;
import com.nova.crm.crm.mapper.CustomerMapper;
import com.nova.crm.crm.mapper.OpportunityMapper;
import com.nova.crm.crm.service.RefDataService;
import com.nova.crm.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/opportunities")
@RequiredArgsConstructor
public class OpportunityController {

    private final OpportunityMapper opportunityMapper;
    private final CustomerMapper customerMapper;
    private final RefDataService refDataService;

    @GetMapping
    @PreAuthorize("hasAuthority('crm:opportunity:list')")
    public R<PageResult<Opportunity>> page(@RequestParam(defaultValue = "1") long page,
                                           @RequestParam(defaultValue = "10") long size,
                                           @RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) Integer stage,
                                           @RequestParam(required = false) Long customerId,
                                           @RequestParam(required = false) Long ownerId) {
        LambdaQueryWrapper<Opportunity> wrapper = buildWrapper(keyword, stage, customerId, ownerId);
        wrapper.orderByDesc(Opportunity::getUpdateTime);
        Page<Opportunity> result = opportunityMapper.selectPage(new Page<>(page, size), wrapper);
        enrich(result.getRecords());
        return R.ok(PageResult.of(result.getRecords(), result.getTotal()));
    }

    @GetMapping("/board")
    @PreAuthorize("hasAuthority('crm:opportunity:list')")
    public R<List<Opportunity>> board(@RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) Long ownerId) {
        LambdaQueryWrapper<Opportunity> wrapper = buildWrapper(keyword, null, null, ownerId);
        wrapper.orderByAsc(Opportunity::getStage).orderByDesc(Opportunity::getAmount).last("LIMIT 500");
        List<Opportunity> list = opportunityMapper.selectList(wrapper);
        enrich(list);
        return R.ok(list);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('crm:opportunity:add')")
    public R<Long> create(@RequestBody Opportunity opportunity) {
        validate(opportunity);
        Customer customer = requireCustomer(opportunity.getCustomerId());
        opportunity.setId(null);
        opportunity.setAmount(opportunity.getAmount() == null ? BigDecimal.ZERO : opportunity.getAmount());
        opportunity.setStage(opportunity.getStage() == null ? 1 : opportunity.getStage());
        opportunity.setProbability(probabilityOf(opportunity.getStage()));
        opportunity.setOwnerId(resolveOwner(opportunity.getOwnerId()));
        applyCloseDate(opportunity);
        if (customer.getOwnerId() != null && !SecurityUtils.allScope()) {
            opportunity.setOwnerId(customer.getOwnerId());
        }
        opportunityMapper.insert(opportunity);
        return R.ok(opportunity.getId());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('crm:opportunity:edit')")
    public R<Void> update(@PathVariable Long id, @RequestBody Opportunity opportunity) {
        Opportunity exist = requireOpportunity(id);
        validate(opportunity);
        Customer customer = requireCustomer(opportunity.getCustomerId());
        Opportunity update = new Opportunity();
        update.setId(exist.getId());
        update.setName(opportunity.getName().trim());
        update.setCustomerId(customer.getId());
        update.setAmount(opportunity.getAmount());
        update.setStage(opportunity.getStage());
        update.setProbability(probabilityOf(opportunity.getStage()));
        update.setExpectedCloseDate(opportunity.getExpectedCloseDate());
        applyCloseDate(update);
        update.setRemark(opportunity.getRemark());
        if (SecurityUtils.allScope() && opportunity.getOwnerId() != null) {
            update.setOwnerId(opportunity.getOwnerId());
        }
        opportunityMapper.updateById(update);
        return R.ok();
    }

    @PatchMapping("/{id}/stage")
    @PreAuthorize("hasAuthority('crm:opportunity:edit')")
    public R<Void> changeStage(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Opportunity exist = requireOpportunity(id);
        Integer stage = body.get("stage");
        if (stage == null || stage < 1 || stage > 6) {
            throw new BizException("商机阶段不合法");
        }
        Opportunity update = new Opportunity();
        update.setId(exist.getId());
        update.setStage(stage);
        update.setProbability(probabilityOf(stage));
        applyCloseDate(update);
        opportunityMapper.updateById(update);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('crm:opportunity:delete')")
    public R<Void> delete(@PathVariable Long id) {
        requireOpportunity(id);
        opportunityMapper.deleteById(id);
        return R.ok();
    }

    private LambdaQueryWrapper<Opportunity> buildWrapper(String keyword, Integer stage, Long customerId, Long ownerId) {
        LambdaQueryWrapper<Opportunity> wrapper = Wrappers.<Opportunity>lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Opportunity::getName, keyword.trim());
        }
        wrapper.eq(stage != null, Opportunity::getStage, stage);
        wrapper.eq(customerId != null, Opportunity::getCustomerId, customerId);
        if (!SecurityUtils.allScope()) {
            wrapper.eq(Opportunity::getOwnerId, SecurityUtils.userId());
        } else if (ownerId != null) {
            wrapper.eq(Opportunity::getOwnerId, ownerId);
        }
        return wrapper;
    }

    private void validate(Opportunity opportunity) {
        if (!StringUtils.hasText(opportunity.getName())) {
            throw new BizException("商机名称不能为空");
        }
        if (opportunity.getCustomerId() == null) {
            throw new BizException("请选择所属客户");
        }
        if (opportunity.getAmount() != null && opportunity.getAmount().signum() < 0) {
            throw new BizException("商机金额不能为负数");
        }
        if (opportunity.getStage() != null && (opportunity.getStage() < 1 || opportunity.getStage() > 6)) {
            throw new BizException("商机阶段不合法");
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

    private Opportunity requireOpportunity(Long id) {
        Opportunity opportunity = opportunityMapper.selectById(id);
        if (opportunity == null) {
            throw new BizException(404, "商机不存在或已删除");
        }
        SecurityUtils.ensureOwner(opportunity.getOwnerId());
        return opportunity;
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

    private int probabilityOf(Integer stage) {
        return switch (stage == null ? 1 : stage) {
            case 1 -> 20;
            case 2 -> 40;
            case 3 -> 60;
            case 4 -> 80;
            case 5 -> 100;
            default -> 0;
        };
    }

    private void applyCloseDate(Opportunity opportunity) {
        Integer stage = opportunity.getStage();
        if (stage != null && (stage == 5 || stage == 6)) {
            if (opportunity.getCloseDate() == null) {
                opportunity.setCloseDate(LocalDate.now());
            }
        } else if (stage != null) {
            opportunity.setCloseDate(null);
        }
    }

    private void enrich(List<Opportunity> opportunities) {
        Map<Long, Customer> customers = refDataService.customers(opportunities.stream()
                .map(Opportunity::getCustomerId).filter(Objects::nonNull).collect(Collectors.toSet()));
        Map<Long, String> users = refDataService.userNames(opportunities.stream()
                .map(Opportunity::getOwnerId).filter(Objects::nonNull).collect(Collectors.toSet()));
        opportunities.forEach(o -> {
            Customer customer = customers.get(o.getCustomerId());
            o.setCustomerName(customer == null ? null : customer.getName());
            o.setOwnerName(users.get(o.getOwnerId()));
        });
    }
}
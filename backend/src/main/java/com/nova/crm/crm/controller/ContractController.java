package com.nova.crm.crm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nova.crm.common.BizException;
import com.nova.crm.common.PageResult;
import com.nova.crm.common.R;
import com.nova.crm.crm.entity.Contract;
import com.nova.crm.crm.entity.Customer;
import com.nova.crm.crm.entity.Payment;
import com.nova.crm.crm.mapper.ContractMapper;
import com.nova.crm.crm.mapper.CustomerMapper;
import com.nova.crm.crm.mapper.PaymentMapper;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/contracts")
@RequiredArgsConstructor
public class ContractController {

    private final ContractMapper contractMapper;
    private final CustomerMapper customerMapper;
    private final PaymentMapper paymentMapper;
    private final RefDataService refDataService;

    @GetMapping
    @PreAuthorize("hasAuthority('crm:contract:list')")
    public R<PageResult<Contract>> page(@RequestParam(defaultValue = "1") long page,
                                        @RequestParam(defaultValue = "10") long size,
                                        @RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) Integer status,
                                        @RequestParam(required = false) Long customerId) {
        LambdaQueryWrapper<Contract> wrapper = Wrappers.<Contract>lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Contract::getName, keyword.trim())
                    .or().like(Contract::getContractNo, keyword.trim()));
        }
        wrapper.eq(status != null, Contract::getStatus, status);
        wrapper.eq(customerId != null, Contract::getCustomerId, customerId);
        if (!SecurityUtils.allScope()) {
            wrapper.eq(Contract::getOwnerId, SecurityUtils.userId());
        }
        wrapper.orderByDesc(Contract::getUpdateTime);
        Page<Contract> result = contractMapper.selectPage(new Page<>(page, size), wrapper);
        enrich(result.getRecords());
        return R.ok(PageResult.of(result.getRecords(), result.getTotal()));
    }

    @GetMapping("/options")
    @PreAuthorize("hasAuthority('crm:contract:list')")
    public R<List<Map<String, Object>>> options() {
        LambdaQueryWrapper<Contract> wrapper = Wrappers.<Contract>lambdaQuery()
                .select(Contract::getId, Contract::getContractNo, Contract::getName, Contract::getAmount,
                        Contract::getCustomerId, Contract::getOwnerId)
                .ne(Contract::getStatus, 5);
        if (!SecurityUtils.allScope()) {
            wrapper.eq(Contract::getOwnerId, SecurityUtils.userId());
        }
        wrapper.orderByDesc(Contract::getId).last("LIMIT 500");
        List<Contract> contracts = contractMapper.selectList(wrapper);
        Map<Long, Customer> customers = refDataService.customers(contracts.stream()
                .map(Contract::getCustomerId).filter(Objects::nonNull).collect(Collectors.toSet()));
        return R.ok(contracts.stream().<Map<String, Object>>map(c -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", c.getId());
            item.put("contractNo", c.getContractNo());
            item.put("name", c.getName());
            item.put("amount", c.getAmount());
            Customer customer = customers.get(c.getCustomerId());
            item.put("customerName", customer == null ? null : customer.getName());
            return item;
        }).toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('crm:contract:list')")
    public R<Contract> detail(@PathVariable Long id) {
        Contract contract = requireContract(id);
        enrich(List.of(contract));
        return R.ok(contract);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('crm:contract:add')")
    public R<Long> create(@RequestBody Contract contract) {
        validate(contract);
        Customer customer = requireCustomer(contract.getCustomerId());
        contract.setId(null);
        contract.setAmount(contract.getAmount() == null ? BigDecimal.ZERO : contract.getAmount());
        contract.setStatus(contract.getStatus() == null ? 1 : contract.getStatus());
        contract.setOwnerId(SecurityUtils.userId());
        if (customer.getOwnerId() != null) {
            contract.setOwnerId(customer.getOwnerId());
        }
        if (!StringUtils.hasText(contract.getContractNo())) {
            contract.setContractNo(generateNo());
        } else if (contractMapper.selectCount(Wrappers.<Contract>lambdaQuery()
                .eq(Contract::getContractNo, contract.getContractNo().trim())) > 0) {
            throw new BizException("合同编号已存在");
        }
        contractMapper.insert(contract);
        return R.ok(contract.getId());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('crm:contract:edit')")
    public R<Void> update(@PathVariable Long id, @RequestBody Contract contract) {
        Contract exist = requireContract(id);
        validate(contract);
        Customer customer = requireCustomer(contract.getCustomerId());
        if (StringUtils.hasText(contract.getContractNo())
                && !contract.getContractNo().trim().equals(exist.getContractNo())
                && contractMapper.selectCount(Wrappers.<Contract>lambdaQuery()
                .eq(Contract::getContractNo, contract.getContractNo().trim())) > 0) {
            throw new BizException("合同编号已存在");
        }
        Contract update = new Contract();
        update.setId(exist.getId());
        update.setContractNo(StringUtils.hasText(contract.getContractNo())
                ? contract.getContractNo().trim() : exist.getContractNo());
        update.setName(contract.getName().trim());
        update.setCustomerId(customer.getId());
        update.setOpportunityId(contract.getOpportunityId());
        update.setAmount(contract.getAmount());
        update.setSignDate(contract.getSignDate());
        update.setStartDate(contract.getStartDate());
        update.setEndDate(contract.getEndDate());
        update.setStatus(contract.getStatus());
        update.setRemark(contract.getRemark());
        if (SecurityUtils.allScope() && contract.getOwnerId() != null) {
            update.setOwnerId(contract.getOwnerId());
        }
        contractMapper.updateById(update);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('crm:contract:delete')")
    public R<Void> delete(@PathVariable Long id) {
        requireContract(id);
        if (paymentMapper.selectCount(Wrappers.<Payment>lambdaQuery().eq(Payment::getContractId, id)) > 0) {
            throw new BizException("该合同存在回款计划，无法删除");
        }
        contractMapper.deleteById(id);
        return R.ok();
    }

    private void validate(Contract contract) {
        if (!StringUtils.hasText(contract.getName())) {
            throw new BizException("合同名称不能为空");
        }
        if (contract.getCustomerId() == null) {
            throw new BizException("请选择签约客户");
        }
        if (contract.getAmount() != null && contract.getAmount().signum() < 0) {
            throw new BizException("合同金额不能为负数");
        }
        if (contract.getStatus() != null && (contract.getStatus() < 1 || contract.getStatus() > 5)) {
            throw new BizException("合同状态不合法");
        }
        if (contract.getStartDate() != null && contract.getEndDate() != null
                && contract.getEndDate().isBefore(contract.getStartDate())) {
            throw new BizException("合同结束日期不能早于开始日期");
        }
    }

    private Customer requireCustomer(Long customerId) {
        Customer customer = customerMapper.selectById(customerId);
        if (customer == null) {
            throw new BizException("签约客户不存在");
        }
        SecurityUtils.ensureOwner(customer.getOwnerId());
        return customer;
    }

    private Contract requireContract(Long id) {
        Contract contract = contractMapper.selectById(id);
        if (contract == null) {
            throw new BizException(404, "合同不存在或已删除");
        }
        SecurityUtils.ensureOwner(contract.getOwnerId());
        return contract;
    }

    private String generateNo() {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        for (int i = 0; i < 20; i++) {
            String no = "HT-" + date + "-" + ThreadLocalRandom.current().nextInt(1000, 10000);
            if (contractMapper.selectCount(Wrappers.<Contract>lambdaQuery().eq(Contract::getContractNo, no)) == 0) {
                return no;
            }
        }
        throw new BizException("合同编号生成失败，请稍后重试");
    }

    private void enrich(List<Contract> contracts) {
        Map<Long, Customer> customers = refDataService.customers(contracts.stream()
                .map(Contract::getCustomerId).filter(Objects::nonNull).collect(Collectors.toSet()));
        Map<Long, String> users = refDataService.userNames(contracts.stream()
                .map(Contract::getOwnerId).filter(Objects::nonNull).collect(Collectors.toSet()));
        contracts.forEach(c -> {
            Customer customer = customers.get(c.getCustomerId());
            c.setCustomerName(customer == null ? null : customer.getName());
            c.setOwnerName(users.get(c.getOwnerId()));
        });
    }
}
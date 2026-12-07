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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentMapper paymentMapper;
    private final ContractMapper contractMapper;
    private final CustomerMapper customerMapper;
    private final RefDataService refDataService;

    @GetMapping
    @PreAuthorize("hasAuthority('crm:payment:list')")
    public R<PageResult<Payment>> page(@RequestParam(defaultValue = "1") long page,
                                       @RequestParam(defaultValue = "10") long size,
                                       @RequestParam(required = false) Integer status,
                                       @RequestParam(required = false) Long contractId,
                                       @RequestParam(required = false) Boolean overdue) {
        LambdaQueryWrapper<Payment> wrapper = Wrappers.<Payment>lambdaQuery();
        wrapper.eq(status != null, Payment::getStatus, status);
        wrapper.eq(contractId != null, Payment::getContractId, contractId);
        if (Boolean.TRUE.equals(overdue)) {
            wrapper.eq(Payment::getStatus, 1).lt(Payment::getPlanDate, LocalDate.now());
        }
        if (!SecurityUtils.allScope()) {
            wrapper.eq(Payment::getOwnerId, SecurityUtils.userId());
        }
        wrapper.orderByAsc(Payment::getStatus).orderByAsc(Payment::getPlanDate);
        Page<Payment> result = paymentMapper.selectPage(new Page<>(page, size), wrapper);
        enrich(result.getRecords());
        return R.ok(PageResult.of(result.getRecords(), result.getTotal()));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('crm:payment:list')")
    public R<Map<String, Object>> stats() {
        LambdaQueryWrapper<Payment> pending = Wrappers.<Payment>lambdaQuery().eq(Payment::getStatus, 1);
        LambdaQueryWrapper<Payment> overdue = Wrappers.<Payment>lambdaQuery()
                .eq(Payment::getStatus, 1).lt(Payment::getPlanDate, LocalDate.now());
        LambdaQueryWrapper<Payment> received = Wrappers.<Payment>lambdaQuery()
                .eq(Payment::getStatus, 2)
                .ge(Payment::getPayDate, LocalDate.now().withDayOfMonth(1));
        if (!SecurityUtils.allScope()) {
            Long uid = SecurityUtils.userId();
            pending.eq(Payment::getOwnerId, uid);
            overdue.eq(Payment::getOwnerId, uid);
            received.eq(Payment::getOwnerId, uid);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("pendingAmount", sum(paymentMapper.selectList(pending)));
        data.put("overdueAmount", sum(paymentMapper.selectList(overdue)));
        data.put("overdueCount", paymentMapper.selectCount(overdue));
        data.put("receivedMonth", sum(paymentMapper.selectList(received)));
        return R.ok(data);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('crm:payment:add')")
    public R<Long> create(@RequestBody Payment payment) {
        validate(payment);
        Contract contract = requireContract(payment.getContractId());
        payment.setId(null);
        payment.setStatus(payment.getStatus() == null ? 1 : payment.getStatus());
        payment.setOwnerId(contract.getOwnerId());
        if (payment.getStatus() == 2 && payment.getPayDate() == null) {
            payment.setPayDate(LocalDate.now());
        }
        paymentMapper.insert(payment);
        return R.ok(payment.getId());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('crm:payment:edit')")
    public R<Void> update(@PathVariable Long id, @RequestBody Payment payment) {
        Payment exist = requirePayment(id);
        validate(payment);
        requireContract(payment.getContractId());
        Payment update = new Payment();
        update.setId(exist.getId());
        update.setContractId(payment.getContractId());
        update.setPlanDate(payment.getPlanDate());
        update.setAmount(payment.getAmount());
        update.setPayDate(payment.getPayDate());
        update.setStatus(payment.getStatus());
        update.setMethod(payment.getMethod());
        update.setRemark(payment.getRemark());
        if (update.getStatus() != null && update.getStatus() == 2 && update.getPayDate() == null) {
            update.setPayDate(LocalDate.now());
        }
        paymentMapper.updateById(update);
        return R.ok();
    }

    @PostMapping("/{id}/paid")
    @PreAuthorize("hasAuthority('crm:payment:edit')")
    public R<Void> markPaid(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> body) {
        Payment exist = requirePayment(id);
        Payment update = new Payment();
        update.setId(exist.getId());
        update.setStatus(2);
        update.setPayDate(exist.getPayDate() == null ? LocalDate.now() : exist.getPayDate());
        if (body != null) {
            Object payDate = body.get("payDate");
            if (payDate != null && StringUtils.hasText(String.valueOf(payDate))) {
                update.setPayDate(LocalDate.parse(String.valueOf(payDate)));
            }
            if (body.get("method") != null) {
                update.setMethod(Integer.valueOf(String.valueOf(body.get("method"))));
            }
        }
        paymentMapper.updateById(update);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('crm:payment:delete')")
    public R<Void> delete(@PathVariable Long id) {
        requirePayment(id);
        paymentMapper.deleteById(id);
        return R.ok();
    }

    private void validate(Payment payment) {
        if (payment.getContractId() == null) {
            throw new BizException("请选择关联合同");
        }
        if (payment.getPlanDate() == null) {
            throw new BizException("请选择计划回款日期");
        }
        if (payment.getAmount() == null || payment.getAmount().signum() <= 0) {
            throw new BizException("回款金额必须大于 0");
        }
        if (payment.getStatus() != null && (payment.getStatus() < 1 || payment.getStatus() > 2)) {
            throw new BizException("回款状态不合法");
        }
    }

    private Contract requireContract(Long contractId) {
        Contract contract = contractMapper.selectById(contractId);
        if (contract == null) {
            throw new BizException("关联合同不存在");
        }
        SecurityUtils.ensureOwner(contract.getOwnerId());
        return contract;
    }

    private Payment requirePayment(Long id) {
        Payment payment = paymentMapper.selectById(id);
        if (payment == null) {
            throw new BizException(404, "回款计划不存在");
        }
        SecurityUtils.ensureOwner(payment.getOwnerId());
        return payment;
    }

    private BigDecimal sum(List<Payment> payments) {
        return payments.stream()
                .map(Payment::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void enrich(List<Payment> payments) {
        Map<Long, Contract> contracts = refDataService.contracts(payments.stream()
                .map(Payment::getContractId).filter(Objects::nonNull).collect(Collectors.toSet()));
        Map<Long, Customer> customers = refDataService.customers(contracts.values().stream()
                .map(Contract::getCustomerId).filter(Objects::nonNull).collect(Collectors.toSet()));
        Map<Long, String> users = refDataService.userNames(payments.stream()
                .map(Payment::getOwnerId).filter(Objects::nonNull).collect(Collectors.toSet()));
        payments.forEach(p -> {
            Contract contract = contracts.get(p.getContractId());
            if (contract != null) {
                p.setContractNo(contract.getContractNo());
                p.setContractName(contract.getName());
                p.setCustomerId(contract.getCustomerId());
                Customer customer = customers.get(contract.getCustomerId());
                p.setCustomerName(customer == null ? null : customer.getName());
            }
            p.setOwnerName(users.get(p.getOwnerId()));
            p.setOverdue(p.getStatus() != null && p.getStatus() == 1
                    && p.getPlanDate() != null && p.getPlanDate().isBefore(LocalDate.now()));
        });
    }
}
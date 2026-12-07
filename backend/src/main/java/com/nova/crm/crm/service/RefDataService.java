package com.nova.crm.crm.service;

import com.nova.crm.crm.entity.Contract;
import com.nova.crm.crm.entity.Customer;
import com.nova.crm.crm.entity.Lead;
import com.nova.crm.crm.mapper.ContractMapper;
import com.nova.crm.crm.mapper.CustomerMapper;
import com.nova.crm.crm.mapper.LeadMapper;
import com.nova.crm.system.entity.SysUser;
import com.nova.crm.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RefDataService {

    private final SysUserMapper userMapper;
    private final CustomerMapper customerMapper;
    private final ContractMapper contractMapper;
    private final LeadMapper leadMapper;

    public Map<Long, String> userNames(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashMap<>();
        }
        List<SysUser> users = userMapper.selectBatchIds(ids);
        return users.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getNickname, (a, b) -> a));
    }

    public Map<Long, Customer> customers(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashMap<>();
        }
        return customerMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Customer::getId, Function.identity(), (a, b) -> a));
    }

    public Map<Long, Contract> contracts(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashMap<>();
        }
        return contractMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Contract::getId, Function.identity(), (a, b) -> a));
    }

    public Map<Long, Lead> leads(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashMap<>();
        }
        return leadMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Lead::getId, Function.identity(), (a, b) -> a));
    }
}
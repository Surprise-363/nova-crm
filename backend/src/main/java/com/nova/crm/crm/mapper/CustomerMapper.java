package com.nova.crm.crm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nova.crm.crm.entity.Customer;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CustomerMapper extends BaseMapper<Customer> {
}
package com.nova.crm.crm.controller;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nova.crm.common.BizException;
import com.nova.crm.common.PageResult;
import com.nova.crm.common.R;
import com.nova.crm.crm.entity.Contract;
import com.nova.crm.crm.entity.Customer;
import com.nova.crm.crm.excel.CustomerExcelRow;
import com.nova.crm.crm.mapper.ContractMapper;
import com.nova.crm.crm.mapper.CustomerMapper;
import com.nova.crm.crm.service.RefDataService;
import com.nova.crm.security.SecurityUtils;
import jakarta.servlet.http.HttpServletResponse;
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
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerMapper customerMapper;
    private final ContractMapper contractMapper;
    private final RefDataService refDataService;

    @GetMapping
    @PreAuthorize("hasAuthority('crm:customer:list')")
    public R<PageResult<Customer>> page(@RequestParam(defaultValue = "1") long page,
                                        @RequestParam(defaultValue = "10") long size,
                                        @RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) String level,
                                        @RequestParam(required = false) Integer status,
                                        @RequestParam(required = false) String industry,
                                        @RequestParam(required = false) Long ownerId) {
        LambdaQueryWrapper<Customer> wrapper = buildWrapper(keyword, level, status, industry, ownerId);
        wrapper.orderByDesc(Customer::getUpdateTime);
        Page<Customer> result = customerMapper.selectPage(new Page<>(page, size), wrapper);
        enrich(result.getRecords());
        return R.ok(PageResult.of(result.getRecords(), result.getTotal()));
    }

    @GetMapping("/options")
    @PreAuthorize("hasAuthority('crm:customer:list')")
    public R<List<Map<String, Object>>> options() {
        LambdaQueryWrapper<Customer> wrapper = Wrappers.<Customer>lambdaQuery()
                .select(Customer::getId, Customer::getName, Customer::getLevel);
        if (!SecurityUtils.allScope()) {
            wrapper.eq(Customer::getOwnerId, SecurityUtils.userId());
        }
        wrapper.orderByAsc(Customer::getName).last("LIMIT 500");
        return R.ok(customerMapper.selectList(wrapper).stream()
                .<Map<String, Object>>map(c -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", c.getId());
                    item.put("name", c.getName());
                    item.put("level", c.getLevel());
                    return item;
                }).toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('crm:customer:list')")
    public R<Customer> detail(@PathVariable Long id) {
        Customer customer = requireCustomer(id);
        customer.setOwnerName(refDataService.userNames(List.of(customer.getOwnerId())).get(customer.getOwnerId()));
        return R.ok(customer);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('crm:customer:add')")
    public R<Long> create(@RequestBody Customer customer) {
        validate(customer);
        customer.setId(null);
        customer.setLevel(normalizeLevel(customer.getLevel()));
        customer.setStatus(customer.getStatus() == null ? 1 : customer.getStatus());
        customer.setOwnerId(resolveOwner(customer.getOwnerId()));
        customerMapper.insert(customer);
        return R.ok(customer.getId());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('crm:customer:edit')")
    public R<Void> update(@PathVariable Long id, @RequestBody Customer customer) {
        Customer exist = requireCustomer(id);
        validate(customer);
        Customer update = new Customer();
        update.setId(exist.getId());
        update.setName(customer.getName().trim());
        update.setIndustry(customer.getIndustry());
        update.setLevel(normalizeLevel(customer.getLevel()));
        update.setSource(customer.getSource());
        update.setPhone(customer.getPhone());
        update.setWebsite(customer.getWebsite());
        update.setRegion(customer.getRegion());
        update.setAddress(customer.getAddress());
        update.setTags(customer.getTags());
        update.setStatus(customer.getStatus());
        update.setRemark(customer.getRemark());
        if (SecurityUtils.allScope() && customer.getOwnerId() != null) {
            update.setOwnerId(customer.getOwnerId());
        }
        customerMapper.updateById(update);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('crm:customer:delete')")
    public R<Void> delete(@PathVariable Long id) {
        requireCustomer(id);
        if (contractMapper.selectCount(Wrappers.<Contract>lambdaQuery().eq(Contract::getCustomerId, id)) > 0) {
            throw new BizException("该客户存在关联合同，无法删除");
        }
        customerMapper.deleteById(id);
        return R.ok();
    }

    @PostMapping("/import")
    @PreAuthorize("hasAuthority('crm:customer:import')")
    public R<Map<String, Object>> importExcel(@RequestParam("file") MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new BizException("请选择要导入的文件");
        }
        List<CustomerExcelRow> rows;
        try {
            rows = EasyExcel.read(file.getInputStream()).head(CustomerExcelRow.class).sheet().doReadSync();
        } catch (Exception e) {
            throw new BizException("文件解析失败，请使用系统导出的模板格式");
        }
        if (rows.isEmpty()) {
            throw new BizException("文件中没有可导入的数据");
        }
        if (rows.size() > 2000) {
            throw new BizException("单次最多导入 2000 条数据");
        }
        List<String> errors = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        int success = 0;
        int rowNo = 1;
        for (CustomerExcelRow row : rows) {
            rowNo++;
            String name = trim(row.getName());
            if (!StringUtils.hasText(name)) {
                errors.add("第 " + rowNo + " 行：客户名称为空");
                continue;
            }
            if (!seen.add(name) || customerMapper.selectCount(Wrappers.<Customer>lambdaQuery()
                    .eq(Customer::getName, name)) > 0) {
                errors.add("第 " + rowNo + " 行：客户已存在（" + name + "）");
                continue;
            }
            String level = normalizeLevel(trim(row.getLevel()));
            if (!List.of("A", "B", "C").contains(level)) {
                errors.add("第 " + rowNo + " 行：级别只能为 A / B / C");
                continue;
            }
            Customer customer = new Customer();
            customer.setName(name);
            customer.setIndustry(trim(row.getIndustry()));
            customer.setLevel(level);
            customer.setSource(trim(row.getSource()));
            customer.setPhone(trim(row.getPhone()));
            customer.setWebsite(trim(row.getWebsite()));
            customer.setRegion(trim(row.getRegion()));
            customer.setAddress(trim(row.getAddress()));
            customer.setTags(trim(row.getTags()));
            customer.setRemark(trim(row.getRemark()));
            customer.setStatus(1);
            customer.setOwnerId(SecurityUtils.userId());
            customerMapper.insert(customer);
            success++;
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", rows.size());
        data.put("success", success);
        data.put("fail", errors.size());
        data.put("errors", errors.stream().limit(10).toList());
        return R.ok(data);
    }

    @GetMapping("/export")
    @PreAuthorize("hasAuthority('crm:customer:export')")
    public void export(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String level,
                       @RequestParam(required = false) Integer status,
                       @RequestParam(required = false) String industry,
                       @RequestParam(required = false) Long ownerId,
                       HttpServletResponse response) throws IOException {
        LambdaQueryWrapper<Customer> wrapper = buildWrapper(keyword, level, status, industry, ownerId);
        wrapper.orderByDesc(Customer::getUpdateTime).last("LIMIT 5000");
        List<Customer> customers = customerMapper.selectList(wrapper);
        List<CustomerExcelRow> rows = customers.stream().map(c -> {
            CustomerExcelRow row = new CustomerExcelRow();
            row.setName(c.getName());
            row.setIndustry(c.getIndustry());
            row.setLevel(c.getLevel());
            row.setSource(c.getSource());
            row.setPhone(c.getPhone());
            row.setWebsite(c.getWebsite());
            row.setRegion(c.getRegion());
            row.setAddress(c.getAddress());
            row.setTags(c.getTags());
            row.setRemark(c.getRemark());
            return row;
        }).collect(Collectors.toList());
        String fileName = URLEncoder.encode("客户列表_" + LocalDate.now() + ".xlsx", StandardCharsets.UTF_8);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename*=UTF-8''" + fileName);
        EasyExcel.write(response.getOutputStream(), CustomerExcelRow.class)
                .sheet("客户列表").doWrite(rows);
    }

    private LambdaQueryWrapper<Customer> buildWrapper(String keyword, String level, Integer status,
                                                      String industry, Long ownerId) {
        LambdaQueryWrapper<Customer> wrapper = Wrappers.<Customer>lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Customer::getName, keyword.trim())
                    .or().like(Customer::getPhone, keyword.trim())
                    .or().like(Customer::getTags, keyword.trim()));
        }
        wrapper.eq(StringUtils.hasText(level), Customer::getLevel, level);
        wrapper.eq(status != null, Customer::getStatus, status);
        wrapper.eq(StringUtils.hasText(industry), Customer::getIndustry, industry);
        if (!SecurityUtils.allScope()) {
            wrapper.eq(Customer::getOwnerId, SecurityUtils.userId());
        } else if (ownerId != null) {
            wrapper.eq(Customer::getOwnerId, ownerId);
        }
        return wrapper;
    }

    private Customer requireCustomer(Long id) {
        Customer customer = customerMapper.selectById(id);
        if (customer == null) {
            throw new BizException(404, "客户不存在或已删除");
        }
        SecurityUtils.ensureOwner(customer.getOwnerId());
        return customer;
    }

    private void validate(Customer customer) {
        if (!StringUtils.hasText(customer.getName())) {
            throw new BizException("客户名称不能为空");
        }
        String level = normalizeLevel(customer.getLevel());
        if (!List.of("A", "B", "C").contains(level)) {
            throw new BizException("客户级别只能为 A / B / C");
        }
    }

    private String normalizeLevel(String level) {
        return StringUtils.hasText(level) ? level.trim().toUpperCase() : "B";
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

    private void enrich(List<Customer> customers) {
        Map<Long, String> names = refDataService.userNames(
                customers.stream().map(Customer::getOwnerId).filter(java.util.Objects::nonNull).collect(Collectors.toSet()));
        customers.forEach(c -> c.setOwnerName(names.get(c.getOwnerId())));
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
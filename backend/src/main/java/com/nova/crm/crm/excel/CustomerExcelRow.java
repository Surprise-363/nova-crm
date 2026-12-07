package com.nova.crm.crm.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

@Data
public class CustomerExcelRow {

    @ExcelProperty("客户名称")
    @ColumnWidth(30)
    private String name;

    @ExcelProperty("行业")
    @ColumnWidth(16)
    private String industry;

    @ExcelProperty("级别(A/B/C)")
    @ColumnWidth(12)
    private String level;

    @ExcelProperty("来源")
    @ColumnWidth(16)
    private String source;

    @ExcelProperty("联系电话")
    @ColumnWidth(18)
    private String phone;

    @ExcelProperty("网址")
    @ColumnWidth(26)
    private String website;

    @ExcelProperty("区域")
    @ColumnWidth(10)
    private String region;

    @ExcelProperty("详细地址")
    @ColumnWidth(36)
    private String address;

    @ExcelProperty("标签")
    @ColumnWidth(20)
    private String tags;

    @ExcelProperty("备注")
    @ColumnWidth(30)
    private String remark;
}
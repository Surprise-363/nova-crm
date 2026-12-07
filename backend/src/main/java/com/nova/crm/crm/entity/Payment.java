package com.nova.crm.crm.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("crm_payment")
public class Payment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long contractId;
    private LocalDate planDate;
    private BigDecimal amount;
    private LocalDate payDate;
    private Integer status;
    private Integer method;
    private Long ownerId;
    private String remark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private Long customerId;
    @TableField(exist = false)
    private String contractNo;
    @TableField(exist = false)
    private String contractName;
    @TableField(exist = false)
    private String customerName;
    @TableField(exist = false)
    private String ownerName;
    @TableField(exist = false)
    private Boolean overdue;
}
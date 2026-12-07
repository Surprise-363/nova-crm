package com.nova.crm.crm.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("crm_lead")
public class Lead {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String company;
    private String phone;
    private String email;
    private String source;
    private Integer status;
    private Long ownerId;
    private Long convertedCustomerId;
    private LocalDateTime lastFollowTime;
    private String remark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String ownerName;
    @TableField(exist = false)
    private String convertedCustomerName;
}
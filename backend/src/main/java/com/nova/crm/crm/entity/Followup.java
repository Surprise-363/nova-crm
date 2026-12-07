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
@TableName("crm_followup")
public class Followup {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long customerId;
    private Long leadId;
    private Long opportunityId;
    private Integer type;
    private String content;
    private LocalDateTime nextTime;
    private Long ownerId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String customerName;
    @TableField(exist = false)
    private String leadName;
    @TableField(exist = false)
    private String ownerName;
}
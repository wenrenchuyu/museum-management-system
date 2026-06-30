package com.museum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;

@TableName("借展与流转记录")
public class BorrowRecord {
    @TableId(value = "记录流水号", type = IdType.INPUT)
    private Long 记录流水号;
    @TableField("文物编号")
    private String 文物编号;
    @TableField("操作员工号")
    private String 操作员工号;
    @TableField("操作类型")
    private String 操作类型;
    @TableField("操作时间")
    private Date 操作时间;
    @TableField("去向借展方")
    private String 去向借展方;
    @TableField("预计归还时间")
    private Date 预计归还时间;
    @TableField("实际归还时间")
    private Date 实际归还时间;
    @TableField("备注")
    private String 备注;

    // 关联字段
    @TableField(exist = false)
    private String 文物名称;
    @TableField(exist = false)
    private String 操作人姓名;
    @TableField(exist = false)
    private String 流转状态;

    public Long get记录流水号() { return 记录流水号; }
    public void set记录流水号(Long 记录流水号) { this.记录流水号 = 记录流水号; }
    public String get文物编号() { return 文物编号; }
    public void set文物编号(String 文物编号) { this.文物编号 = 文物编号; }
    public String get操作员工号() { return 操作员工号; }
    public void set操作员工号(String 操作员工号) { this.操作员工号 = 操作员工号; }
    public String get操作类型() { return 操作类型; }
    public void set操作类型(String 操作类型) { this.操作类型 = 操作类型; }
    public Date get操作时间() { return 操作时间; }
    public void set操作时间(Date 操作时间) { this.操作时间 = 操作时间; }
    public String get去向借展方() { return 去向借展方; }
    public void set去向借展方(String 去向借展方) { this.去向借展方 = 去向借展方; }
    public Date get预计归还时间() { return 预计归还时间; }
    public void set预计归还时间(Date 预计归还时间) { this.预计归还时间 = 预计归还时间; }
    public Date get实际归还时间() { return 实际归还时间; }
    public void set实际归还时间(Date 实际归还时间) { this.实际归还时间 = 实际归还时间; }
    public String get备注() { return 备注; }
    public void set备注(String 备注) { this.备注 = 备注; }
    public String get文物名称() { return 文物名称; }
    public void set文物名称(String 文物名称) { this.文物名称 = 文物名称; }
    public String get操作人姓名() { return 操作人姓名; }
    public void set操作人姓名(String 操作人姓名) { this.操作人姓名 = 操作人姓名; }
    public String get流转状态() { return 流转状态; }
    public void set流转状态(String 流转状态) { this.流转状态 = 流转状态; }
}

package com.museum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;

@TableName("文物")
public class Artifact {
    @TableId(value = "文物编号", type = IdType.INPUT)
    private String 文物编号;
    @TableField("文物名称")
    private String 文物名称;
    @TableField("类别")
    private String 类别;
    @TableField("发掘来源地")
    private String 发掘来源地;
    @TableField("入馆日期")
    private Date 入馆日期;
    @TableField("文物等级")
    private String 文物等级;
    @TableField("当前状态")
    private String 当前状态;
    @TableField("所属朝代编号")
    private Long 所属朝代编号;
    @TableField("当前所在展厅编号")
    private String 当前所在展厅编号;

    // 关联字段（非表字段）
    @TableField(exist = false)
    private String 朝代名称;
    @TableField(exist = false)
    private String 展厅名称;

    public String get文物编号() { return 文物编号; }
    public void set文物编号(String 文物编号) { this.文物编号 = 文物编号; }
    public String get文物名称() { return 文物名称; }
    public void set文物名称(String 文物名称) { this.文物名称 = 文物名称; }
    public String get类别() { return 类别; }
    public void set类别(String 类别) { this.类别 = 类别; }
    public String get发掘来源地() { return 发掘来源地; }
    public void set发掘来源地(String 发掘来源地) { this.发掘来源地 = 发掘来源地; }
    public Date get入馆日期() { return 入馆日期; }
    public void set入馆日期(Date 入馆日期) { this.入馆日期 = 入馆日期; }
    public String get文物等级() { return 文物等级; }
    public void set文物等级(String 文物等级) { this.文物等级 = 文物等级; }
    public String get当前状态() { return 当前状态; }
    public void set当前状态(String 当前状态) { this.当前状态 = 当前状态; }
    public Long get所属朝代编号() { return 所属朝代编号; }
    public void set所属朝代编号(Long 所属朝代编号) { this.所属朝代编号 = 所属朝代编号; }
    public String get当前所在展厅编号() { return 当前所在展厅编号; }
    public void set当前所在展厅编号(String 当前所在展厅编号) { this.当前所在展厅编号 = 当前所在展厅编号; }
    public String get朝代名称() { return 朝代名称; }
    public void set朝代名称(String 朝代名称) { this.朝代名称 = 朝代名称; }
    public String get展厅名称() { return 展厅名称; }
    public void set展厅名称(String 展厅名称) { this.展厅名称 = 展厅名称; }
}

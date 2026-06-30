package com.museum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("朝代字典")
public class Dynasty {
    @TableId(value = "朝代编号", type = IdType.AUTO)
    private Long 朝代编号;
    @TableField("朝代名称")
    private String 朝代名称;
    @TableField("起始年份")
    private Integer 起始年份;
    @TableField("结束年份")
    private Integer 结束年份;
    @TableField("历史意义简述")
    private String 历史意义简述;

    // Getters and Setters
    public Long get朝代编号() { return 朝代编号; }
    public void set朝代编号(Long 朝代编号) { this.朝代编号 = 朝代编号; }
    public String get朝代名称() { return 朝代名称; }
    public void set朝代名称(String 朝代名称) { this.朝代名称 = 朝代名称; }
    public Integer get起始年份() { return 起始年份; }
    public void set起始年份(Integer 起始年份) { this.起始年份 = 起始年份; }
    public Integer get结束年份() { return 结束年份; }
    public void set结束年份(Integer 结束年份) { this.结束年份 = 结束年份; }
    public String get历史意义简述() { return 历史意义简述; }
    public void set历史意义简述(String 历史意义简述) { this.历史意义简述 = 历史意义简述; }
}

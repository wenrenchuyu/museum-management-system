package com.museum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;

@TableName("展厅")
public class ExhibitionHall {
    @TableId(value = "展厅编号", type = IdType.INPUT)
    private String 展厅编号;
    @TableField("展厅名称")
    private String 展厅名称;
    @TableField("所在楼层")
    private Integer 所在楼层;
    @TableField("面积")
    private BigDecimal 面积;
    @TableField("负责人工号")
    private String 负责人工号;
    @TableField("专属朝代编号")
    private Long 专属朝代编号;

    public String get展厅编号() { return 展厅编号; }
    public void set展厅编号(String 展厅编号) { this.展厅编号 = 展厅编号; }
    public String get展厅名称() { return 展厅名称; }
    public void set展厅名称(String 展厅名称) { this.展厅名称 = 展厅名称; }
    public Integer get所在楼层() { return 所在楼层; }
    public void set所在楼层(Integer 所在楼层) { this.所在楼层 = 所在楼层; }
    public BigDecimal get面积() { return 面积; }
    public void set面积(BigDecimal 面积) { this.面积 = 面积; }
    public String get负责人工号() { return 负责人工号; }
    public void set负责人工号(String 负责人工号) { this.负责人工号 = 负责人工号; }
    public Long get专属朝代编号() { return 专属朝代编号; }
    public void set专属朝代编号(Long 专属朝代编号) { this.专属朝代编号 = 专属朝代编号; }
}

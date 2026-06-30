package com.museum.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("工作人员")
public class Staff {
    @TableId("员工工号")
    private String 员工工号;
    @TableField("登录账号")
    private String 登录账号;
    @TableField("密码")
    private String 密码;
    @TableField("真实姓名")
    private String 真实姓名;
    @TableField("角色")
    private String 角色;
    @TableField("联系方式")
    private String 联系方式;

    public String get员工工号() { return 员工工号; }
    public void set员工工号(String 员工工号) { this.员工工号 = 员工工号; }
    public String get登录账号() { return 登录账号; }
    public void set登录账号(String 登录账号) { this.登录账号 = 登录账号; }
    public String get密码() { return 密码; }
    public void set密码(String 密码) { this.密码 = 密码; }
    public String get真实姓名() { return 真实姓名; }
    public void set真实姓名(String 真实姓名) { this.真实姓名 = 真实姓名; }
    public String get角色() { return 角色; }
    public void set角色(String 角色) { this.角色 = 角色; }
    public String get联系方式() { return 联系方式; }
    public void set联系方式(String 联系方式) { this.联系方式 = 联系方式; }
}

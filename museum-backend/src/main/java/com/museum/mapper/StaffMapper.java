package com.museum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.museum.entity.Staff;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface StaffMapper extends BaseMapper<Staff> {

    /**
     * 登录验证：按账号密码查询工作人员
     */
    @Select("SELECT * FROM 工作人员 WHERE 登录账号 = #{account} AND 密码 = #{password}")
    Staff login(@Param("account") String account, @Param("password") String password);
}

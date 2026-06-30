package com.museum.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface DashboardMapper {

    /**
     * 查询仪表盘视图 VW_MUSEUM_DASHBOARD
     */
    @Select("SELECT * FROM VW_MUSEUM_DASHBOARD ORDER BY 所在楼层, 展厅编号")
    List<Map<String, Object>> getDashboard();
}

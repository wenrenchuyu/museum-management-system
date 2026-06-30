package com.museum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.museum.entity.Artifact;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface ArtifactMapper extends BaseMapper<Artifact> {

    /**
     * 多条件动态查询文物（关联朝代和展厅名称）
     */
    @Select("<script>" +
            "SELECT a.*, d.朝代名称, h.展厅名称 " +
            "FROM 文物 a " +
            "LEFT JOIN 朝代字典 d ON a.所属朝代编号 = d.朝代编号 " +
            "LEFT JOIN 展厅 h ON a.当前所在展厅编号 = h.展厅编号 " +
            "WHERE 1=1 " +
            "<if test='name != null and name != \"\"'>" +
            "  AND a.文物名称 LIKE '%' || #{name} || '%' " +
            "</if>" +
            "<if test='category != null and category != \"\"'>" +
            "  AND a.类别 = #{category} " +
            "</if>" +
            "<if test='level != null and level != \"\"'>" +
            "  AND a.文物等级 = #{level} " +
            "</if>" +
            "<if test='dynastyName != null and dynastyName != \"\"'>" +
            "  AND d.朝代名称 = #{dynastyName} " +
            "</if>" +
            "<if test='status != null and status != \"\"'>" +
            "  AND a.当前状态 = #{status} " +
            "</if>" +
            "<if test='hallName != null and hallName != \"\"'>" +
            "  AND h.展厅名称 = #{hallName} " +
            "</if>" +
            "ORDER BY a.入馆日期 DESC" +
            "</script>")
    List<Artifact> searchArtifacts(@Param("name") String name,
                                   @Param("category") String category,
                                   @Param("level") String level,
                                   @Param("dynastyName") String dynastyName,
                                   @Param("status") String status,
                                   @Param("hallName") String hallName);

    /**
     * 查询单件文物详情（含关联信息）
     */
    @Select("SELECT a.*, d.朝代名称, h.展厅名称 " +
            "FROM 文物 a " +
            "LEFT JOIN 朝代字典 d ON a.所属朝代编号 = d.朝代编号 " +
            "LEFT JOIN 展厅 h ON a.当前所在展厅编号 = h.展厅编号 " +
            "WHERE a.文物编号 = #{id}")
    Artifact getArtifactDetail(@Param("id") String id);

    /**
     * 获取文物朝代分布统计（供饼图使用）
     */
    @Select("SELECT d.朝代名称 AS name, COUNT(*) AS value " +
            "FROM 文物 a " +
            "JOIN 朝代字典 d ON a.所属朝代编号 = d.朝代编号 " +
            "WHERE a.当前状态 != '已注销' " +
            "GROUP BY d.朝代名称 ORDER BY value DESC")
    List<Map<String, Object>> countByDynasty();

    /**
     * 获取文物类别分布统计（供饼图使用）
     */
    @Select("SELECT 类别 AS name, COUNT(*) AS value " +
            "FROM 文物 WHERE 当前状态 != '已注销' " +
            "GROUP BY 类别 ORDER BY value DESC")
    List<Map<String, Object>> countByCategory();
}

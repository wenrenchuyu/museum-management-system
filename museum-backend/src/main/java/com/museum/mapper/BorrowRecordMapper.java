package com.museum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.museum.entity.BorrowRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;

@Mapper
public interface BorrowRecordMapper extends BaseMapper<BorrowRecord> {

    /**
     * 流转台账查询（含文物名称、操作人姓名、流转状态）
     */
    @Select("<script>" +
            "SELECT b.*, a.文物名称, s.真实姓名 AS 操作人姓名, " +
            "CASE " +
            "  WHEN b.实际归还时间 IS NULL AND b.预计归还时间 &lt; SYSDATE THEN '已逾期' " +
            "  WHEN b.实际归还时间 IS NULL AND b.预计归还时间 BETWEEN SYSDATE AND SYSDATE + 7 THEN '即将到期' " +
            "  WHEN b.实际归还时间 IS NOT NULL THEN '已归还' " +
            "  ELSE '正常' " +
            "END AS 流转状态 " +
            "FROM 借展与流转记录 b " +
            "LEFT JOIN 文物 a ON b.文物编号 = a.文物编号 " +
            "LEFT JOIN 工作人员 s ON b.操作员工号 = s.员工工号 " +
            "WHERE 1=1 " +
            "<if test='artifactId != null and artifactId != \"\"'>" +
            "  AND b.文物编号 = #{artifactId} " +
            "</if>" +
            "<if test='operationType != null and operationType != \"\"'>" +
            "  AND b.操作类型 = #{operationType} " +
            "</if>" +
            "ORDER BY b.操作时间 DESC" +
            "</script>")
    List<BorrowRecord> searchRecords(@Param("artifactId") String artifactId,
                                     @Param("operationType") String operationType);

    /**
     * 一键归还：更新实际归还时间
     */
    @Update("UPDATE 借展与流转记录 SET 实际归还时间 = SYSDATE WHERE 记录流水号 = #{id}")
    int returnArtifact(@Param("id") Long id);
}

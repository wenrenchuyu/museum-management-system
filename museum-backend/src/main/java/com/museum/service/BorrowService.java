package com.museum.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.museum.entity.BorrowRecord;
import com.museum.mapper.BorrowRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Types;
import java.util.Collections;
import java.util.Date;
import java.util.List;

@Service
public class BorrowService {

    @Autowired
    private BorrowRecordMapper borrowRecordMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 调用存储过程 SP_BORROW_ARTIFACT 办理借展流转
     */
    @Transactional
    public String borrowArtifact(String artifactId, String staffId, String operationType,
                                  String borrower, Date expectedReturnDate, String remark) {
        try {
            String result = jdbcTemplate.execute((Connection con) -> {
                CallableStatement cs = con.prepareCall(
                        "{CALL SP_BORROW_ARTIFACT(?, ?, ?, ?, ?, ?, ?)}");
                cs.setString(1, artifactId);
                cs.setString(2, staffId);
                cs.setString(3, operationType);
                cs.setString(4, borrower != null ? borrower : "");
                if (expectedReturnDate != null) {
                    cs.setDate(5, new java.sql.Date(expectedReturnDate.getTime()));
                } else {
                    cs.setNull(5, Types.DATE);
                }
                cs.setString(6, remark != null ? remark : "");
                cs.registerOutParameter(7, Types.VARCHAR);
                cs.execute();
                return cs.getString(7);
            });
            return result;
        } catch (Exception e) {
            throw new RuntimeException("借展流转操作失败: " + e.getMessage());
        }
    }

    /**
     * 流转台账查询
     */
    public Page<BorrowRecord> searchRecords(Integer pageNum, Integer pageSize,
                                             String artifactId, String operationType) {
        List<BorrowRecord> allResults = borrowRecordMapper.searchRecords(artifactId, operationType);

        int total = allResults.size();
        int fromIndex = (pageNum - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);

        Page<BorrowRecord> page = new Page<>(pageNum, pageSize, total);
        if (fromIndex < total) {
            page.setRecords(allResults.subList(fromIndex, toIndex));
        } else {
            page.setRecords(Collections.emptyList());
        }
        return page;
    }

    /**
     * 一键归还：更新实际归还时间
     * Oracle 触发器 TRG_RETURN_ARTIFACT 会自动将文物状态恢复为"正常"
     */
    @Transactional
    public boolean returnArtifact(Long recordId) {
        int rows = borrowRecordMapper.returnArtifact(recordId);
        return rows > 0;
    }
}

package com.museum.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.museum.dto.ApiResponse;
import com.museum.entity.BorrowRecord;
import com.museum.service.BorrowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

@RestController
@RequestMapping("/api/borrow")
public class BorrowController {

    @Autowired
    private BorrowService borrowService;

    /**
     * 流转台账查询（GET，所有角色可用）
     */
    @GetMapping
    public ApiResponse<Page<BorrowRecord>> search(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String artifactId,
            @RequestParam(required = false) String operationType) {
        try {
            Page<BorrowRecord> page = borrowService.searchRecords(
                    pageNum, pageSize, artifactId, operationType);
            return ApiResponse.success(page);
        } catch (Exception e) {
            return ApiResponse.error("查询流转记录失败: " + e.getMessage());
        }
    }

    /**
     * 办理借展流转（调用存储过程，仅 admin）
     */
    @PostMapping
    public ApiResponse<String> borrow(@RequestBody Map<String, Object> params) {
        try {
            String artifactId = (String) params.get("artifactId");
            String staffId = (String) params.get("staffId");
            String operationType = (String) params.get("operationType");
            String borrower = (String) params.get("borrower");
            Date expectedReturnDate = null;
            if (params.get("expectedReturnDate") != null) {
                String dateStr = (String) params.get("expectedReturnDate");
                expectedReturnDate = new SimpleDateFormat("yyyy-MM-dd").parse(dateStr);
            }
            String remark = (String) params.get("remark");

            String result = borrowService.borrowArtifact(
                    artifactId, staffId, operationType, borrower, expectedReturnDate, remark);
            return result.startsWith("成功")
                    ? ApiResponse.success(result)
                    : ApiResponse.error(result);
        } catch (Exception e) {
            return ApiResponse.error("借展流转操作失败: " + e.getMessage());
        }
    }

    /**
     * 一键归还（更新实际归还时间，仅 admin）
     * 触发器 TRG_RETURN_ARTIFACT 会自动恢复文物状态为"正常"
     */
    @PutMapping("/return/{id}")
    public ApiResponse<String> returnArtifact(@PathVariable Long id) {
        try {
            boolean result = borrowService.returnArtifact(id);
            return result
                    ? ApiResponse.success("归还成功，文物状态已自动恢复为'正常'")
                    : ApiResponse.error("归还操作失败：记录不存在");
        } catch (Exception e) {
            return ApiResponse.error("归还操作失败: " + e.getMessage());
        }
    }
}

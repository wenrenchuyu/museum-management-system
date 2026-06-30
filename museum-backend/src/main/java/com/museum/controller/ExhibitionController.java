package com.museum.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.museum.dto.ApiResponse;
import com.museum.entity.ExhibitionHall;
import com.museum.service.ExhibitionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/halls")
public class ExhibitionController {

    @Autowired
    private ExhibitionService exhibitionService;

    /**
     * 分页查询展厅列表
     */
    @GetMapping
    public ApiResponse<Page<ExhibitionHall>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Page<ExhibitionHall> page = exhibitionService.getHallList(pageNum, pageSize);
            return ApiResponse.success(page);
        } catch (Exception e) {
            return ApiResponse.error("查询展厅失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有展厅（供下拉选择）
     */
    @GetMapping("/all")
    public ApiResponse<List<ExhibitionHall>> all() {
        try {
            List<ExhibitionHall> list = exhibitionService.getAllHalls();
            return ApiResponse.success(list);
        } catch (Exception e) {
            return ApiResponse.error("获取展厅列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取展厅详情
     */
    @GetMapping("/{id}")
    public ApiResponse<ExhibitionHall> getDetail(@PathVariable String id) {
        try {
            ExhibitionHall hall = exhibitionService.getHallById(id);
            return hall != null ? ApiResponse.success(hall) : ApiResponse.error(404, "展厅不存在");
        } catch (Exception e) {
            return ApiResponse.error("获取展厅详情失败: " + e.getMessage());
        }
    }

    /**
     * 新增展厅（仅 admin）
     */
    @PostMapping
    public ApiResponse<String> add(@RequestBody ExhibitionHall hall) {
        try {
            boolean result = exhibitionService.addHall(hall);
            return result ? ApiResponse.success("新增成功") : ApiResponse.error("新增失败");
        } catch (Exception e) {
            return ApiResponse.error("新增展厅失败: " + e.getMessage());
        }
    }

    /**
     * 更新展厅（仅 admin）
     */
    @PutMapping("/{id}")
    public ApiResponse<String> update(@PathVariable String id, @RequestBody ExhibitionHall hall) {
        try {
            hall.set展厅编号(id);
            boolean result = exhibitionService.updateHall(hall);
            return result ? ApiResponse.success("更新成功") : ApiResponse.error("更新失败");
        } catch (Exception e) {
            return ApiResponse.error("更新展厅失败: " + e.getMessage());
        }
    }

    /**
     * 删除展厅（仅 admin）
     */
    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable String id) {
        try {
            boolean result = exhibitionService.deleteHall(id);
            return result ? ApiResponse.success("删除成功") : ApiResponse.error("删除失败");
        } catch (Exception e) {
            return ApiResponse.error("删除展厅失败: " + e.getMessage());
        }
    }
}

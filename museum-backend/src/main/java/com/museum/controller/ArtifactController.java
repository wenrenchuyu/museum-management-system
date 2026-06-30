package com.museum.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.museum.dto.ApiResponse;
import com.museum.entity.Artifact;
import com.museum.service.ArtifactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/artifacts")
public class ArtifactController {

    @Autowired
    private ArtifactService artifactService;

    /**
     * 多条件分页查询文物（GET，所有角色可用）
     */
    @GetMapping
    public ApiResponse<Page<Artifact>> search(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String dynastyName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String hallName) {
        try {
            Page<Artifact> page = artifactService.searchArtifacts(
                    pageNum, pageSize, name, category, level, dynastyName, status, hallName);
            return ApiResponse.success(page);
        } catch (Exception e) {
            return ApiResponse.error("查询文物失败: " + e.getMessage());
        }
    }

    /**
     * 获取文物详情
     */
    @GetMapping("/{id}")
    public ApiResponse<Artifact> getDetail(@PathVariable String id) {
        try {
            Artifact artifact = artifactService.getArtifactDetail(id);
            if (artifact == null) {
                return ApiResponse.error(404, "文物不存在");
            }
            return ApiResponse.success(artifact);
        } catch (Exception e) {
            return ApiResponse.error("获取文物详情失败: " + e.getMessage());
        }
    }

    /**
     * 新增文物（仅 admin）
     */
    @PostMapping
    public ApiResponse<String> add(@RequestBody Artifact artifact) {
        try {
            boolean result = artifactService.addArtifact(artifact);
            return result ? ApiResponse.success("新增成功") : ApiResponse.error("新增失败");
        } catch (Exception e) {
            return ApiResponse.error("新增文物失败: " + e.getMessage());
        }
    }

    /**
     * 更新文物信息（仅 admin）
     */
    @PutMapping("/{id}")
    public ApiResponse<String> update(@PathVariable String id, @RequestBody Artifact artifact) {
        try {
            artifact.set文物编号(id);
            boolean result = artifactService.updateArtifact(artifact);
            return result ? ApiResponse.success("更新成功") : ApiResponse.error("更新失败");
        } catch (Exception e) {
            return ApiResponse.error("更新文物失败: " + e.getMessage());
        }
    }

    /**
     * 逻辑删除文物（仅 admin）
     */
    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable String id) {
        try {
            boolean result = artifactService.deleteArtifact(id);
            return result ? ApiResponse.success("删除成功") : ApiResponse.error("删除失败");
        } catch (Exception e) {
            return ApiResponse.error("删除文物失败: " + e.getMessage());
        }
    }

    /**
     * 更新文物状态（仅 admin）
     */
    @PutMapping("/{id}/status")
    public ApiResponse<String> updateStatus(@PathVariable String id,
                                             @RequestBody Map<String, String> params) {
        try {
            String status = params.get("status");
            boolean result = artifactService.updateStatus(id, status);
            return result ? ApiResponse.success("状态更新成功") : ApiResponse.error("状态更新失败");
        } catch (Exception e) {
            return ApiResponse.error("状态更新失败: " + e.getMessage());
        }
    }
}

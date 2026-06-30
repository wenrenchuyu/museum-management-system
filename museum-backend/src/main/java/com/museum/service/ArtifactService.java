package com.museum.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.museum.entity.Artifact;
import com.museum.mapper.ArtifactMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ArtifactService {

    @Autowired
    private ArtifactMapper artifactMapper;

    /**
     * 多条件分页查询文物
     */
    public Page<Artifact> searchArtifacts(Integer pageNum, Integer pageSize,
                                           String name, String category, String level,
                                           String dynastyName, String status, String hallName) {
        // 先执行自定义查询获取全部结果
        List<Artifact> allResults = artifactMapper.searchArtifacts(
                name, category, level, dynastyName, status, hallName);

        // 手动分页
        int total = allResults.size();
        int fromIndex = (pageNum - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);

        Page<Artifact> page = new Page<>(pageNum, pageSize, total);
        if (fromIndex < total) {
            page.setRecords(allResults.subList(fromIndex, toIndex));
        } else {
            page.setRecords(java.util.Collections.emptyList());
        }
        return page;
    }

    /**
     * 获取文物详情
     */
    public Artifact getArtifactDetail(String id) {
        return artifactMapper.getArtifactDetail(id);
    }

    /**
     * 新增文物
     */
    public boolean addArtifact(Artifact artifact) {
        return artifactMapper.insert(artifact) > 0;
    }

    /**
     * 更新文物信息
     */
    public boolean updateArtifact(Artifact artifact) {
        return artifactMapper.updateById(artifact) > 0;
    }

    /**
     * 逻辑删除（将状态改为"已注销"）
     */
    public boolean deleteArtifact(String id) {
        Artifact artifact = new Artifact();
        artifact.set文物编号(id);
        artifact.set当前状态("已注销");
        return artifactMapper.updateById(artifact) > 0;
    }

    /**
     * 更新文物状态
     */
    public boolean updateStatus(String id, String status) {
        Artifact artifact = new Artifact();
        artifact.set文物编号(id);
        artifact.set当前状态(status);
        return artifactMapper.updateById(artifact) > 0;
    }

    /**
     * 文物朝代分布统计
     */
    public List<Map<String, Object>> countByDynasty() {
        return artifactMapper.countByDynasty();
    }

    /**
     * 文物类别分布统计
     */
    public List<Map<String, Object>> countByCategory() {
        return artifactMapper.countByCategory();
    }
}

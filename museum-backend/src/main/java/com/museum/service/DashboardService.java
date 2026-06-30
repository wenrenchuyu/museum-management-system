package com.museum.service;

import com.museum.mapper.ArtifactMapper;
import com.museum.mapper.DashboardMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    @Autowired
    private DashboardMapper dashboardMapper;

    @Autowired
    private ArtifactMapper artifactMapper;

    /**
     * 获取仪表盘综合数据
     */
    public Map<String, Object> getDashboardData() {
        Map<String, Object> result = new HashMap<>();

        // 展厅概览（VIEW 数据）
        result.put("hallOverview", dashboardMapper.getDashboard());

        // 文物朝代分布
        result.put("dynastyDistribution", artifactMapper.countByDynasty());

        // 文物类别分布
        result.put("categoryDistribution", artifactMapper.countByCategory());

        return result;
    }
}

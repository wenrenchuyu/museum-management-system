package com.museum.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.museum.dto.ApiResponse;
import com.museum.entity.Dynasty;
import com.museum.mapper.DynastyMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dynasties")
public class DynastyController {

    @Autowired
    private DynastyMapper dynastyMapper;

    /**
     * 获取所有朝代列表（按起始年份排序，供下拉选择）
     */
    @GetMapping
    public ApiResponse<List<Dynasty>> list() {
        List<Dynasty> list = dynastyMapper.selectList(
                new QueryWrapper<Dynasty>().orderByAsc("起始年份")
        );
        return ApiResponse.success(list);
    }
}

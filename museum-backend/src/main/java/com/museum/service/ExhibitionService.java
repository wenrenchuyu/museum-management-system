package com.museum.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.museum.entity.ExhibitionHall;
import com.museum.mapper.ExhibitionHallMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ExhibitionService {

    @Autowired
    private ExhibitionHallMapper exhibitionHallMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public Page<ExhibitionHall> getHallList(Integer pageNum, Integer pageSize) {
        Page<ExhibitionHall> page = new Page<>(pageNum, pageSize);
        return exhibitionHallMapper.selectPage(page,
                new QueryWrapper<ExhibitionHall>().orderByAsc("所在楼层", "展厅编号"));
    }

    public List<ExhibitionHall> getAllHalls() {
        return exhibitionHallMapper.selectList(
                new QueryWrapper<ExhibitionHall>().orderByAsc("所在楼层", "展厅编号"));
    }

    public ExhibitionHall getHallById(String id) {
        return exhibitionHallMapper.selectById(id);
    }

    public boolean addHall(ExhibitionHall hall) {
        return exhibitionHallMapper.insert(hall) > 0;
    }

    public boolean updateHall(ExhibitionHall hall) {
        return exhibitionHallMapper.updateById(hall) > 0;
    }

    @Transactional
    public boolean deleteHall(String id) {
        // 先把该展厅的文物外键置空
        jdbcTemplate.update("UPDATE 文物 SET 当前所在展厅编号 = NULL WHERE 当前所在展厅编号 = ?", id);
        return exhibitionHallMapper.deleteById(id) > 0;
    }
}

package com.honeytoolbox.service.impl;

import com.honeytoolbox.model.dto.ToolCategoryDTO;
import com.honeytoolbox.mp.mapper.ToolCategoryMapper;
import com.honeytoolbox.service.IToolCategoryService;

import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/** 分类配置的应用服务，隐藏具体持久化方式并复用 Mapper 的稳定排序结果。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ToolCategoryServiceImpl implements IToolCategoryService {
    private final ToolCategoryMapper toolCategoryMapper;

    /** 返回启用的分类；数据库 sort_order 决定左侧导航和分类页顺序。 */
    @Override
    public List<ToolCategoryDTO> findEnabled() {
        log.info("[工具分类]，查询启用分类配置");
        List<ToolCategoryDTO> categories = toolCategoryMapper.findEnabled();
        log.info("[工具分类]，分类配置查询完成，分类数量: {}", categories.size());
        return categories;
    }

    /** 读取启用分类数量，供首页统计展示。 */
    @Override
    public int countEnabled() {
        log.info("[工具分类]，查询启用分类数量");
        int count = toolCategoryMapper.countEnabled();
        log.info("[工具分类]，启用分类数量查询完成，分类数量: {}", count);
        return count;
    }
}

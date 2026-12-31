package com.honeytoolbox.mp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.honeytoolbox.model.dto.ToolCategoryDTO;
import com.honeytoolbox.model.entity.ToolCategoryEntity;
import java.util.List;

/** 分类配置持久化接口；单表筛选、排序和统计均由 MyBatis-Plus Lambda Wrapper 完成。 */
public interface ToolCategoryMapper extends BaseMapper<ToolCategoryEntity> {
    /** 只返回启用分类，并使用显式排序字段保证不同数据库下的显示顺序稳定。 */
    default List<ToolCategoryDTO> findEnabled() {
        return selectList(Wrappers.<ToolCategoryEntity>lambdaQuery()
                        .eq(ToolCategoryEntity::getEnabled, true)
                        .orderByAsc(ToolCategoryEntity::getSortOrder)
                        .orderByAsc(ToolCategoryEntity::getCode))
                .stream()
                .map(category -> new ToolCategoryDTO(
                        category.getCode(),
                        category.getRouteKey(),
                        category.getName(),
                        category.getDescription(),
                        category.getIcon(),
                        category.getSortOrder()))
                .toList();
    }

    /** 首页只读取启用分类数量，避免为 COUNT 请求加载完整配置列表。 */
    default int countEnabled() {
        long count = selectCount(Wrappers.<ToolCategoryEntity>lambdaQuery()
                .eq(ToolCategoryEntity::getEnabled, true));
        return Math.toIntExact(count);
    }
}

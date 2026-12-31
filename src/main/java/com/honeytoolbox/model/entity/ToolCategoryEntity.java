package com.honeytoolbox.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 工具分类配置表实体。
 *
 * <p>分类记录由数据库维护，前端路由、导航标题和排序等展示字段都从该实体对应的表中读取；
 * 对外响应仍使用独立 DTO，不直接暴露持久化模型。</p>
 */
@Getter
@Setter
@TableName("tool_category")
public class ToolCategoryEntity {
    /** 分类业务编码本身就是主键，不由数据库另行生成。 */
    @TableId(value = "code", type = IdType.INPUT)
    private String code;

    /** 前端路由使用的稳定短名。 */
    @TableField("route_key")
    private String routeKey;

    /** 分类展示名称。 */
    @TableField("name")
    private String name;

    /** 分类页中的简短说明。 */
    @TableField("description")
    private String description;

    /** 前端图标映射键，不保存具体图标资源。 */
    @TableField("icon")
    private String icon;

    /** 左侧导航与分类页的排序权重。 */
    @TableField("sort_order")
    private Integer sortOrder;

    /** 是否在导航和分类页中启用。 */
    @TableField("enabled")
    private Boolean enabled;
}

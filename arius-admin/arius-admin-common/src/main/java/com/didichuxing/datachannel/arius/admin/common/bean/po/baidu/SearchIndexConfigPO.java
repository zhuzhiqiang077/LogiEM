package com.didichuxing.datachannel.arius.admin.common.bean.po.baidu;

import com.didichuxing.datachannel.arius.admin.common.bean.po.BasePO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 搜索索引配置PO
 *
 * @author LogiEM
 * @date 2025-10-17
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchIndexConfigPO extends BasePO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 资源类型(cluster/template/index/app)
     */
    private String resourceType;

    /**
     * 资源ID
     */
    private String resourceId;

    /**
     * 标题
     */
    private String title;

    /**
     * 描述
     */
    private String description;

    /**
     * 可搜索内容
     */
    private String searchableContent;

    /**
     * 标签(JSON数组)
     */
    private String tags;

    /**
     * 权重(影响排序)
     */
    private Integer weight;

    /**
     * 状态(1:启用 0:禁用)
     */
    private Integer status;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}

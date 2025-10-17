package com.didichuxing.datachannel.arius.admin.common.bean.po.baidu;

import com.didichuxing.datachannel.arius.admin.common.bean.po.BasePO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 搜索历史PO
 *
 * @author LogiEM
 * @date 2025-10-17
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchHistoryPO extends BasePO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 搜索关键词
     */
    private String keyword;

    /**
     * 资源类型过滤(JSON数组)
     */
    private String resourceTypes;

    /**
     * 搜索结果数量
     */
    private Integer resultCount;

    /**
     * 搜索时间戳
     */
    private Long searchTime;

    /**
     * 应用ID
     */
    private Integer appId;

    /**
     * 创建时间
     */
    private Date createTime;
}

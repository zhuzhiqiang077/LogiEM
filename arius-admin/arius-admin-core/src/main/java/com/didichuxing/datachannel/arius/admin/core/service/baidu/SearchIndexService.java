package com.didichuxing.datachannel.arius.admin.core.service.baidu;

import com.didichuxing.datachannel.arius.admin.common.bean.po.baidu.SearchIndexConfigPO;

import java.util.List;

/**
 * 搜索索引服务接口
 *
 * @author LogiEM
 * @date 2025-10-17
 */
public interface SearchIndexService {

    /**
     * 构建搜索索引
     *
     * @param resourceType 资源类型
     * @param resourceId 资源ID
     * @param title 标题
     * @param content 内容
     */
    void buildIndex(String resourceType, String resourceId, String title, String content);

    /**
     * 搜索
     *
     * @param keyword 关键词
     * @param types 资源类型列表
     * @return 搜索结果
     */
    List<SearchIndexConfigPO> search(String keyword, List<String> types);

    /**
     * 更新索引
     *
     * @param resourceType 资源类型
     * @param resourceId 资源ID
     * @param title 标题
     * @param content 内容
     */
    void updateIndex(String resourceType, String resourceId, String title, String content);

    /**
     * 删除索引
     *
     * @param resourceType 资源类型
     * @param resourceId 资源ID
     */
    void deleteIndex(String resourceType, String resourceId);
}

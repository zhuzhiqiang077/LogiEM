package com.didichuxing.datachannel.arius.admin.core.service.baidu;

import com.didichuxing.datachannel.arius.admin.client.bean.vo.baidu.SearchHistoryVO;

import java.util.List;

/**
 * 搜索历史服务接口
 *
 * @author LogiEM
 * @date 2025-10-17
 */
public interface SearchHistoryService {

    /**
     * 保存搜索历史
     *
     * @param userName 用户名
     * @param keyword 搜索关键词
     * @param resultCount 结果数量
     * @param appId 应用ID
     */
    void saveSearchHistory(String userName, String keyword, int resultCount, Integer appId);

    /**
     * 获取用户搜索历史
     *
     * @param userName 用户名
     * @param limit 返回数量
     * @return 历史记录列表
     */
    List<SearchHistoryVO> getHistory(String userName, int limit);

    /**
     * 清空用户搜索历史
     *
     * @param userName 用户名
     */
    void clearHistory(String userName);
}

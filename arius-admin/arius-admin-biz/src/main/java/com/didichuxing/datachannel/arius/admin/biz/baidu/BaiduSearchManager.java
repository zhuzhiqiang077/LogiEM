package com.didichuxing.datachannel.arius.admin.biz.baidu;

import com.didichuxing.datachannel.arius.admin.client.bean.common.PaginationResult;
import com.didichuxing.datachannel.arius.admin.client.bean.common.Result;
import com.didichuxing.datachannel.arius.admin.client.bean.dto.baidu.BaiduSearchDTO;
import com.didichuxing.datachannel.arius.admin.client.bean.vo.baidu.HotKeywordVO;
import com.didichuxing.datachannel.arius.admin.client.bean.vo.baidu.SearchHistoryVO;
import com.didichuxing.datachannel.arius.admin.client.bean.vo.baidu.SearchResultVO;

import java.util.List;

/**
 * 百度搜索管理器接口
 *
 * @author LogiEM
 * @date 2025-10-17
 */
public interface BaiduSearchManager {

    /**
     * 全局搜索
     *
     * @param dto 搜索请求参数
     * @param appId 应用ID
     * @param userName 用户名
     * @return 分页搜索结果
     */
    Result<PaginationResult<SearchResultVO>> search(BaiduSearchDTO dto, Integer appId, String userName);

    /**
     * 获取搜索建议
     *
     * @param keyword 关键词
     * @param limit 返回数量
     * @return 建议列表
     */
    Result<List<String>> getSuggestions(String keyword, int limit);

    /**
     * 获取搜索历史
     *
     * @param userName 用户名
     * @param limit 返回数量
     * @return 历史记录列表
     */
    Result<List<SearchHistoryVO>> getSearchHistory(String userName, int limit);

    /**
     * 清空搜索历史
     *
     * @param userName 用户名
     * @return 操作结果
     */
    Result<Void> clearSearchHistory(String userName);

    /**
     * 获取热门关键词
     *
     * @param limit 返回数量
     * @return 热门关键词列表
     */
    Result<List<HotKeywordVO>> getHotKeywords(int limit);
}

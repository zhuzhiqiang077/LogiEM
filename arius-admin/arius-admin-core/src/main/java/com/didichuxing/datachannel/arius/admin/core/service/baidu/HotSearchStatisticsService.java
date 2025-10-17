package com.didichuxing.datachannel.arius.admin.core.service.baidu;

import com.didichuxing.datachannel.arius.admin.client.bean.vo.baidu.HotKeywordVO;

import java.util.List;

/**
 * 热门搜索统计服务接口
 *
 * @author LogiEM
 * @date 2025-10-17
 */
public interface HotSearchStatisticsService {

    /**
     * 增加搜索次数
     *
     * @param keyword 关键词
     */
    void incrementSearchCount(String keyword);

    /**
     * 获取热门关键词
     *
     * @param limit 返回数量
     * @return 热门关键词列表
     */
    List<HotKeywordVO> getHotKeywords(int limit);

    /**
     * 计算趋势分数(定时任务调用)
     */
    void calculateTrend();
}

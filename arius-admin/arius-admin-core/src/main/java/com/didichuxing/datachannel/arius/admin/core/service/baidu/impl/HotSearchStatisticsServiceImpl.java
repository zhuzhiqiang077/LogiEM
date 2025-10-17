package com.didichuxing.datachannel.arius.admin.core.service.baidu.impl;

import com.didichuxing.datachannel.arius.admin.client.bean.vo.baidu.HotKeywordVO;
import com.didichuxing.datachannel.arius.admin.common.bean.po.baidu.HotSearchStatisticsPO;
import com.didichuxing.datachannel.arius.admin.core.service.baidu.HotSearchStatisticsService;
import com.didichuxing.datachannel.arius.admin.persistence.mysql.baidu.HotSearchStatisticsDAO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 热门搜索统计服务实现
 *
 * @author LogiEM
 * @date 2025-10-17
 */
@Slf4j
@Service
public class HotSearchStatisticsServiceImpl implements HotSearchStatisticsService {

    @Autowired
    private HotSearchStatisticsDAO hotSearchStatisticsDAO;

    @Override
    @Async
    public void incrementSearchCount(String keyword) {
        try {
            Date today = new Date();
            HotSearchStatisticsPO po = hotSearchStatisticsDAO.selectByKeywordAndDate(keyword, today);
            
            if (po == null) {
                // 新增记录
                po = new HotSearchStatisticsPO();
                po.setKeyword(keyword);
                po.setSearchCount(1);
                po.setLastSearchTime(System.currentTimeMillis());
                po.setTrendScore(BigDecimal.ZERO);
                po.setStatDate(today);
                hotSearchStatisticsDAO.insert(po);
            } else {
                // 更新计数
                hotSearchStatisticsDAO.updateSearchCount(keyword, today);
            }
            
            log.info("class=HotSearchStatisticsServiceImpl||method=incrementSearchCount||keyword={}||msg=increment success", keyword);
        } catch (Exception e) {
            log.error("class=HotSearchStatisticsServiceImpl||method=incrementSearchCount||keyword={}||errMsg={}", 
                    keyword, e.getMessage(), e);
        }
    }

    @Override
    public List<HotKeywordVO> getHotKeywords(int limit) {
        try {
            Date today = new Date();
            List<HotSearchStatisticsPO> poList = hotSearchStatisticsDAO.selectTopByCount(limit, today);
            return poList.stream().map(this::po2VO).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("class=HotSearchStatisticsServiceImpl||method=getHotKeywords||errMsg={}", e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public void calculateTrend() {
        // TODO: 实现趋势计算逻辑
        // 1. 获取今天和昨天的统计数据
        // 2. 计算趋势分数: (今日次数 - 昨日次数) / 昨日次数
        // 3. 更新趋势分数
        log.info("class=HotSearchStatisticsServiceImpl||method=calculateTrend||msg=calculate trend");
    }

    private HotKeywordVO po2VO(HotSearchStatisticsPO po) {
        HotKeywordVO vo = new HotKeywordVO();
        vo.setKeyword(po.getKeyword());
        vo.setSearchCount(po.getSearchCount());
        
        // 根据趋势分数判断趋势
        BigDecimal score = po.getTrendScore();
        if (score == null || score.compareTo(BigDecimal.ZERO) == 0) {
            vo.setTrend("stable");
        } else if (score.compareTo(BigDecimal.ZERO) > 0) {
            vo.setTrend("up");
        } else {
            vo.setTrend("down");
        }
        
        return vo;
    }
}

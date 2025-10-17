package com.didichuxing.datachannel.arius.admin.persistence.mysql.baidu;

import com.didichuxing.datachannel.arius.admin.common.bean.po.baidu.HotSearchStatisticsPO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * 热门搜索统计DAO
 *
 * @author LogiEM
 * @date 2025-10-17
 */
@Repository
public interface HotSearchStatisticsDAO {

    /**
     * 插入统计记录
     */
    int insert(HotSearchStatisticsPO po);

    /**
     * 更新搜索次数
     */
    int updateSearchCount(@Param("keyword") String keyword, @Param("statDate") Date statDate);

    /**
     * 查询TOP N热门关键词
     */
    List<HotSearchStatisticsPO> selectTopByCount(@Param("limit") int limit, @Param("statDate") Date statDate);

    /**
     * 根据关键词和日期查询
     */
    HotSearchStatisticsPO selectByKeywordAndDate(@Param("keyword") String keyword, @Param("statDate") Date statDate);

    /**
     * 更新趋势分数
     */
    int updateTrendScore(@Param("keyword") String keyword, @Param("statDate") Date statDate, @Param("trendScore") Double trendScore);
}

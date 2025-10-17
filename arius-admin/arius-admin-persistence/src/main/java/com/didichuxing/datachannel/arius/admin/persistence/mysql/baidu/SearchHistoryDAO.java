package com.didichuxing.datachannel.arius.admin.persistence.mysql.baidu;

import com.didichuxing.datachannel.arius.admin.common.bean.po.baidu.SearchHistoryPO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 搜索历史DAO
 *
 * @author LogiEM
 * @date 2025-10-17
 */
@Repository
public interface SearchHistoryDAO {

    /**
     * 插入搜索历史
     */
    int insert(SearchHistoryPO po);

    /**
     * 根据用户名查询搜索历史
     */
    List<SearchHistoryPO> selectByUserName(@Param("userName") String userName, @Param("limit") int limit);

    /**
     * 根据用户名删除搜索历史
     */
    int deleteByUserName(@Param("userName") String userName);

    /**
     * 根据关键词查询历史
     */
    List<SearchHistoryPO> selectByKeyword(@Param("keyword") String keyword, @Param("limit") int limit);
}

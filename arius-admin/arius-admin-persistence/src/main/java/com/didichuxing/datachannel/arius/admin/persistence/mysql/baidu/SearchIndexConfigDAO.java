package com.didichuxing.datachannel.arius.admin.persistence.mysql.baidu;

import com.didichuxing.datachannel.arius.admin.common.bean.po.baidu.SearchIndexConfigPO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 搜索索引配置DAO
 *
 * @author LogiEM
 * @date 2025-10-17
 */
@Repository
public interface SearchIndexConfigDAO {

    /**
     * 插入索引配置
     */
    int insert(SearchIndexConfigPO po);

    /**
     * 更新索引配置
     */
    int update(SearchIndexConfigPO po);

    /**
     * 根据关键词搜索
     */
    List<SearchIndexConfigPO> selectByKeyword(@Param("keyword") String keyword, @Param("types") List<String> types);

    /**
     * 根据资源类型和ID查询
     */
    SearchIndexConfigPO selectByResource(@Param("resourceType") String resourceType, @Param("resourceId") String resourceId);

    /**
     * 删除索引配置
     */
    int deleteByResource(@Param("resourceType") String resourceType, @Param("resourceId") String resourceId);
}

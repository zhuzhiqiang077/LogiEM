package com.didichuxing.datachannel.arius.admin.core.service.baidu.impl;

import com.didichuxing.datachannel.arius.admin.common.bean.po.baidu.SearchIndexConfigPO;
import com.didichuxing.datachannel.arius.admin.core.service.baidu.SearchIndexService;
import com.didichuxing.datachannel.arius.admin.persistence.mysql.baidu.SearchIndexConfigDAO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 搜索索引服务实现
 *
 * @author LogiEM
 * @date 2025-10-17
 */
@Slf4j
@Service
public class SearchIndexServiceImpl implements SearchIndexService {

    @Autowired
    private SearchIndexConfigDAO searchIndexConfigDAO;

    @Override
    public void buildIndex(String resourceType, String resourceId, String title, String content) {
        try {
            SearchIndexConfigPO po = new SearchIndexConfigPO();
            po.setResourceType(resourceType);
            po.setResourceId(resourceId);
            po.setTitle(title);
            po.setSearchableContent(content);
            po.setStatus(1); // 启用
            po.setWeight(0); // 默认权重
            
            searchIndexConfigDAO.insert(po);
            log.info("class=SearchIndexServiceImpl||method=buildIndex||resourceType={}||resourceId={}||msg=build success", 
                    resourceType, resourceId);
        } catch (Exception e) {
            log.error("class=SearchIndexServiceImpl||method=buildIndex||resourceType={}||resourceId={}||errMsg={}", 
                    resourceType, resourceId, e.getMessage(), e);
        }
    }

    @Override
    public List<SearchIndexConfigPO> search(String keyword, List<String> types) {
        try {
            return searchIndexConfigDAO.selectByKeyword(keyword, types);
        } catch (Exception e) {
            log.error("class=SearchIndexServiceImpl||method=search||keyword={}||errMsg={}", 
                    keyword, e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public void updateIndex(String resourceType, String resourceId, String title, String content) {
        try {
            SearchIndexConfigPO po = searchIndexConfigDAO.selectByResource(resourceType, resourceId);
            if (po == null) {
                buildIndex(resourceType, resourceId, title, content);
            } else {
                po.setTitle(title);
                po.setSearchableContent(content);
                searchIndexConfigDAO.update(po);
                log.info("class=SearchIndexServiceImpl||method=updateIndex||resourceType={}||resourceId={}||msg=update success", 
                        resourceType, resourceId);
            }
        } catch (Exception e) {
            log.error("class=SearchIndexServiceImpl||method=updateIndex||resourceType={}||resourceId={}||errMsg={}", 
                    resourceType, resourceId, e.getMessage(), e);
        }
    }

    @Override
    public void deleteIndex(String resourceType, String resourceId) {
        try {
            searchIndexConfigDAO.deleteByResource(resourceType, resourceId);
            log.info("class=SearchIndexServiceImpl||method=deleteIndex||resourceType={}||resourceId={}||msg=delete success", 
                    resourceType, resourceId);
        } catch (Exception e) {
            log.error("class=SearchIndexServiceImpl||method=deleteIndex||resourceType={}||resourceId={}||errMsg={}", 
                    resourceType, resourceId, e.getMessage(), e);
        }
    }
}

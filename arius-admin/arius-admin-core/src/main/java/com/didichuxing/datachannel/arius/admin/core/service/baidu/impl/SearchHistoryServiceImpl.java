package com.didichuxing.datachannel.arius.admin.core.service.baidu.impl;

import com.didichuxing.datachannel.arius.admin.client.bean.vo.baidu.SearchHistoryVO;
import com.didichuxing.datachannel.arius.admin.common.bean.po.baidu.SearchHistoryPO;
import com.didichuxing.datachannel.arius.admin.core.service.baidu.SearchHistoryService;
import com.didichuxing.datachannel.arius.admin.persistence.mysql.baidu.SearchHistoryDAO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 搜索历史服务实现
 *
 * @author LogiEM
 * @date 2025-10-17
 */
@Slf4j
@Service
public class SearchHistoryServiceImpl implements SearchHistoryService {

    @Autowired
    private SearchHistoryDAO searchHistoryDAO;

    @Override
    @Async
    public void saveSearchHistory(String userName, String keyword, int resultCount, Integer appId) {
        try {
            SearchHistoryPO po = new SearchHistoryPO();
            po.setUserName(userName);
            po.setKeyword(keyword);
            po.setResultCount(resultCount);
            po.setSearchTime(System.currentTimeMillis());
            po.setAppId(appId);
            
            searchHistoryDAO.insert(po);
            log.info("class=SearchHistoryServiceImpl||method=saveSearchHistory||userName={}||keyword={}||msg=save success", 
                    userName, keyword);
        } catch (Exception e) {
            log.error("class=SearchHistoryServiceImpl||method=saveSearchHistory||userName={}||keyword={}||errMsg={}", 
                    userName, keyword, e.getMessage(), e);
        }
    }

    @Override
    public List<SearchHistoryVO> getHistory(String userName, int limit) {
        try {
            List<SearchHistoryPO> poList = searchHistoryDAO.selectByUserName(userName, limit);
            return poList.stream().map(this::po2VO).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("class=SearchHistoryServiceImpl||method=getHistory||userName={}||errMsg={}", 
                    userName, e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public void clearHistory(String userName) {
        try {
            searchHistoryDAO.deleteByUserName(userName);
            log.info("class=SearchHistoryServiceImpl||method=clearHistory||userName={}||msg=clear success", userName);
        } catch (Exception e) {
            log.error("class=SearchHistoryServiceImpl||method=clearHistory||userName={}||errMsg={}", 
                    userName, e.getMessage(), e);
        }
    }

    private SearchHistoryVO po2VO(SearchHistoryPO po) {
        SearchHistoryVO vo = new SearchHistoryVO();
        vo.setKeyword(po.getKeyword());
        vo.setSearchTime(po.getSearchTime());
        vo.setResultCount(po.getResultCount());
        return vo;
    }
}

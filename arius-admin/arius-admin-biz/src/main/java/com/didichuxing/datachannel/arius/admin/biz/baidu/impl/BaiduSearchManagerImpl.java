package com.didichuxing.datachannel.arius.admin.biz.baidu.impl;

import com.didichuxing.datachannel.arius.admin.biz.baidu.BaiduSearchManager;
import com.didichuxing.datachannel.arius.admin.client.bean.common.PaginationResult;
import com.didichuxing.datachannel.arius.admin.client.bean.common.Result;
import com.didichuxing.datachannel.arius.admin.client.bean.dto.baidu.BaiduSearchDTO;
import com.didichuxing.datachannel.arius.admin.client.bean.vo.baidu.HotKeywordVO;
import com.didichuxing.datachannel.arius.admin.client.bean.vo.baidu.SearchHistoryVO;
import com.didichuxing.datachannel.arius.admin.client.bean.vo.baidu.SearchResultVO;
import com.didichuxing.datachannel.arius.admin.common.bean.po.baidu.SearchIndexConfigPO;
import com.didichuxing.datachannel.arius.admin.core.service.baidu.HotSearchStatisticsService;
import com.didichuxing.datachannel.arius.admin.core.service.baidu.SearchHistoryService;
import com.didichuxing.datachannel.arius.admin.core.service.baidu.SearchIndexService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 百度搜索管理器实现
 *
 * @author LogiEM
 * @date 2025-10-17
 */
@Slf4j
@Service
public class BaiduSearchManagerImpl implements BaiduSearchManager {

    @Autowired
    private SearchHistoryService searchHistoryService;

    @Autowired
    private HotSearchStatisticsService hotSearchStatisticsService;

    @Autowired
    private SearchIndexService searchIndexService;

    @Override
    public Result<PaginationResult<SearchResultVO>> search(BaiduSearchDTO dto, Integer appId, String userName) {
        try {
            // 1. 参数校验
            if (dto == null || StringUtils.isBlank(dto.getKeyword())) {
                return Result.buildParamIllegal("搜索关键词不能为空");
            }

            String keyword = preprocessKeyword(dto.getKeyword());
            int page = dto.getPage() != null ? dto.getPage() : 1;
            int size = dto.getSize() != null ? dto.getSize() : 10;

            // 2. 执行搜索
            List<SearchIndexConfigPO> poList = searchIndexService.search(keyword, dto.getResourceTypes());

            // 3. 转换为VO
            List<SearchResultVO> results = poList.stream()
                    .map(po -> po2VO(po, keyword))
                    .collect(Collectors.toList());

            // 4. 分页处理
            int total = results.size();
            int start = (page - 1) * size;
            int end = Math.min(start + size, total);
            
            List<SearchResultVO> pageResults = new ArrayList<>();
            if (start < total) {
                pageResults = results.subList(start, end);
            }

            // 5. 异步保存搜索历史
            searchHistoryService.saveSearchHistory(userName, keyword, total, appId);

            // 6. 异步更新热门统计
            hotSearchStatisticsService.incrementSearchCount(keyword);

            // 7. 构建分页结果
            PaginationResult<SearchResultVO> paginationResult = new PaginationResult<>();
            paginationResult.setBizData(pageResults);
            paginationResult.setPagination(page, size, total);

            log.info("class=BaiduSearchManagerImpl||method=search||keyword={}||total={}||msg=search success", 
                    keyword, total);

            return Result.buildSucc(paginationResult);
        } catch (Exception e) {
            log.error("class=BaiduSearchManagerImpl||method=search||keyword={}||errMsg={}", 
                    dto.getKeyword(), e.getMessage(), e);
            return Result.buildFail("搜索失败: " + e.getMessage());
        }
    }

    @Override
    public Result<List<String>> getSuggestions(String keyword, int limit) {
        try {
            if (StringUtils.isBlank(keyword)) {
                return Result.buildSucc(List.of());
            }

            // TODO: 实现智能建议逻辑
            // 1. 从搜索历史中查找匹配的关键词
            // 2. 从热门搜索中查找匹配的关键词
            // 3. 从资源名称中查找匹配的前缀

            return Result.buildSucc(List.of());
        } catch (Exception e) {
            log.error("class=BaiduSearchManagerImpl||method=getSuggestions||keyword={}||errMsg={}", 
                    keyword, e.getMessage(), e);
            return Result.buildFail("获取建议失败");
        }
    }

    @Override
    public Result<List<SearchHistoryVO>> getSearchHistory(String userName, int limit) {
        try {
            List<SearchHistoryVO> history = searchHistoryService.getHistory(userName, limit);
            return Result.buildSucc(history);
        } catch (Exception e) {
            log.error("class=BaiduSearchManagerImpl||method=getSearchHistory||userName={}||errMsg={}", 
                    userName, e.getMessage(), e);
            return Result.buildFail("获取历史失败");
        }
    }

    @Override
    public Result<Void> clearSearchHistory(String userName) {
        try {
            searchHistoryService.clearHistory(userName);
            return Result.buildSucc();
        } catch (Exception e) {
            log.error("class=BaiduSearchManagerImpl||method=clearSearchHistory||userName={}||errMsg={}", 
                    userName, e.getMessage(), e);
            return Result.buildFail("清空历史失败");
        }
    }

    @Override
    public Result<List<HotKeywordVO>> getHotKeywords(int limit) {
        try {
            List<HotKeywordVO> hotKeywords = hotSearchStatisticsService.getHotKeywords(limit);
            return Result.buildSucc(hotKeywords);
        } catch (Exception e) {
            log.error("class=BaiduSearchManagerImpl||method=getHotKeywords||errMsg={}", e.getMessage(), e);
            return Result.buildFail("获取热门关键词失败");
        }
    }

    /**
     * 关键词预处理
     */
    private String preprocessKeyword(String keyword) {
        if (StringUtils.isBlank(keyword)) {
            return "";
        }
        return keyword.trim().toLowerCase();
    }

    /**
     * PO转VO
     */
    private SearchResultVO po2VO(SearchIndexConfigPO po, String keyword) {
        SearchResultVO vo = new SearchResultVO();
        vo.setResourceType(po.getResourceType());
        vo.setResourceId(po.getResourceId());
        vo.setTitle(po.getTitle());
        vo.setDescription(po.getDescription());
        vo.setHighlight(highlightKeyword(po.getTitle(), keyword));
        vo.setUrl(generateUrl(po.getResourceType(), po.getResourceId()));
        vo.setCreateTime(po.getCreateTime() != null ? po.getCreateTime().getTime() : null);
        vo.setRelevanceScore(0.0); // TODO: 计算相关性分数
        return vo;
    }

    /**
     * 高亮关键词
     */
    private String highlightKeyword(String text, String keyword) {
        if (StringUtils.isBlank(text) || StringUtils.isBlank(keyword)) {
            return text;
        }
        return text.replaceAll("(?i)" + keyword, "<mark>" + keyword + "</mark>");
    }

    /**
     * 生成跳转URL
     */
    private String generateUrl(String resourceType, String resourceId) {
        switch (resourceType) {
            case "cluster":
                return "/cluster/logic?id=" + resourceId;
            case "template":
                return "/index/tpl?id=" + resourceId;
            case "index":
                return "/index?name=" + resourceId;
            case "app":
                return "/app?id=" + resourceId;
            default:
                return "#";
        }
    }
}

package com.didichuxing.datachannel.arius.admin.rest.controller.v2.console.baidu;

import com.didichuxing.datachannel.arius.admin.biz.baidu.BaiduSearchManager;
import com.didichuxing.datachannel.arius.admin.client.bean.common.PaginationResult;
import com.didichuxing.datachannel.arius.admin.client.bean.common.Result;
import com.didichuxing.datachannel.arius.admin.client.bean.dto.baidu.BaiduSearchDTO;
import com.didichuxing.datachannel.arius.admin.client.bean.vo.baidu.HotKeywordVO;
import com.didichuxing.datachannel.arius.admin.client.bean.vo.baidu.SearchHistoryVO;
import com.didichuxing.datachannel.arius.admin.client.bean.vo.baidu.SearchResultVO;
import com.didichuxing.datachannel.arius.admin.common.util.HttpRequestUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

import static com.didichuxing.datachannel.arius.admin.common.constant.ApiVersion.V2_CONSOLE;

/**
 * 百度搜索控制器
 *
 * @author LogiEM
 * @date 2025-10-17
 */
@RestController
@RequestMapping(V2_CONSOLE + "/baidu")
@Api(tags = "Console-百度搜索接口(REST)")
public class BaiduSearchController {

    @Autowired
    private BaiduSearchManager baiduSearchManager;

    @PostMapping("/search")
    @ResponseBody
    @ApiOperation(value = "全局搜索", notes = "根据关键词搜索所有类型资源")
    public Result<PaginationResult<SearchResultVO>> search(HttpServletRequest request,
                                                            @RequestBody BaiduSearchDTO searchDTO) {
        Integer appId = HttpRequestUtils.getAppId(request);
        String userName = HttpRequestUtils.getUserName(request);
        return baiduSearchManager.search(searchDTO, appId, userName);
    }

    @GetMapping("/suggest")
    @ResponseBody
    @ApiOperation(value = "智能建议", notes = "根据输入提供搜索建议")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", dataType = "String", name = "keyword", value = "输入关键词", required = true),
            @ApiImplicitParam(paramType = "query", dataType = "Integer", name = "limit", value = "返回数量", required = false)
    })
    public Result<List<String>> suggest(@RequestParam("keyword") String keyword,
                                        @RequestParam(value = "limit", defaultValue = "5") int limit) {
        return baiduSearchManager.getSuggestions(keyword, limit);
    }

    @GetMapping("/history/list")
    @ResponseBody
    @ApiOperation(value = "获取搜索历史", notes = "查询用户搜索历史记录")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", dataType = "Integer", name = "limit", value = "返回数量", required = false)
    })
    public Result<List<SearchHistoryVO>> getHistory(HttpServletRequest request,
                                                     @RequestParam(value = "limit", defaultValue = "10") int limit) {
        String userName = HttpRequestUtils.getUserName(request);
        return baiduSearchManager.getSearchHistory(userName, limit);
    }

    @DeleteMapping("/history/clear")
    @ResponseBody
    @ApiOperation(value = "清空搜索历史", notes = "删除用户所有搜索历史")
    public Result<Void> clearHistory(HttpServletRequest request) {
        String userName = HttpRequestUtils.getUserName(request);
        return baiduSearchManager.clearSearchHistory(userName);
    }

    @GetMapping("/hot/keywords")
    @ResponseBody
    @ApiOperation(value = "获取热门搜索", notes = "获取全局热门搜索关键词")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", dataType = "Integer", name = "limit", value = "返回数量", required = false)
    })
    public Result<List<HotKeywordVO>> getHotKeywords(@RequestParam(value = "limit", defaultValue = "10") int limit) {
        return baiduSearchManager.getHotKeywords(limit);
    }
}

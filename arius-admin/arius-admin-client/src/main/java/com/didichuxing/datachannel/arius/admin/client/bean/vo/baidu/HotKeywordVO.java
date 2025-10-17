package com.didichuxing.datachannel.arius.admin.client.bean.vo.baidu;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 热门关键词VO
 *
 * @author LogiEM
 * @date 2025-10-17
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "热门关键词")
public class HotKeywordVO {

    @ApiModelProperty("关键词")
    private String keyword;

    @ApiModelProperty("搜索次数")
    private Integer searchCount;

    @ApiModelProperty("趋势(up/down/stable)")
    private String trend;
}

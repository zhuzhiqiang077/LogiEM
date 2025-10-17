package com.didichuxing.datachannel.arius.admin.client.bean.vo.baidu;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 搜索历史VO
 *
 * @author LogiEM
 * @date 2025-10-17
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "搜索历史")
public class SearchHistoryVO {

    @ApiModelProperty("搜索关键词")
    private String keyword;

    @ApiModelProperty("搜索时间")
    private Long searchTime;

    @ApiModelProperty("结果数量")
    private Integer resultCount;
}

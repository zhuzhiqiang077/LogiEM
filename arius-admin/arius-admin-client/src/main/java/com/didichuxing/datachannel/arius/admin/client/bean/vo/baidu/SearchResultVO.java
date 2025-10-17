package com.didichuxing.datachannel.arius.admin.client.bean.vo.baidu;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 搜索结果VO
 *
 * @author LogiEM
 * @date 2025-10-17
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "搜索结果")
public class SearchResultVO {

    @ApiModelProperty("资源类型(cluster/template/index/app)")
    private String resourceType;

    @ApiModelProperty("资源ID")
    private String resourceId;

    @ApiModelProperty("标题")
    private String title;

    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty("高亮内容")
    private String highlight;

    @ApiModelProperty("跳转链接")
    private String url;

    @ApiModelProperty("创建时间")
    private Long createTime;

    @ApiModelProperty("相关性分数")
    private Double relevanceScore;
}

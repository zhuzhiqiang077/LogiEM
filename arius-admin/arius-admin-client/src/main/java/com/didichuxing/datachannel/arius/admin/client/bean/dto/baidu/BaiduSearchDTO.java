package com.didichuxing.datachannel.arius.admin.client.bean.dto.baidu;

import com.didichuxing.datachannel.arius.admin.client.bean.dto.BaseDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 百度搜索请求DTO
 *
 * @author LogiEM
 * @date 2025-10-17
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "百度搜索请求参数")
public class BaiduSearchDTO extends BaseDTO {

    @ApiModelProperty("搜索关键词")
    private String keyword;

    @ApiModelProperty("资源类型过滤(cluster/template/index/app)")
    private List<String> resourceTypes;

    @ApiModelProperty("页码,默认1")
    private Integer page = 1;

    @ApiModelProperty("每页数量,默认10")
    private Integer size = 10;
}

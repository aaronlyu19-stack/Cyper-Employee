package cn.caijiajia.accountingoperation.common.resp;

import cn.caijiajia.accountingoperation.common.resp.ares.BaseResp;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * 分页响应基类
 *
 * @author: wuqingwu
 * @create: 2025/09/19 17:53
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "基本分页查询响应")
public class BasePagingResp extends BaseResp {

    @ApiModelProperty("当前页码，从1开始")
    private Integer page;

    @ApiModelProperty("分页大小，0表示不分页")
    private Integer pageSize;

    @ApiModelProperty("页码总数")
    private Integer pageCount = 0;

    @ApiModelProperty("记录总数")
    private long recordCount;
}

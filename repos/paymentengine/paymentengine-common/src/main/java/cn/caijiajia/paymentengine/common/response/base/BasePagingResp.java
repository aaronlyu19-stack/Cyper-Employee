package cn.caijiajia.paymentengine.common.response.base;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/03 10:23
 */
@Getter
@Setter
@ApiModel(description = "基本分页查询响应")
@NoArgsConstructor
@AllArgsConstructor
public class BasePagingResp extends BaseResp{

    @ApiModelProperty("当前页码，从1开始")
    private Integer page;

    @ApiModelProperty("分页大小，0表示不分页")
    private Integer pageSize;

    @ApiModelProperty("页码总数")
    private Integer pageCount = 0;

    @ApiModelProperty("记录总数")
    private Long recordCount;

    @ApiModelProperty("是否还有下一页")
    private Boolean hasMore;

}

package cn.caijiajia.payment.common.resp.paging;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liMingLiang
 * @date 2019-04-14
 */
@Data
public class BasePagingResultResp {

    @ApiModelProperty("当前页码，从1开始")
    private Integer page = 1;

    @ApiModelProperty("分页大小，0表示不分页")
    private Integer pageSize = 20;

    @ApiModelProperty("页码总数")
    private Integer pageCount = 0;

    @ApiModelProperty("记录总数")
    private Long recordCount;

    @ApiModelProperty("是否还有下一页")
    private Boolean hasMore;
}

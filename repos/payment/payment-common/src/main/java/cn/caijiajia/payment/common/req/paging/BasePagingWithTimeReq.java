package cn.caijiajia.payment.common.req.paging;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019-04-14
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BasePagingWithTimeReq extends BasePagingReq {

    @ApiModelProperty("查询时间范围起始")
    private Date timeStart;

    @ApiModelProperty("查询时间范围截止")
    private Date timeEnd;
}

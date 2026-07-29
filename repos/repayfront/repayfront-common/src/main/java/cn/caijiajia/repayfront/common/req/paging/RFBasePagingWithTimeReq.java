package cn.caijiajia.repayfront.common.req.paging;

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
public class RFBasePagingWithTimeReq extends RFBasePagingReq {

    @ApiModelProperty("查询时间范围起始")
    private Date timeStart;

    @ApiModelProperty("查询时间范围截止")
    private Date timeEnd;
}

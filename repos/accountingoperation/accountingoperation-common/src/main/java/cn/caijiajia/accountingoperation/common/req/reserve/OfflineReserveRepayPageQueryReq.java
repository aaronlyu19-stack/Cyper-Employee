package cn.caijiajia.accountingoperation.common.req.reserve;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author maxinyu
 * @description:
 * @date 2023-10-12 18:43
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OfflineReserveRepayPageQueryReq extends OfflineReserveRepayQueryReq {
    private static final long serialVersionUID = -2779135279164374087L;

    @ApiModelProperty("分页条数")
    protected Integer pageSize;
    @ApiModelProperty("页码")
    protected Integer pageNo;
    @ApiModelProperty("预约状态")
    protected String reserveState;
    @ApiModelProperty("预约订单号")
    protected String billNo;

}

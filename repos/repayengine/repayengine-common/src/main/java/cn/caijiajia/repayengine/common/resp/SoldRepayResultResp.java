package cn.caijiajia.repayengine.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 出让订单还款结果查询响应
 * @author Claude Code
 * @date 2026-03-13
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "出让订单还款结果查询响应")
public class SoldRepayResultResp {

    @ApiModelProperty(value = "出让还款申请编号")
    private String repayApplyNo;

    @ApiModelProperty(value = "还款状态: INIT_ABORT/PROCESSING/SUCCESS/FAILED")
    private String repayStatus;

    @ApiModelProperty(value = "状态描述")
    private String statusDesc;

    @ApiModelProperty(value = "还款金额(分)")
    private Integer repayAmount;
}
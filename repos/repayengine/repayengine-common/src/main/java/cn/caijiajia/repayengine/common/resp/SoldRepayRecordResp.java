package cn.caijiajia.repayengine.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 出让订单还款记录响应
 * @author Claude Code
 * @date 2026-03-13
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "出让订单还款记录响应")
public class SoldRepayRecordResp {

    @ApiModelProperty(value = "出让还款申请编号")
    private String repayApplyNo;

    @ApiModelProperty(value = "用户ID")
    private String uid;

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "业务流水号")
    private String bizSerial;

    @ApiModelProperty(value = "受让方机构Code")
    private String bizCode;

    @ApiModelProperty(value = "受让方机构名称")
    private String bizCodeName;

    @ApiModelProperty(value = "还款金额(分)")
    private Integer repayAmount;

    @ApiModelProperty(value = "还款卡id")
    private String bankCardId;

    @ApiModelProperty(value = "还款状态")
    private String repayStatus;

    @ApiModelProperty(value = "还款方式")
    private String repayWay;

    @ApiModelProperty(value = "还款时间")
    private String createAt;
}
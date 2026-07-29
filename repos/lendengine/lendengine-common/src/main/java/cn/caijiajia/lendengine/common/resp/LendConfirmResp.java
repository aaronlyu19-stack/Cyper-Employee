package cn.caijiajia.lendengine.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Auther: houjun
 * @Date: 2018/6/8 15:42
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("借款申请确认响应")
public class LendConfirmResp extends LendengineBaseResp{

    /**
     * 放款方
     */
    @ApiModelProperty(value = "资方")
    private String assetBank;
    /**
     * 放款方产品
     */
    @ApiModelProperty(value = "资金包")
    private String assetProductId;
    /**
     * 订单编号
     */
    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "借款结果类型，取值：COMMON, AUDITING, NONE")
    private String lendResultType;

    @ApiModelProperty(value = "借款卡Id")
    private String lendCardId;

    @ApiModelProperty(value = "用户年化定价")
    private BigDecimal annualFeeRate;

    @ApiModelProperty(value = "实际对客年化费率")
    private BigDecimal actualAnnualFeeRate;
    /**
     * 审核状态
     */
    @ApiModelProperty(value = "审核状态")
    private String loanAuditStatus;
    /**
     * 风控审核拒绝原因
     */
    @ApiModelProperty(value = "风控审核拒绝原因")
    private String refuseReason;

}

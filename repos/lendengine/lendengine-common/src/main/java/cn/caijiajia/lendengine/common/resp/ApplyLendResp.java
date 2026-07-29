package cn.caijiajia.lendengine.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("借款申请确认「还享花」响应")
public class ApplyLendResp extends LendengineBaseResp{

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

    /**
     * 审核状态
     */
    @ApiModelProperty(value = "审核状态")
    private String loanAuditStatus;

    /**
     * 申请借款金额
     * 借款使用交易满减券时，该字段必有值
     */
    @ApiModelProperty(value = "申请借款金额，借款使用交易满减券时，该字段必有值")
    private Integer applyLendAmount;

    /**
     * 真实借款金额
     * 借款使用交易满减券时，该字段必有值
     */
    @ApiModelProperty(value = "真实借款金额，借款使用交易满减券时，该字段必有值")
    private Integer realLendAmount;
}

package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.constant.LendStatusCode;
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
@ApiModel("借款申请结果查询响应")
public class GetLendResultV2Resp extends LendengineBaseResp {
    /**
     * @see LendStatusCode
     */
    @ApiModelProperty("借款状态")
    private String lendStatus;
    @ApiModelProperty("资金方code")
    private String assetBank;
    @ApiModelProperty("资金包code")
    private String assetProductId;
    @ApiModelProperty("借款状态描述")
    private String statusDesc;
    @ApiModelProperty("订单号,可能与提交时返回的不同")
    private String orderNo;
    @ApiModelProperty("权益订单号")
    private String equityOrderNo;
    @ApiModelProperty("优惠券ID")
    private String couponId;
    @ApiModelProperty("提交流水号")
    private String submitBizSerial;
    @ApiModelProperty("实际放款流水号")
    private String realBizSerial;
    /**
     * 真实放款状态
     * init("初始"),
     * confirmed("已确认"),
     * canceled("已取消"),
     * audited("审核通过"),
     * rejected("审核拒绝"),
     * signing("签约中"),
     * auditing("审核中"),
     * lent("已放款"),
     * lending("放款中"),
     * lendFailed("放款失败"),
     * pushHold("推单hold帐"),
     * lendHold("借款hold帐"),
     * payoff("结清"),
     */
    @ApiModelProperty("真实放款状态，特别说明:payoff会返回lent如果有特殊需求，请咨询lendengine开发" +
            "，\n" +
            "init(\"初始\"),\n" +
            "confirmed(\"已确认\"),\n" +
            "canceled(\"已取消\"),\n" +
            "audited(\"审核通过\"),\n" +
            "rejected(\"审核拒绝\"),\n" +
            "signing(\"签约中\"),\n" +
            "auditing(\"审核中\"),\n" +
            "lent(\"已放款\"),\n" +
            "lending(\"放款中\"),\n" +
            "lendFailed(\"放款失败\"),\n" +
            "pushHold(\"推单hold帐\"),\n" +
            "lendHold(\"借款hold帐\"),\n" +
            "payoff(\"结清\"),")
    private String realLendStatus;
    @ApiModelProperty("是否引导用户再次借款")
    private Boolean riskGuideLoanFlag;
    @ApiModelProperty("申请借款金额 借款使用交易满减券时，该字段必有值")
    private Integer applyLendAmount;
    @ApiModelProperty("真实借款金额 借款使用交易满减券时，该字段必有值")
    private Integer realLendAmount;
}

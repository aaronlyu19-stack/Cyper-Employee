package cn.caijiajia.lendengine.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@ApiModel("轻交易策略输入")
public class LightTradeStrategyInfo {

    @ApiModelProperty(value = "策略标识")
    private String lendRouteWay;

    @ApiModelProperty("借款期数")
    private Integer decisionLendStage;

    @ApiModelProperty("借款金额")
    private Integer decisionLendAmount;

    @ApiModelProperty("券前利率")
    private String decisionReqBeforeFeeRate;

    @ApiModelProperty("券后利率")
    private String decisionReqAfterFeeRate;

    @ApiModelProperty("协议号列表")
    private List<String> repayNo;

    @ApiModelProperty("支付通道列表")
    private List<String> repayCardNoSignChannels;

    @ApiModelProperty("还款卡所属银行")
    private String cardBank;

    @ApiModelProperty("业务类型")
    private String bizType;

    @ApiModelProperty("业务类型标签")
    private List<String> bizTypeTag;

    @ApiModelProperty("券类型")
    private String couponType;

    @ApiModelProperty("做过轻资方协议支付的资方")
    private List<String> lgtRepayBank;

    @ApiModelProperty("原重资产失败原因")
    private String heavyFailReason;

    @ApiModelProperty(value = "扩展输入项")
    private Map<String,Object> extInputField;

    @ApiModelProperty(value = "轮询过的资方列表")
    private List<String> pollingBanks;

}

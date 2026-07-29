package cn.caijiajia.hbloandeal.common.enums;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel("试算请求动因枚举")
public enum TrialInfoModifyReasonEnum {

    @ApiModelProperty("试算改变金额动因")
    LEND_AMOUNT_CHANGED,

    @ApiModelProperty("试算改变期数动因")
    STAGE_CHANGED,

    @ApiModelProperty("试算改变优惠券动因")
    COUPON_CHANGED,

    @ApiModelProperty("试算改变卡动因")
    CARD_CHANGED,

    @ApiModelProperty("试算改变还款方式动因")
    REPAYMENTWAY_CHANGED
}

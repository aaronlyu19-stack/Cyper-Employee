package cn.caijiajia.payment.common.constant;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2019-05-08 13:49
 */
@ApiModel(value = "绑卡子类型")
public enum SignCardTypeEnum {

    ORDINARY("普通签约绑卡"),
    AGREEMENT("储蓄卡协议绑卡"),
    DEBIT_VALIDATION_CARD("储蓄卡鉴权绑卡"),
    CREDIT_REPAY_BIND("信用卡还款绑卡"),
    ONE_CLICK_BIND("一键绑卡"),
    ;

    @Getter
    @ApiModelProperty(value = "类型描述",example = "储蓄卡协议绑卡")
    private String caption;

    SignCardTypeEnum(String caption){
        this.caption = caption;
    }
}

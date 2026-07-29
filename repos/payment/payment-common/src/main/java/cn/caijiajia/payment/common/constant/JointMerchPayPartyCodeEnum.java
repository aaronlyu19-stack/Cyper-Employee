package cn.caijiajia.payment.common.constant;

import lombok.Getter;

/**
 * 联合代付，付款方
 */
@Getter
public enum JointMerchPayPartyCodeEnum {

    XD("小贷"),
    BANK("资方"),
    ;


    private String desc;

    JointMerchPayPartyCodeEnum(String desc) {
        this.desc = desc;
    }
}

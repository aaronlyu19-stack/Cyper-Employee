package cn.caijiajia.repayengine.common.enums;

import lombok.Getter;

/**
 * @author limingliang
 */
@Deprecated
public enum WelfareType {

    COUPPON_PAY("优惠券抵扣"), MANUAL_RELIEF("人工豁免");

    @Getter
    private String caption;

    WelfareType(String caption) {
        this.caption = caption;
    }


}

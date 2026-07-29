package cn.caijiajia.repayengine.common.enums;

import lombok.Getter;

/**
 * @author limingliang
 */

public enum PayChannel {
    DOCKING("资方支付"),
    PAYMENT("数禾支付"),
    GUARANTEE("担保渠道支付"),
    PARTNER("合作方渠道"),
    TOUTIAO("今日头条扣款"),
    SYSTEM("系统调整"),
    COUPON("优惠券抵扣"),
    AO_OFFLINE("数禾线下支付"),
    DOCKING_OFFLINE("资方线下支付"),
    ACCOUNT_BALANCE("溢缴款账户支付");
    @Getter
    private String caption;

    PayChannel(String caption) {
        this.caption = caption;
    }

    public boolean isDocking(){
        return DOCKING.equals(this);
    }

    public boolean isPayment(){
        return PAYMENT.equals(this);
    }

    public boolean isTouTiao(){
        return TOUTIAO.equals(this);
    }

    public boolean isSystem(){
        return SYSTEM.equals(this);
    }

    public boolean isCoupon(){
        return COUPON.equals(this);
    }

    public boolean isAoOffline(){
        return AO_OFFLINE.equals(this);
    }

    public boolean isDockingOffline(){
        return DOCKING_OFFLINE.equals(this);
    }

    public boolean isAccountBalance(){
        return ACCOUNT_BALANCE.equals(this);
    }

}

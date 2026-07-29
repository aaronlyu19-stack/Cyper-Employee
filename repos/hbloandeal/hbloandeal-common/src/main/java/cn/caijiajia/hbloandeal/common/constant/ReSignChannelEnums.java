package cn.caijiajia.hbloandeal.common.constant;

/**
 * 二次签约渠道
 *
 * @author hh～～
 * @date 2022/6/30 6:37 PM
 */
public enum ReSignChannelEnums {

    ASSET_SIGN("资方签约"),
    ALI_PAY_SIGN("支付宝签约"),
    HB_SIGN("还呗签约"),
    NULL("NULL"),
    NONE("");

    private String desc;

    ReSignChannelEnums(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

}

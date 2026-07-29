package cn.caijiajia.hbloandeal.contants;

/**
 * 协议签约状态
 */
public enum SignStatusEnum {
    /**
     * 借款场景
     */
    SIGNED("已签约"),
    UNSIGN("未签约"),
    BIND_CARD("用户未绑卡");

    private String desc;

    SignStatusEnum(String desc) {
        this.desc = desc;
    }

}

package cn.caijiajia.payment.common.enums;

/**
 * @author LiLinZhi
 * @date 2018-04-24 下午3:04
 */
public enum WeChatCheckNameEnum {

    NO_CHECK("不校验真实姓名"),
    FORCE_CHECK("强校验真实姓名");

    private String desc;

    WeChatCheckNameEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}

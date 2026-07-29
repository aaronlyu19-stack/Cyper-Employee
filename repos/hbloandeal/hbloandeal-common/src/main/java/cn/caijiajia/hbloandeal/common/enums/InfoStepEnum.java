package cn.caijiajia.hbloandeal.common.enums;

/**
 * Created by roderickWang on 12/23/15.
 */
public enum InfoStepEnum {
    CREATED("创建"), IDENTIFICATION_NO("已上传身份证"), PHOTO("已人脸识别"), CREDIT_CARD("已上传信用卡"), COMMON_INFO("已上传基本信息"), AUTO_AUDIT("已进入审核"), CONTRACT("已阅读协议"),
    MOBILE("已完成手机验证");

    private String describe;

    InfoStepEnum(String describe) {
        this.describe = describe;
    }

    public String getDescribe() {
        return describe;
    }

    public void setDescribe(String describe) {
        this.describe = describe;
    }
}

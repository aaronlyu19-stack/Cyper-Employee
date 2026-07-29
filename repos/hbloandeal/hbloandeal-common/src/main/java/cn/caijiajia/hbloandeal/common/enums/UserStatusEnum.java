package cn.caijiajia.hbloandeal.common.enums;

/**
 * 用户状态
 * Created by xuhualong on 16/8/16.
 */
public enum UserStatusEnum {
    GUEST("未登录、未开始申请"),
    NOT_APPLY("未申请"),
    CONTRACT("同意协议"),
    PHOTO("完成人脸识别"),
    IDENTIFICATION_NO("完成身份验证"),
    CREDIT_CARD("完成卡片信息"),
    COMMON_INFO("完成个人资料"),
    VERIFY_MOBILE("完成手机验证"),
    AUTO_AUDITING("等待审核"),
    PRELOAN("预借款"),
    AUDIT_DENIED("审核拒绝"),
    OVER_TIME("重审超时"),
    AUDIT_ACCEPTED("审核通过"),
    H5_USER_PASS("H5用户审核通过"),
    H5_USER_AUDITING("H5用户审核中"),
    IN_REAPPLY_TIME("重审有效期内"),
    VERIFY_MOBILE_NEED_ZHIMA("完成手机验证,还需要认证芝麻信用"),
    GREY_LIST_SUPPLEMENT("灰名单补件中"),
    DS_PRE_AUDIT_FAIL("直销预审失败"),
    DS_APPLY_COMMITED("直销申请提交"),
    DS_SUCCEED("直销审核通过");


    private String description;

    UserStatusEnum(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

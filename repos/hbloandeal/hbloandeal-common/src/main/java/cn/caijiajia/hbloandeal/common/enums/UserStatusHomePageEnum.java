package cn.caijiajia.hbloandeal.common.enums;

public enum UserStatusHomePageEnum {

    GUEST("游客"),
    NOT_APPLY("注册未申请"),
    IN_REAPPLY_TIME("邀请重申未申请"),
    CONTRACT("同意协议"),//属于APPLYING
    PHOTO("完成人脸识别"),//属于APPLYING
    IDENTIFICATION_NO("完成身份验证"),//属于APPLYING
    CREDIT_CARD("完成卡片信息"),//属于APPLYING
    COMMON_INFO("完成个人资料"),//属于APPLYING
    VERIFY_MOBILE("完成手机验证"),//属于APPLYING
    APPLYING("申请中"),
    AUTO_AUDITING("申完审核中"),
    AUDIT_DENIED("审核被绝"),
    AUDIT_ACCEPTED("审核通过"),
    DS_PRE_AUDIT_FAIL("直销预审失败"),
    DS_APPLY_COMMITED("直销申请提交"),
    DS_SUCCEED("直销审核通过");

    private String description;

    UserStatusHomePageEnum(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

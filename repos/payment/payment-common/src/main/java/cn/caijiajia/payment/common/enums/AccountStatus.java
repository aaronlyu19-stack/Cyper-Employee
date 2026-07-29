package cn.caijiajia.payment.common.enums;

import lombok.Getter;

/**
 * 账户状态
 *
 * @author: wuqingwu
 * @create: 2025/05/07 14:23
 */
@Getter
public enum AccountStatus {

    INIT("初始化"),
    APPROVING("工单审批中"),
    PRE_SUBMIT("待提交"),
    PROCESSING("开户申请中"),
    PRE_VERIFY("待验证"),
    SUCCESS("成功"),
    FAILED("失败"),
    CANCEL("销户"),
    ;

    private String desc;

    /**
     * 判断状态是否为终态
     *
     * @param accountStatus 账户状态
     * @return true：终态，false：非终态
     */
    public static boolean isFinalStatus(AccountStatus accountStatus) {
        return SUCCESS.equals(accountStatus) || FAILED.equals(accountStatus);
    }/**
     * 判断状态是否为终态
     *
     * @param accountStatus 账户状态
     * @return true：终态，false：非终态
     */
    public static boolean isFinalStatus(String accountStatus) {
        return SUCCESS.name().equals(accountStatus) || FAILED.name().equals(accountStatus);
    }

    AccountStatus(String desc) {
        this.desc = desc;
    }
}

package cn.caijiajia.hbloandeal.card.constant;

/**
 * 类的功能
 *
 * @author sjh
 * @date 2022/2/23 11:23 AM
 */
public enum VcodeTemplate {
    //注册,重置登陆密码,修改支付密码,绑定储蓄卡,借钱,还钱, 34:信用卡还款,26:大额贷
    REGISTER(10), RESET_LOGIN_PWD(11), MODIFY_PAY_PWD(12), BIND_DEBIT(13), LEND(14), REPAYMENT(15), COMMON(4), CASH_LEND(25), CREDIT_TRANSACTION_LEND(21), STAGE_STORE_LEND(24),
    CREDIT_REPAY(34), LARGE_LOAN(26);

    private Integer templateId;

    VcodeTemplate(Integer templateId) {
        this.templateId = templateId;
    }

    public Integer getTemplateId() {
        return templateId;
    }
}

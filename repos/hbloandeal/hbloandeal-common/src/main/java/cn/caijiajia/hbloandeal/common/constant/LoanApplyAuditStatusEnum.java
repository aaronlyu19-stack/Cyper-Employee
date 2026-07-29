package cn.caijiajia.hbloandeal.common.constant;

/**
 * 清理stagestore依赖，从ss中copy过来的
 */
public enum LoanApplyAuditStatusEnum {
    INIT("创建状态"),
    AUDITING("审核中"),
    PASS("通过"),
    LOANING("放款中"),
    LOAN_SUCCESS("放款成功"),
    LOAN_FAIL("放款失败"),
    REFUSE("拒绝");

    private String mgs = null;

    private LoanApplyAuditStatusEnum(String mgs) {
        this.mgs = mgs;
    }

    public static LoanApplyAuditStatusEnum getbyCode(String status) {
        LoanApplyAuditStatusEnum[] var1 = values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            LoanApplyAuditStatusEnum loanApplyAuditStatusEnum = var1[var3];
            if (loanApplyAuditStatusEnum.toString().equals(status)) {
                return loanApplyAuditStatusEnum;
            }
        }

        return null;
    }
}

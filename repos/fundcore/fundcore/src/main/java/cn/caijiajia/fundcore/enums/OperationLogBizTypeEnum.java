package cn.caijiajia.fundcore.enums;

/**
 * @author MJC
 * @create 2021/8/12
 * @desc 操作日志类型
 **/
public enum OperationLogBizTypeEnum {
    // 年化利率
    INTEREST_RATE,
    // 授信额度
    CREDIT_LIMIT,
    // 授信可用额度
    AVAILABLE_LIMIT,
    // 账户状态
    ACCOUNT_STATUS,
    // 借款准入
    LOAN_CHECK,
    // 调额调价查询
    CREDIT_LIMIT_ADJUST_QUERY,
    //调额调价申请
    CREDIT_LIMIT_ADJUST,
    //授信申请
    CREDIT_APPLY,

    // 授信有效期
    CREDIT_VALID_DATE,

    // 临时总额度变更
    TEMP_TOTAL_LIMIT,

    // 临时额度变更
    TEMP_LIMIT,

    // 临时额度有效期
    TEMP_LIMIT_DUE_DATE,

    ;

    /**
     * 获取枚举
     */
    public static OperationLogBizTypeEnum getEnum(String value) {
        for (OperationLogBizTypeEnum curEnum : OperationLogBizTypeEnum.values()) {
            if (curEnum.toString().equals(value)) {
                return curEnum;
            }
        }
        return null;
    }
}

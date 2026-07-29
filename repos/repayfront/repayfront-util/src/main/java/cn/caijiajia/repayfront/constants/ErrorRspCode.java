package cn.caijiajia.repayfront.constants;

import cn.caijiajia.tradecommon.tradebase.inf.IErrorRepCode;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
public enum ErrorRspCode implements IErrorRepCode {
    /**
     * ErrorRspCode
     */
    REQ_CHECK_TYPE_RANGE_ILLEGAL(10000, "不支持的业务类型或无可用的枚举值，非内部错误"),
    REQ_CHECK_TIME_RANGE_ILLEGAL(10100, "时间取值范围不合法，结束时间不能早于开始时间"),

    DATABASE_DML_NO_EFFECT(20000, "数据库DML操作失败，无影响的行"),
    DATABASE_ILLEGAL_OPERATION(20002, "数据库非法操作，请检查代码逻辑"),

    MGR_CHECK_AUDIT_POLICY_SECTION_ERROR(20100, "章节编码有误，请检查代码"),
    MGR_CHECK_AUDIT_POLICY_OPTION_ERROR(20101, "选项编码有误，请检查代码"),
    MGR_CHECK_AUDIT_POLICY_ARTICLE_ERROR(20102, "审核策略有误，请检查代码"),
    MGR_CHECK_AUDIT_POLICY_OPERATE_UNSUPPORTED(20103, "当前操作不支持，请检查代码"),
    MGR_CHECK_AUDIT_POLICY_EDITION_ERROR(20104, "审核策略版本有误，请检查代码"),
    MGR_CHECK_AUDIT_POLICY_UPDATE_BPM_SUBMIT_REDUNDANCY(20105, "审核规则变更已存在正在审核中的BPM工单，请勿重复提交"),
    MGR_CHECK_AUDIT_POLICY_UPDATE_RECORD_OUT_OF_DATE(20106, "数据已过期，请获取最新的审批规则配置"),

    REPAY_AUDIT_ORDER_NO_NOT_FOUND(21000, "根据借款订单号未能够找到相应的订单或分期信息"),
    REPAY_AUDIT_BILL_CYCLE_NO_NOT_FOUND(21001, "根据还享花账期未能够找到相应的账单信息"),
    REPAY_AUDIT_SECTION_OPTION_NOT_FOUND(21002, "还款审核时，审核规则的option项有误，请检查代码"),
    REPAY_AUDIT_POLICY_MATCH_RESULT_ERROR(21003, "还款审核时，审核规则匹配结果有误，请检查代码"),
    REPAY_AUDIT_RECORD_NOT_FOUND(21004, "还款审核记录未找到，请检查代码"),
    REPAY_AUDIT_MUST_MANUAL_AUDIT_ONLY(21005, "提交还款审核时，必须均为需要人工审核的订单，请检查"),

    STAGE_ORDER_OR_PLAN_CAN_NOT_FOUND(22001, "系统没有找到合适的订单"),
    REPAY_TOOL_CHECK_ERROR(22002, "还款工具检查流程执行异常"),

    ;

    private int code;
    private String msg;


    ErrorRspCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getMsg() {
        return msg;
    }

}

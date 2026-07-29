package cn.caijiajia.paymentengine.common.enums;

import cn.caijiajia.tradecommon.tradebase.inf.IErrorRepCode;

/**
 * @author houjun
 * @date 2018/5/16 19:44
 */
public enum ErrorRspCode implements IErrorRepCode {
    /**
     * ErrorRspCode
     */
    ILLEGAL_VERSION_UPDATE(4006, "实体%s 版本号与预期不符"),
    ILLEGAL_STATUS_UPDATE(4003, "实体%s 状态变更错误,原状态:%s 目标状态:%s"),
    ILLEGAL_STATUS_IS_ENDING(4007, "实体%s 状态变更错误,原状态:%s 已是最终状态"),
    ENTITY_NOT_FOUND(4001, "实体%s不存在"),
    ILLEGAL_DUPLICATE_KEY(4002, "唯一索引冲突,%s"),
    ILLEGAL_PARAM_ERROR(4004, "传参为空"),
    PAY_AMOUNT_NOT_FOUND(4005, "入参金额不能为空"),
    ILLEGAL_CONFIG_ERROR(4008, "配置参数%s 为空"),

    ILLEGAL_DEDUCT_SERIAL_ERROR(4009, "走payment时扣款流水号为空"),
    ILLEGAL_QUERY_MERCHID_ERROR(4010, "payment查询商户号为空"),
    ILLEGAL_MERCHID_MAPPING_DEDUCTTYPE_ERROR(4011, "商户号映射扣款主体不存在"),
    ILLEGAL_CHANNEL_CONFIG_NULL(4012, "渠道映射没有配置"),

    ILLEGAL_FUNSOURCE_MAPPING_ERROR(4013, "资金类型%s 没有映射"),
    ILLEGAL_COMPANYCODE_MAPPING_ERROR(4014, "机构代码%s 没有映射"),
    ILLEGAL_ASSETID_NULL_ERROR(4015, "资金包字段为空"),
    ILLEGAL_ACCOUNTING_NULL_ERROR(4016, "记账返回空"),

    ILLEGAL_TRADE_EVENT_ASSETID_FUNDSOURCE_NULL_ERROR(4017, "记账信息资金包和记账机构都为空"),
    ILLEGAL_TRADE_EVENT_NOT_EQUAL_ACCOUNTING_INPUT_ERROR(4018, "记账fundSource信息和外层记账fundSource信息不一致"),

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

package cn.caijiajia.accountingoperation.common.constants;

import cn.caijiajia.tradecommon.tradebase.inf.IErrorRepCode;

/**
 * Created by zengxiaojie on 2019/6/5.
 */
public enum ErrorRspCode implements IErrorRepCode {

    HAI_ER_V1_TRAIL_NO_SUPPORT(140001, "本页面不支持海尔消金V1的订单扣款"),
    OTHER_PAY_FOLW_NULL(40001, "溢缴款为空"),
    OTHER_PAY_FOLW_NOT_CHARGE_UP(40002, "溢缴款状态非挂账"),
    OTHER_PAY_FOLW_STATUS_CONTROL(40003, "溢缴款为管控状态"),
    OTHER_PAY_REFUND_AMT_NOT_MATCH(40004, "退款金额不匹配"),
    OTHER_PAY_SUBMIT_BPM_ERROR(40005, "BPM提交异常"),
    OTHER_PAY_REFUND_ERROR(40006, "payment退款提交"),
    OTHER_PAY_REFUND_SUBMIT_ERROR(40008, "退款发起异常"),
    OTHER_PAY_REFUND_MULIT_TYPE_EXIST_ERROR(40009, "存在多笔同类型退款数据"),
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

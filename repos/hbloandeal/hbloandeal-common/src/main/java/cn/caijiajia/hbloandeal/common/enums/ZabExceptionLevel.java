package cn.caijiajia.hbloandeal.common.enums;

import cn.caijiajia.framework.exceptions.CjjException;

public enum ZabExceptionLevel {
    CANT_REPAY(1, "您的该笔订单暂不支持提前还款，将在到期日进行自动扣款，请保持银行卡资金充足", CjjException.ErrorLevel.NORMAL);

    private Integer priority;

    private String desp;

    private CjjException.ErrorLevel errorLevel;

    ZabExceptionLevel(Integer priority, String desp, CjjException.ErrorLevel errorLevel) {
        this.priority = priority;
        this.desp = desp;
        this.errorLevel = errorLevel;
    }

    public Integer getPriority() {
        return priority;
    }

    public String getDesp() {
        return desp;
    }

    public CjjException.ErrorLevel getErrorLevel() {
        return errorLevel;
    }
}

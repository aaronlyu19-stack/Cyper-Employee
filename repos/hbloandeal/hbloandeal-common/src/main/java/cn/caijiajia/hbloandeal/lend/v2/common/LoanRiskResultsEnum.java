package cn.caijiajia.hbloandeal.lend.v2.common;

import lombok.Getter;

public enum LoanRiskResultsEnum {
    init("初始"),
    confirmed("已确认"),
    canceled("已取消"),
    audited("审核通过"),
    rejected("审核拒绝"),
    auditing("审核中"),
    lent("已放款"),
    lending("放款中"),
    lendFailed("放款失败"),
    pushHold("推单hold帐"),
    lendHold("借款hold帐");

    @Getter
    private String riskResult;

    LoanRiskResultsEnum(String riskResult) {
        this.riskResult = riskResult;
    }
    }

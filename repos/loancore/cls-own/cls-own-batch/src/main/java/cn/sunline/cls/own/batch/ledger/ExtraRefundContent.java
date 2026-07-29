package cn.sunline.cls.own.batch.ledger;

import java.io.Serializable;

/**
 * @program loancore
 * @description:
 * @author: moruihai
 * @create: 2021/03/19 00:08
 */
public class ExtraRefundContent implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 退货类型
     */
    private String refundType;

    public String getRefundType() {
        return refundType;
    }

    public void setRefundType(String refundType) {
        this.refundType = refundType;
    }
}

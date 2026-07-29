package cn.sunline.cls.base.service.comm.bo;

import java.math.BigDecimal;

/**
 * 〈一句话功能简述〉<br>
 * 放款金额校验结果
 * @author wangtaotao
 * @see [相关类/方法]（可选）
 * @since [产品/模块版本] （可选）
 */
public class WithdrawAmtCheckResp {

    /**
     * 校验结果
     */
    private boolean overLimit = false;
    /**
     * 借款金额
     */
    private BigDecimal withdrawAmt;
    /**
     * 在借金额
     */
    private BigDecimal lendingAmt;
    /**
     * 限制金额上限
     */
    private Integer withdrawAmtLimit;

    public boolean isOverLimit() {
        return overLimit;
    }

    public void setOverLimit(boolean overLimit) {
        this.overLimit = overLimit;
    }

    public Integer getWithdrawAmtLimit() {
        return withdrawAmtLimit;
    }

    public void setWithdrawAmtLimit(Integer withdrawAmtLimit) {
        this.withdrawAmtLimit = withdrawAmtLimit;
    }

    public BigDecimal getWithdrawAmt() {
        return withdrawAmt;
    }

    public void setWithdrawAmt(BigDecimal withdrawAmt) {
        this.withdrawAmt = withdrawAmt;
    }

    public BigDecimal getLendingAmt() {
        return lendingAmt;
    }

    public void setLendingAmt(BigDecimal lendingAmt) {
        this.lendingAmt = lendingAmt;
    }
}

package cn.sunline.cls.own.service.api.tfc.compen.proto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * TermResp
 *
 * @author mengfs
 * @date 2017/7/17
 */
public class TermResp {
    private BigDecimal prin;//回购本金
    private BigDecimal interest;//回购利息
    private BigDecimal penalty;//回购罚息
    private BigDecimal fee;//回购其它费用

    public BigDecimal getPrin() {
        return prin;
    }

    public void setPrin(BigDecimal prin) {
        this.prin = prin;
    }

    public BigDecimal getInterest() {
        return interest;
    }

    public void setInterest(BigDecimal interest) {
        this.interest = interest;
    }

    public BigDecimal getPenalty() {
        return penalty;
    }

    public void setPenalty(BigDecimal penalty) {
        this.penalty = penalty;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }
}

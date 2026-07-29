package cn.sunline.cls.own.service.api.tfc.repay.proto;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * @Author: Qin Ling
 * @Description: 在线还账单请求体
 * @Date:Create：in 2020/4/15 18:18
 */
public class CustRepayStmtReq extends ReqInfo {
    private static final long serialVersionUID = 1192450442999770318L;
    /**
     * 外部交易流水
     */
    @NotBlank(message="外部交易流水不能为空")
    @JsonProperty
    private  String exTxnSeq;

    /**
     * 合同号
     */
    @NotBlank(message = "合同号不能为空")
    @JsonProperty
    private String contrNo;

    /**
     * 账期
     */
    @NotBlank(message = "账期不能为空")
    @JsonProperty
    private String stmtNo;

    /**
     * 还款金额
     */
    @NotBlank(message = "还款金额不能为空")
    @JsonProperty
    private BigDecimal repayAmt;

    public String getExTxnSeq() {
        return exTxnSeq;
    }

    public void setExTxnSeq(String exTxnSeq) {
        this.exTxnSeq = exTxnSeq;
    }

    public String getContrNo() {
        return contrNo;
    }

    public void setContrNo(String contrNo) {
        this.contrNo = contrNo;
    }

    public String getStmtNo() {
        return stmtNo;
    }

    public void setStmtNo(String stmtNo) {
        this.stmtNo = stmtNo;
    }

    public BigDecimal getRepayAmt() {
        return repayAmt;
    }

    public void setRepayAmt(BigDecimal repayAmt) {
        this.repayAmt = repayAmt;
    }
}

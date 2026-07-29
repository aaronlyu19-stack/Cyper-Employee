package cn.sunline.cls.own.service.api.tfc.repay.proto;

import cn.sunline.rpc.common.txn.process.RespInfo;
import com.fasterxml.jackson.annotation.JsonProperty;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * @Author: Qin Ling
 * @Description: 在线还账单接口返回体
 * @Date:Create：in 2020/4/15 18:33
 */
public class RepayStmtResp extends RespInfo {
    private static final long serialVersionUID = 2251297320802510293L;
    /**
     * 合同号
     */
    @NotBlank(message="合同号不能为空")
    @JsonProperty
    private String contrNo;
    /**
     * 账期
     */
    @NotBlank(message="stmtNo")
    @JsonProperty
    private String stmtNo;
    /**
     * 还款金额
     */
    @DecimalMin(value="0", inclusive=false, message="还款金额必须大于0")
    @JsonProperty
    private BigDecimal repayAmt;
    /**
     * 溢缴款金额
     */
    @NotBlank(message="depositAmt")
    @JsonProperty
    private BigDecimal depositAmt;
    /**
     * 订单编号
     */
    @NotBlank(message="orderId")
    @JsonProperty
    private String orderId;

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

    public BigDecimal getDepositAmt() {
        return depositAmt;
    }

    public void setDepositAmt(BigDecimal depositAmt) {
        this.depositAmt = depositAmt;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
}

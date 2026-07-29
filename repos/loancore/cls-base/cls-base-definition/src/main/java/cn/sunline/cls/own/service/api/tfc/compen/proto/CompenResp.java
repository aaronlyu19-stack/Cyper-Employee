/**
 * 
 */
package cn.sunline.cls.own.service.api.tfc.compen.proto;

import java.math.BigDecimal;
import java.util.List;

import javax.validation.constraints.NotBlank;

import cn.sunline.rpc.common.txn.process.RespInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 贷款形态变更公共请求体
 * 
 * @author Lisy
 * @date 2017年3月17日
 * @version 1.0
 */
public class CompenResp extends RespInfo {
	private static final long serialVersionUID = 1L;

	/**
	 * 借据号
	 */
	@NotBlank(message = "借据号不能为空")
	@JsonProperty
	private String billNo;

	@JsonProperty
    private BigDecimal redeemAmt;
	@JsonProperty
    private BigDecimal redeemPrin;
	@JsonProperty
    private BigDecimal redeemInterest;
	@JsonProperty
    private BigDecimal redeemPenalty;
	@JsonProperty
    private BigDecimal redeemFee;
	@JsonProperty
    private List<TermResp> termList;

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public BigDecimal getRedeemAmt() {
        return redeemAmt;
    }

    public void setRedeemAmt(BigDecimal redeemAmt) {
        this.redeemAmt = redeemAmt;
    }

    public BigDecimal getRedeemPrin() {
        return redeemPrin;
    }

    public void setRedeemPrin(BigDecimal redeemPrin) {
        this.redeemPrin = redeemPrin;
    }

    public BigDecimal getRedeemInterest() {
        return redeemInterest;
    }

    public void setRedeemInterest(BigDecimal redeemInterest) {
        this.redeemInterest = redeemInterest;
    }

    public BigDecimal getRedeemPenalty() {
        return redeemPenalty;
    }

    public void setRedeemPenalty(BigDecimal redeemPenalty) {
        this.redeemPenalty = redeemPenalty;
    }

    public BigDecimal getRedeemFee() {
        return redeemFee;
    }

    public void setRedeemFee(BigDecimal redeemFee) {
        this.redeemFee = redeemFee;
    }

    public List<TermResp> getTermList() {
        return termList;
    }

    public void setTermList(List<TermResp> termList) {
        this.termList = termList;
    }
}

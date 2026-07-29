package cn.sunline.cls.own.service.api.tfc.repayIncome.proto;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import cn.sunline.rpc.common.txn.process.RespInfo;
import cn.sunline.yer.dictionary.enums.OrderType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: Qin Ling
 * @Description: 还款入账请求体
 * @Date:Create：in 2020/4/24 17:57
 */
@ApiModel("还款入账响应对象")
public class RepayIncomeResp extends RespInfo {

    private static final long serialVersionUID = -6563008867997131547L;
    /**
     * 还款总金额
     */
	@ApiModelProperty("还款总金额")
    private BigDecimal totalAmount;

    /**
     * 实际还款总金额
     */
	@ApiModelProperty("实际还款总金额")
    private BigDecimal actualAmount;

    /**
     * 入账状态
     */
	@ApiModelProperty("入账状态")
    private String repayStatus;
    
    /**
     * 用户id
     */
	@ApiModelProperty("用户id")
    private String uid;

    /**
     * 入账明细
     */
	@ApiModelProperty("入账明细")
    private List<RepayDetail> repayDetailList;

    /**
     * 结清借据
     */
	@ApiModelProperty("结清借据")
    private List<String> settleBillList;

    /**
     * 结清借据结合
     */
	@ApiModelProperty("结清借据结合")
    private List<SettleTerm> settleTermList;

    /**
     * 入账时间
     */
	@ApiModelProperty("入账时间")
    private Date incomeDate;

    /**
     * 还款方式
     */
	@ApiModelProperty("还款方式 WITHDRAW|提货提款 LENDING|放款 RETURN|退货 REPAY_DEPOSIT|主动还款 REPAY_CURR|当期还款 REPAY_ALL|提前还款 DD_REPAY|约定批扣 OVER_DUE_REPAY|逾期划扣 ADV_SETTLE|提前结清还款 DEPOSIT|溢缴款提取 EXTEND|展期 CYCLE_DAY|变更还款日 SHRINK|提前还款缩额 RECALC_STMT|账单分期 SHORTEN|提前还款缩期 AUTO_DEDUCT|批扣 MANUAL_REPAY|主动还款 MANUAL_DEDUCT_ALL|催收全额补扣 MANUAL_PARTIAL_DEDUCT|催收部分扣款 OFFLINE_REPAY|缴款补入账 REPAY_REVOKE|还款撤销")
    private OrderType deductType;


    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getActualAmount() {
        return actualAmount;
    }

    public void setActualAmount(BigDecimal actualAmount) {
        this.actualAmount = actualAmount;
    }

    public String getRepayStatus() {
        return repayStatus;
    }

    public void setRepayStatus(String repayStatus) {
        this.repayStatus = repayStatus;
    }

    public List<RepayDetail> getRepayDetailList() {
        return repayDetailList;
    }

    public void setRepayDetailList(List<RepayDetail> repayDetailList) {
        this.repayDetailList = repayDetailList;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public List<String> getSettleBillList() {
        return settleBillList;
    }

    public void setSettleBillList(List<String> settleBillList) {
        this.settleBillList = settleBillList;
    }

    public List<SettleTerm> getSettleTermList() {
        return settleTermList;
    }

    public void setSettleTermList(List<SettleTerm> settleTermList) {
        this.settleTermList = settleTermList;
    }

    public Date getIncomeDate() {
        return incomeDate;
    }

    public void setIncomeDate(Date incomeDate) {
        this.incomeDate = incomeDate;
    }

    public OrderType getDeductType() {
        return deductType;
    }

    public void setDeductType(OrderType deductType) {
        this.deductType = deductType;
    }
}

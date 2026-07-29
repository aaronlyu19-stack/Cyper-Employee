package cn.sunline.feignclient.model.tfc;

import java.util.Date;
import java.util.List;

import cn.sunline.rpc.common.txn.process.RespInfo;
import cn.sunline.yer.dictionary.enums.OrderType;

/**
 * @Author: Qin Ling
 * @Description: 还款入账请求体
 * @Date:Create：in 2020/4/24 17:57
 */
public class RepayIncomeRespFeign extends RespInfo {

    /**
     * 还款总金额
     */
    private Integer totalAmount;

    /**
     * 实际还款总金额
     */
    private Integer actualAmount;

    /**
     * 入账状态
     */
    private String repayStatus;
    
    /**
     * 用户id
     */
    private String uid;

    /**
     * 入账明细
     */
    private List<RepayDetailFeign> repayDetailList;

    /**
     * 结清借据
     */
    private List<String> settleBillList;

    /**
     * 结清借据结合
     */
    private List<SettleTermFeign> settleTermList;

    /**
     * 入账时间
     */
    private Date incomeDate;

    /**
     * 还款方式
     */
    private OrderType deductType;


    public Integer getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Integer totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Integer getActualAmount() {
        return actualAmount;
    }

    public void setActualAmount(Integer actualAmount) {
        this.actualAmount = actualAmount;
    }

    public String getRepayStatus() {
        return repayStatus;
    }

    public void setRepayStatus(String repayStatus) {
        this.repayStatus = repayStatus;
    }

    public List<RepayDetailFeign> getRepayDetailList() {
        return repayDetailList;
    }

    public void setRepayDetailList(List<RepayDetailFeign> repayDetailList) {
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

    public List<SettleTermFeign> getSettleTermList() {
        return settleTermList;
    }

    public void setSettleTermList(List<SettleTermFeign> settleTermList) {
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

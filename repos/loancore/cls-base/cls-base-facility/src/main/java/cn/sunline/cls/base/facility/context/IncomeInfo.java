package cn.sunline.cls.base.facility.context;

import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeOrderTrial;

import java.util.Date;
import java.util.List;

/**
 * 入账信息
 * @author wangtaotao
 */
public class IncomeInfo {

    /**
     * 入账流水号
     */
    private String extBizOrderId;
    /**
     * 入账编号
     */
    private Integer incomeNo;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 扣款方式
     */
    private String deductType;
    /**
     * 入账试算结果列表
     */
    private List<IncomeOrderTrial> incomeOrderTrials;
    /**
     * 资方入账时间
     */
    private Date dockingIncomeDate;

    public String getExtBizOrderId() {
        return extBizOrderId;
    }

    public void setExtBizOrderId(String extBizOrderId) {
        this.extBizOrderId = extBizOrderId;
    }

    public List<IncomeOrderTrial> getIncomeOrderTrials() {
        return incomeOrderTrials;
    }

    public void setIncomeOrderTrials(List<IncomeOrderTrial> incomeOrderTrials) {
        this.incomeOrderTrials = incomeOrderTrials;
    }

    public Integer getIncomeNo() {
        return incomeNo;
    }

    public void setIncomeNo(Integer incomeNo) {
        this.incomeNo = incomeNo;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getDeductType() {
        return deductType;
    }

    public void setDeductType(String deductType) {
        this.deductType = deductType;
    }

    public Date getDockingIncomeDate() {
        return dockingIncomeDate;
    }

    public void setDockingIncomeDate(Date dockingIncomeDate) {
        this.dockingIncomeDate = dockingIncomeDate;
    }
}
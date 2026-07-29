package cn.sunline.cls.base.facility.context;

import cn.sunline.cls.infrastructure.shared.model.*;

import java.util.*;

/**
 * 协商还款入账日切数据集
 *
 * @author wangtaotao
 */
public class NegotiateInfo {

    /**
     * 业务日期
     */
    private Date bizDate;
    /**
     * 处理日期
     */
    private Date processDate;
    /**
     * 订单号
     */
    private String billNo;
    /**
     * 借据协商还款成功记录
     */
    private ClsNegotiateFlow loanNegotiateFlow;
    /**
     * 协商还款期供
     * 按期数升序排序, 转入期供
     */
    private List<ClsTermNegotiate> termNegotiateList = new ArrayList<>();

    public Date getBizDate() {
        return bizDate;
    }

    public void setBizDate(Date bizDate) {
        this.bizDate = bizDate;
    }

    public Date getProcessDate() {
        return processDate;
    }

    public void setProcessDate(Date processDate) {
        this.processDate = processDate;
    }

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public List<ClsTermNegotiate> getTermNegotiateList() {
        return termNegotiateList;
    }

    public void setTermNegotiateList(List<ClsTermNegotiate> termNegotiateList) {
        this.termNegotiateList = termNegotiateList;
    }

    public ClsNegotiateFlow getLoanNegotiateFlow() {
        return loanNegotiateFlow;
    }

    public void setLoanNegotiateFlow(ClsNegotiateFlow loanNegotiateFlow) {
        this.loanNegotiateFlow = loanNegotiateFlow;
    }
}

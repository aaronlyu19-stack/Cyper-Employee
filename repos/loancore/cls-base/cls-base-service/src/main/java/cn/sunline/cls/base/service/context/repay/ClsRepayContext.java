package cn.sunline.cls.base.service.context.repay;

import cn.sunline.cls.base.facility.context.IncomeInfo;
import cn.sunline.cls.base.facility.context.RepayClsLoanInfo;
import cn.sunline.cls.base.facility.context.RepayInfo;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsStmt;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.rpc.common.txn.process.RespInfo;
import com.google.common.collect.Lists;

import java.util.List;

/**
 * <pre>
 * 还款交易上下文
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/2
 */
public class ClsRepayContext<Q extends ReqInfo, P extends RespInfo> extends ClsTxnContext<ReqInfo, RespInfo> {

    /**
     * 父订单
     */
    private ClsOrder parentOrder;
    /**
     * 还款账单信息
     */
    private List<ClsStmt> repayStmts = Lists.newArrayList();
    /**
     * 还款订单信息
     */
    private List<RepayClsLoanInfo> repayLoanInfos = Lists.newArrayList();
    /**
     * 还款申请信息
     */
    private List<RepayInfo> repayInfos = Lists.newArrayList();
    /**
     * 还款入账信息
     */
    private List<IncomeInfo> incomeInfos = Lists.newArrayList();
    /**
     * 入账订单信息
     */
    private List<RepayClsLoanInfo> incomeLoanInfos = Lists.newArrayList();
    /**
     * 入账订单流水信息
     */
    private List<ClsOrder> incomeOrders = Lists.newArrayList();
    /**
     * 入账账单信息
     */
    private List<ClsStmt> incomeStmts = Lists.newArrayList();

    @SuppressWarnings("unchecked")
    @Override
    public Q getReqInfo() {
        return (Q) super.getReqInfo();
    }

    @SuppressWarnings("unchecked")
    @Override
    public P getRespInfo() {
        return (P) super.getRespInfo();
    }

    public List<IncomeInfo> getIncomeInfos() {
        return incomeInfos;
    }

    public void setIncomeInfos(List<IncomeInfo> incomeInfos) {
        this.incomeInfos = incomeInfos;
    }

    public List<RepayClsLoanInfo> getIncomeLoanInfos() {
        return incomeLoanInfos;
    }

    public void setIncomeLoanInfos(List<RepayClsLoanInfo> incomeLoanInfos) {
        this.incomeLoanInfos = incomeLoanInfos;
    }

    public List<ClsOrder> getIncomeOrders() {
        return incomeOrders;
    }

    public void setIncomeOrders(List<ClsOrder> incomeOrders) {
        this.incomeOrders = incomeOrders;
    }

    public List<RepayInfo> getRepayInfos() {
        return repayInfos;
    }

    public void setRepayInfos(List<RepayInfo> repayInfos) {
        this.repayInfos = repayInfos;
    }

    public List<ClsStmt> getRepayStmts() {
        return repayStmts;
    }

    public void setRepayStmts(List<ClsStmt> repayStmts) {
        this.repayStmts = repayStmts;
    }

    public List<RepayClsLoanInfo> getRepayLoanInfos() {
        return repayLoanInfos;
    }

    public void setRepayLoanInfos(List<RepayClsLoanInfo> repayLoanInfos) {
        this.repayLoanInfos = repayLoanInfos;
    }

    public ClsOrder getParentOrder() {
        return parentOrder;
    }

    public void setParentOrder(ClsOrder parentOrder) {
        this.parentOrder = parentOrder;
    }

    public List<ClsStmt> getIncomeStmts() {
        return incomeStmts;
    }

    public void setIncomeStmts(List<ClsStmt> incomeStmts) {
        this.incomeStmts = incomeStmts;
    }
}

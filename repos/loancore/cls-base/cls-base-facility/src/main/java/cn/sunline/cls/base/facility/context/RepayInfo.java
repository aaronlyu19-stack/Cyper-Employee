package cn.sunline.cls.base.facility.context;

import cn.sunline.cls.infrastructure.shared.model.ClsStmt;

import java.util.List;

/**
 * 还款订单信息
 * @author wangtaotao
 */
public class RepayInfo {
    /**
     * 还款订单
     */
    private ClsStmt repayClsStmt;
    /**
     * 还款分期
     */
    private List<RepayClsLoanInfo> repayClsLoanInfos;

    public ClsStmt getRepayClsStmt() {
        return repayClsStmt;
    }

    public void setRepayClsStmt(ClsStmt repayClsStmt) {
        this.repayClsStmt = repayClsStmt;
    }

    public List<RepayClsLoanInfo> getRepayClsLoanInfos() {
        return repayClsLoanInfos;
    }

    public void setRepayClsLoanInfos(List<RepayClsLoanInfo> repayClsLoanInfos) {
        this.repayClsLoanInfos = repayClsLoanInfos;
    }
}
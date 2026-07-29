package cn.sunline.cls.base.facility.context;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermExt;
import com.google.common.collect.Lists;

import java.util.List;

/**
 * 还款订单信息
 * @author wangtaotao
 */
public class RepayClsLoanInfo {
    /**
     * 还款订单
     */
    private ClsLoan repayClsLoan;
    /**
     * 还款分期
     */
    private List<ClsTerm> repayClsTerms;
    /**
     * 还款分期扩展表
     */
    private List<ClsTermExt> repayClsTermExts = Lists.newArrayList();

    public ClsLoan getRepayClsLoan() {
        return repayClsLoan;
    }

    public void setRepayClsLoan(ClsLoan repayClsLoan) {
        this.repayClsLoan = repayClsLoan;
    }

    public List<ClsTerm> getRepayClsTerms() {
        return repayClsTerms;
    }

    public void setRepayClsTerms(List<ClsTerm> repayClsTerms) {
        this.repayClsTerms = repayClsTerms;
    }

    public List<ClsTermExt> getRepayClsTermExts() {
        return repayClsTermExts;
    }

    public void setRepayClsTermExts(List<ClsTermExt> repayClsTermExts) {
        this.repayClsTermExts = repayClsTermExts;
    }
}
package cn.sunline.cls.own.batch.loanarch;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.LoanArchData;

import java.util.List;

/**
 * <pre>
 * 结清订单分期计划归档相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/18
 */
public interface ClsLoanArchService {

    /**
     * 归档订单
     *
     * @param loanArchData
     */
    void archLoan(LoanArchData loanArchData);
    /**
     * 归档分期
     *
     * @param loanArchData
     */
    void archTerm(LoanArchData loanArchData);

    /**
     * 回滚订单归档分期
     *
     * @param loan
     */
    void archTermRevert(ClsLoan loan);
}

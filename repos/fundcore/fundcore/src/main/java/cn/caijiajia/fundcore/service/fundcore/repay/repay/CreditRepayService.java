package cn.caijiajia.fundcore.service.fundcore.repay.repay;

import cn.caijiajia.fundcore.bo.common.CreditRepayBo;
import cn.caijiajia.fundcore.bo.common.CreditRepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.OfflineRepay;
import cn.caijiajia.fundcore.bo.fundcorebo.OfflineRepayBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayBo;
import cn.caijiajia.fundcore.domain.LoanIncomeInfoLog;

import java.util.List;

public interface CreditRepayService {
    /**
     * 是否支持对应的资方
     *
     * @param bank 资方
     * @return true：支持资方；false：不支持资方
     */
    boolean supportBank(String bank);

    /**
     * 还款
     *
     * @param creditRepayBo 还款请求参数
     * @return 还款结果
     */
    CreditRepayResult repayCredit(RepayBo repayBo, CreditRepayBo creditRepayBo);


    /**
     * 线下还款
     *
     * @param
     * @return 还款结果
     */
    CreditRepayResult repayCredit(List<LoanIncomeInfoLog> loanIncomeInfoLog, CreditRepayBo creditRepayBo, OfflineRepayBo offlineRepayBo);

    /**
     * 还款结果查询
     *
     * @param creditRepayBo 还款查询参数
     * @return 还款结果
     */
    CreditRepayResult queryCreditRepay(CreditRepayBo creditRepayBo);


    /**
     * 线下放款创建process
     *
     * @param offlineRepays 线下还款请求参数
     */
    void runOfflineRepay(List<OfflineRepay> offlineRepays);
}

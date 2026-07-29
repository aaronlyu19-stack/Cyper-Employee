package cn.caijiajia.fundcore.service.fundcore.jointloan;


import cn.caijiajia.bizflow.common.api.ProcessContext;

/**
 * 联合贷交易个性化流程
 *
 * @author huchen
 * @date 2025/07/28
 */

public interface IJointLoanTradePersonalService {

    /**
     * 联合贷放款成功后个性化流程
     */
    void doJointLoanLendAfter(ProcessContext processContext);

    /**
     * 联合贷还款成功后个性化流程
     */
    void doJointLoanRepaySuccessAfter(ProcessContext processContext);

    /**
     * 获取资方
     * @return
     */
    String getBank();
}

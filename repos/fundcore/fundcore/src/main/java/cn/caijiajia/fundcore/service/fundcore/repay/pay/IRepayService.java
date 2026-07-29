package cn.caijiajia.fundcore.service.fundcore.repay.pay;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.req.RepayListsReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.bankgateway.common.resp.RepayResp;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.fundcorebo.*;
import com.alibaba.fastjson.JSONObject;

/**
 * 还款接口
 *
 * @Author wangjingyuan
 * @Date 2019-06-04 16:48
 * @Version 1.0
 **/
public interface IRepayService {

    /**
     * 还款业务逻辑
     *
     * @param repayReq
     * @return
     */
    RepayResp repay(RepayReq repayReq);


    RepayResp repayLists(RepayListsReq repayListsReq);

    /**
     * 还款申请
     *
     * @param repayTransBo
     * @return
     */
    RepayResult repayApply(RepayTransBo repayTransBo);
    
    /**
     * 还款数据推送资方
     *
     * @param repayTransBo
     * @return
     */
    RepaySyncResult repaySync(RepayTransBo repayTransBo);

    /**
     * 还款通知
     *
     * @param repayTransBo
     * @return
     */
    RepayResult repayNotify(RepayTransBo repayTransBo);

    /**
     * 还款状态查询
     *
     * @param repayTransBo
     * @return
     */
    RepayResult repayQuery(RepayTransBo repayTransBo);

    /**
     * 还款分账明细
     *
     * @param commonRepayTrialReq
     * @return
     */
    CommonRepayTrialResp getPaymentQuery(CommonRepayTrialReq commonRepayTrialReq);

    /**
     * 确认还款划扣  部分资金方，发起还款申请之后，还需要再次发起划扣才能完成还款
     *
     * @param repayTransBo
     * @return
     */
    RepayResult confirmRepayDeduction(RepayTransBo repayTransBo);

    /**
     * 体系化取数（通过策略）
     *
     * @param repayTransBo 还款流程bo
     * @return 取数结果
     */
    JSONObject obtainDataByStrategy(RepayTransBo repayTransBo);

    /**
     *  还款确认流程，用户还款申请后需要再调用确认接口的资方
     * @param repayTransBo
     * @return
     */
    RepayConfirmResult repayConfirm(RepayTransBo repayTransBo);

    /**
     *  贷后数据通知
     * @param repayTransBo
     * @return
     */
    CompensatoryNotifyResult compensatoryNotify(RepayTransBo repayTransBo);

    /**
     *  判断是否已经结清
     * @param repayTransBo
     * @return boolean
     */
    boolean alreadyPayOffNotInvokeFund(RepayTransBo repayTransBo);


    RepayResult jointLoanFundIncomeApply(RepayTransBo repayTransBo);

    RepayResult jointLoanFundIncomeQuery(RepayTransBo repayTransBo);
}

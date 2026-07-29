package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.assetbank.FundInComeNotifyService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 入账前同步记录到资方
 * @author: wqw
 * @date: 2025/12/22 11:11
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170141)
public class RepayApplyBizFlowPH170141ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private FundInComeNotifyService fundInComeNotifyService;


    @Override
    public void init() {

    }

    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170141;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            fundInComeNotifyService.synFundRecordBeforeIncome(repayContext.getBo());
        } catch (Exception e) {
            log.warn("入账前同步记录到资方异常:{}",e.getMessage());
            throw e;
        }
        return createSuccessProcessResult();
    }
}

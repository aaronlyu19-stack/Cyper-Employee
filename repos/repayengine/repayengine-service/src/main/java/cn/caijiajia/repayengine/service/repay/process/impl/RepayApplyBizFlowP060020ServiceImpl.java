package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.req.repay.LockPlanReq;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @desc：TODO
 * @date：2019-08-02 15:35
 * @author：lujie
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP060020ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private LoanClient loanClient;
    @Autowired
    private IRepayDataService repayDataService;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P060020;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        //锁订单前先分配锁订单流水号
        repayContext.getBo().setRepayLockSerial(repayContext.getBo().getRepayApplyNo());
        try {
            loanClient.tryRepayPlans(LockPlanReq.builder()
                    .uid(repayContext.getUid())
                    .lockSerial(repayContext.getBo().getRepayLockSerial())
                    .lockAmount(repayContext.getBo().getRepayAmount())
                    //TODO 待计算
                    .deductType(repayContext.getBo().getRepayWay().name())
                    .build());
            repayDataService.updateForProcessing(repayContext.getBo().getRepayApplyNo());
        } catch (CjjClientException | CjjServerException ce) {
            repayContext.setMessage(ce.getMessage());
            return createPausedProcessResult(repayContext.getMessage());
        }
        return createSuccessProcessResult();
    }
}

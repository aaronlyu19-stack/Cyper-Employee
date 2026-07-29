package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.req.repay.RepaymentTrialReq;
import cn.caijiajia.feecalculator.common.resp.repay.RepaymentTrialResp;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.client.feign.FeecalculatorClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayTrialContext;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.RepayTrialTool;
import cn.caijiajia.repayengine.service.repaytrial.service.RepayFeeCalculatorTrialService;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.REUtils;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;


/**
 * 算费判断是提前结清后，在调用资金配置中心提前结清试算
 * 因目前试算串流程功能已下沉到 feecalculator V2进行实现，该 process 可以下线
 */
@Slf4j
@Builder
@Getter
@Setter
@Deprecated
public class RepayTrialBizFlowP010041ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Autowired
    private FeecalculatorClient feecalculatorClient;

    @Autowired
    private RepayFeeCalculatorTrialService repayFeeCalculatorTrialService;

    @Autowired
    private RepayTrialTool repayTrialTool;

    @Autowired
    private ConfigFunctions config;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_TRIAL_PROCESS_NODE_P010041;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayTrialContext repayContext) {

        try {
            RepayTrialBo repayTrialBo = repayContext.getBo();
            repayTrialByBg(repayTrialBo);
            RepaymentTrialResp repaymentTrialResp = fcRepayTrialForAmountDetail(repayTrialBo);
            RepayTrialResp repayTrialResp = repayTrialTool.buildRepayTrialResp(repayTrialBo, repaymentTrialResp);
            repayContext.setResp(repayTrialResp);
        } catch (HttpClientException e) {
            return createErrorProcessResult(REUtils.getErrorMsg(e.getMessage()));
        } catch (Exception e) {
            RE_LOG.warn(e, "P010041试算发生异常");
            return createErrorProcessResult(REUtils.getErrorMsg(e.getMessage()));
        }
        return createSuccessProcessResult();
    }

    /**
     * 需要调用bg试算的资方
     */
    private void repayTrialByBg(RepayTrialBo repayTrialBo) {
        List<StageOrderWrapper> stageOrderWrapperList = repayFeeCalculatorTrialService.getStageOrderWrapperIsEarlySettle(repayTrialBo);
        stageOrderWrapperList.forEach(stageOrderWrapper -> {
            if (BooleanUtils.isTrue(stageOrderWrapper.getIsEarlySettle())
                    && !stageOrderWrapper.getPrincipalAndFeePayOff()
                    && config.bgRepayTrial(stageOrderWrapper.getBank())) {
                Integer repayTotalAmount = bankGateWayClient.repayTrial(stageOrderWrapper);
                stageOrderWrapper.setBankEarlySettleTotalAmount(repayTotalAmount);
            }
        });
    }

    /**
     * 调用feecalculator-还款试算-判断金额
     */
    RepaymentTrialResp fcRepayTrialForAmountDetail(RepayTrialBo repayTrialBo) {
        RepaymentTrialReq repaymentTrialReq = repayTrialTool.buildRepaymentTrialReq(repayTrialBo);
        return repayFeeCalculatorTrialService.repayAllocateTrial(repayTrialBo,repaymentTrialReq);
    }

}

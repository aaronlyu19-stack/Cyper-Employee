package cn.caijiajia.repayengine.service.repay.repaytrialformer.impl;

import cn.caijiajia.feecalculator.common.req.repay.RepaymentTrialReq;
import cn.caijiajia.feecalculator.common.resp.repay.RepaymentTrialResp;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayTrialContext;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.REUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 调用bg重资产还款试算处理类
 * 仅需要调用资方试算的处理类
 */

@Slf4j
@Service
public class BgRepayTrialForHeavyAssetTemplate extends RepayTrialTemplate {


    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Autowired
    private ConfigFunctions config;

    /**
     * 需要调用bg试算的资方
     */
    private void repayTrialByBg(List<StageOrderWrapper> stageOrderWrapperList) {

        stageOrderWrapperList.forEach(stageOrderWrapper -> {
            if(config.bgRepayTrial(stageOrderWrapper.getBank()) && !stageOrderWrapper.getPrincipalAndFeePayOff()){
                try{
                    Integer repayTotalAmount = bankGateWayClient.repayTrial(stageOrderWrapper);
                    stageOrderWrapper.setBankEarlySettleTotalAmount(repayTotalAmount);
                }catch (Exception e){
                    throw REExceptionUtils.newClientException(ErrorCode.REPAY_SUBMIT_ERROR, REUtils.getErrorMsg(e.getMessage()));
                }
            }
        });
    }

    @Override
    public RepayTrialResp doRepayTrial(RepayTrialContext repayTrialContext) {
        RepayTrialBo repayTrialBo = repayTrialContext.getBo();
        repayTrialByBg(repayTrialBo.getStageOrderWrapperList());
        RepaymentTrialReq repaymentTrialReq= buildRepaymentTrialReq(repayTrialBo);
        RepaymentTrialResp repaymentTrialResp = repayAllocateTrial(repayTrialBo,repaymentTrialReq);
        return buildRepayTrialResp(repayTrialBo, repaymentTrialResp);
    }
}

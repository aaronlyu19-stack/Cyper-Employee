package cn.caijiajia.fundcore.service.pipeline.lend.cqrcb;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 重庆农商行-借款前检查
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_BEFORE_PERSONALIZATION)
public class FundStandardOutCqrcbLendCheckProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        String bank = lendTransBo.getBank();

        CreditApplyResult rsp = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.LIMIT_QUERY,
                JSONObject.toJSONString(lendTransBo), CreditApplyResult.class);
        if ((rsp != null && StatusEnum.SUCCESS.name().equals(rsp.getStatus().name())
                && rsp.getAvailLimitAmt() < lendTransBo.getLendForm().getAmount())) {
            context.addFact(DecisionInputConstant.FUNDSTANDARD_LEND_PERSONALIZED_STATUS, StatusEnum.FAIL);
            context.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.FAIL);
            QuotaHandleResult result = QuotaHandleResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg("可用额度不足")
                    .retCode(rsp.getRetCode())
                    .build();
            lendTransBo.getLendProcess().setLendResult(result);
        } else {
            context.addFact(DecisionInputConstant.FUNDSTANDARD_LEND_PERSONALIZED_STATUS, StatusEnum.SUCCESS);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
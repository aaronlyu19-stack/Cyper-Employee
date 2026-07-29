package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 还款入账查询-资方
 */
@Slf4j
@Service
public class RepayChargeQueryProcess extends AutoNameProcess<RepayTransBo> {
    @Autowired
    private Configs configs;
    @Autowired
    private BfFlowService bfFlowService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> context, RepayTransBo repayTransBo) {
        RepayResult result = null;
        try {
            if (repayTransBo.getDataJson() == null) {
                repayTransBo.setDataJson(new JSONObject());
            }
            result = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_CHARGE_QUERY, JSONObject.toJSONString(repayTransBo), RepayResult.class);
            if (result.getStatus() == StatusEnum.NOT_EXIST) {
                final boolean isOverTimeLimit = bfFlowService.checkCurrentProcessExecuteTime(context.getBizSerial(), getName(), context.getFacts(), null);
                if (isOverTimeLimit) {
                    result.setStatus(StatusEnum.FAIL);
                    result.setRetMsg("还款信息不存在");
                }
                repayTransBo.setRepayResult(result);
            }
            // 根据结果设置fact
            if (result.getStatus() == StatusEnum.SUCCESS || result.getStatus() == StatusEnum.FAIL) {
                repayTransBo.setRepayResult(result);
                Optional.ofNullable(result.getRetMsg()).ifPresent(retMsg -> repayTransBo.getRepayResult().setRetMsg(retMsg));
                context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, result.getStatus());
                return createSuccessProcessResult();
            }
            context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.PROCESS);
            return createPausedProcessResult("No repayment result was found");
        } catch (Exception e) {
            log.warn("还款入账结果查询异常", e);
            context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.PROCESS);
            return createPausedProcessResult("Failed to check repayment result");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}

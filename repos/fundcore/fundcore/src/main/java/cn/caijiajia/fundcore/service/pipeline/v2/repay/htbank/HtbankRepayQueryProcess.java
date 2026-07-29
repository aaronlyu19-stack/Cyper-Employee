package cn.caijiajia.fundcore.service.pipeline.v2.repay.htbank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
public class HtbankRepayQueryProcess extends AutoNameProcess<RepayTransBo> {
    @Autowired
    private Configs configs;
    @Autowired
    private IRepayService repayService;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private RedisSerivce redisSerivce;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> context, RepayTransBo repayTransBo) {

        if (CollectionUtils.isEmpty(configs.getNoNeedPaused())
                || !configs.getNoNeedPaused().contains(repayTransBo.getBank())) {
            //减轻资方系统压力，给他们一点反应时间，先等待
            if (StringUtils.isNotBlank(redisSerivce.get(repayTransBo.getRepayPausedRedisKey()))) {
                return createPausedProcessResult("Please wait a moment and repay check again");
            }
        }

        try {
            RepayResult result = repayService.repayQuery(repayTransBo);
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
                if (result.getRetMsg().contains("还款金额不能为零")) {
                    context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.SUCCESS);
                } else {
                    context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, result.getStatus());
                }
                result.setPlanNos(repayTransBo.getStageNoList());
                repayTransBo.setRepayResult(result);
                Optional.ofNullable(result.getRetMsg()).ifPresent(retMsg -> repayTransBo.getRepayResult().setRetMsg(retMsg));
                return createSuccessProcessResult();
            }
            if (stagePlanService.isStagePlanFundPayOff(repayTransBo.getOrderNo(), repayTransBo.getStageNoList())) {
                context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.SUCCESS);
                return createSuccessProcessResult();
            }
            context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.PROCESS);
            return createPausedProcessResult("No repayment result was found");
        } catch (Exception e) {
            log.warn("还款结果查询异常", e);
            context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.PROCESS);
            return createPausedProcessResult("Failed to check repayment result");
        }
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}

package cn.caijiajia.fundcore.service.pipeline.limit;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.limit.FundLimitRateService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_LIMITING)
public class LendAndCreditLimitRateProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private FundLimitRateService fundLimitRateService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        if (fundLimitRateService.ifLimit(lendTransBo.getBank(), lendTransBo.getBizSupport())) {
            return createPausedProcessResult(lendTransBo.getBank() + "资方限流，稍后执行");
        }
        return next();

    }
}

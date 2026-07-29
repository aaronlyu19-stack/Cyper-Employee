package cn.caijiajia.fundcore.service.pipeline.register;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;


@Slf4j
@Component
public class UserRegisterCheckProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private CreditPortraitService creditPortraitService;

    @Autowired
    private DistributedLock distributedLock;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            distributedLock.lock("credit_portrait:" + lendTransBo.getLendForm().getUid());
            switch (creditPortraitService.queryCreditPortraitStatusByUid(lendTransBo.getLendForm().getUid())) {
                case SUCCESS:
                    context.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.SUCCESS);
                    break;
                case UNCREATED:
                    creditPortraitService.creditPortrait(lendTransBo);
                    context.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.NOT_EXIST);
                    break;
                case FAIL:
                    QuotaHandleResult result = QuotaHandleResult.builder().status(StatusEnum.FAIL)
                            .retMsg("用户注册失败")
                            .build();
                    Optional.ofNullable(lendTransBo.getLendProcess()).ifPresent(lendProcessParam -> lendProcessParam.setLendResult(result));
                    context.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.FAIL);
                    break;
                default:
                    context.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.PROCESS);
                    return createPausedProcessResult("等待注册结果");
            }
            return createSuccessProcessResult();
        } finally {
            distributedLock.unlock("credit_portrait:" + lendTransBo.getLendForm().getUid());
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}

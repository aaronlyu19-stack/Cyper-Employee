package cn.caijiajia.fundcore.service.pipeline.register;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.CreditPortraitStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.fundcore.register.CommonUserRegisterService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
public class UserRegisterQueryProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private CommonUserRegisterService commonUserRegisterService;

    @Autowired
    private Configs configs;

    @Autowired
    private BfFlowService bfFlowService;

    @Autowired
    private CreditPortraitService creditPortraitService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            if (StatusEnum.FAIL == context.getFacts().get(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT) ||
                    StatusEnum.SUCCESS == context.getFacts().get(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT)) {
                creditPortraitService.updatePortrait(context.getFacts().get(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT).toString(), lendTransBo, null);
                return createSuccessProcessResult();
            }
            UserRegisterResult result = commonUserRegisterService.userRegisterQuery(lendTransBo);
            return Optional.ofNullable(result).map(registerResult -> handleResult(result, context, lendTransBo))
                    .orElseGet(() -> createPausedProcessResult("注册查询fundgw返回为null"));
        } catch (Exception e) {
            log.warn("用户注册查询异常，lendTransBo={}", JSONObject.toJSONString(lendTransBo), e);
        }
        return createPausedProcessResult("未查询到注册结果");
    }

    private ProcessResult handleResult(UserRegisterResult result, ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        lendTransBo.getLendProcess().setUserRegisterResult(result);
        switch (result.getStatus()){
            case SUCCESS:
                context.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.SUCCESS);
                creditPortraitService.updatePortrait(CreditPortraitStatusEnum.SUCCESS.toString(), lendTransBo, null);
                return createSuccessProcessResult();
            case FAIL:
                context.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.FAIL);
                creditPortraitService.updatePortrait(CreditPortraitStatusEnum.FAIL.toString(), lendTransBo, null);
                lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                        .status(StatusEnum.FAIL)
                        .retMsg(Optional.ofNullable(result.getRetMsg()).orElse("用户注册失败"))
                        .build());
                return createSuccessProcessResult();
            case NOT_EXIST:
                if (bfFlowService.checkCurrentProcessExecuteTime(context.getBizSerial(), getName(), context.getFacts(), null)) {
                    context.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.FAIL);
                    creditPortraitService.updatePortrait(CreditPortraitStatusEnum.FAIL.toString(), lendTransBo, false);
                    lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                            .status(StatusEnum.FAIL)
                            .retMsg(Optional.ofNullable(result.getRetMsg()).orElse("用户注册不存在"))
                            .build());
                    return createSuccessProcessResult();
                }
            default:
                context.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.PROCESS);
                return createPausedProcessResult(Optional.ofNullable(result.getRetMsg()).orElse("用户注册结果未明"));
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}

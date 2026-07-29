package cn.caijiajia.fundcore.service.pipeline.register;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.fundcore.register.CommonUserRegisterService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
public class UserRegisterV2Process extends AutoNameProcess<LendTransBo> {

    @Autowired
    private CommonUserRegisterService commonUserRegisterService;

    @Autowired
    private SequenceUtil sequenceUtil;

    @Autowired
    private OperatorDataBaseFactory operatorDataBaseFactory;

    /**
     * 用户注册
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        String registerNo = sequenceUtil.getSeqNo(lendTransBo.getBank(), BizSupportEnum.REGISTER);
        if (lendTransBo.getLendProcess() != null) {
            lendTransBo.getLendProcess().setRegisterNo(registerNo);
        } else {
            lendTransBo.setLendProcess(LendProcessParam.builder().registerNo(registerNo).build());
        }
        try {
            UserRegisterResult userRegisterResult = commonUserRegisterService.userRegister(lendTransBo);
            if (userRegisterResult == null || StatusEnum.PROCESS == userRegisterResult.getStatus())
                return createPausedProcessResult("用户注册失败");
            handleRegisterResult(userRegisterResult, context, lendTransBo);
            operatorDataBaseFactory.findConcreteService(lendTransBo.getBank()).doHandleSpecificResult(context, userRegisterResult, TransCodeEnum.USER_REGISTER);
        } catch (Exception e) {
            log.warn("用户注册异常，lendTransBo={}，detail={}", lendTransBo, e);
            return createPausedProcessResult("用户注册异常");
        }
        return createSuccessProcessResult();
    }

    private void handleRegisterResult(UserRegisterResult userRegisterResult, ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        if (StatusEnum.FAIL == userRegisterResult.getStatus()) {
            context.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.FAIL);
            lendTransBo.getLendProcess().setCreditResult(CreditApplyResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg(Optional.ofNullable(userRegisterResult.getRetMsg()).orElse("用户注册失败"))
                    .build());
        } else if (StatusEnum.SUCCESS == userRegisterResult.getStatus()) {
            //将返回的code值存入
            lendTransBo.setCode(userRegisterResult.getCode());
            context.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.SUCCESS);
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}

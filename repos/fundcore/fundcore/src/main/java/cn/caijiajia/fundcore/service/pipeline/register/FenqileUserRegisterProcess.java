package cn.caijiajia.fundcore.service.pipeline.register;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.fundcore.register.CommonUserRegisterService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class FenqileUserRegisterProcess extends AutoNameProcess<LendTransBo> {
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
        try {
            UserRegisterResult userRegisterResult = commonUserRegisterService.userRegister(lendTransBo);
            if (userRegisterResult == null){
                return createPausedProcessResult("用户注册返回null");
            }
            if (StatusEnum.FAIL == userRegisterResult.getStatus()) {
                //转上传人脸照片
                context.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.FAIL);
            } else if (StatusEnum.SUCCESS == userRegisterResult.getStatus()) {
                //将返回的code值存入，下一步获取openId
                lendTransBo.setCode(userRegisterResult.getCode());
                context.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.SUCCESS);
            } else {
                context.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.PROCESS);
                return createPausedProcessResult("用户注册失败");
            }
        } catch (Exception e) {
            log.warn("用户注册异常，lendTransBo={}，detail={}", lendTransBo, e);
            return createPausedProcessResult("用户注册失败");
        }
        return createSuccessProcessResult();
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}

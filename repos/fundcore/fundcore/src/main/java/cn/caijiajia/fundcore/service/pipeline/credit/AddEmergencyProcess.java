package cn.caijiajia.fundcore.service.pipeline.credit;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.UserIdentifyCheckResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.credit.IdentifyCheckService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;


@Slf4j
@Component
public class AddEmergencyProcess  extends AutoNameProcess<LendTransBo> {
    @Autowired
    private IdentifyCheckService service;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        //从上下文取出用户核身结果
        UserIdentifyCheckResult result = lendTransBo.getLendProcess().getIdentifyCheckResult();
        log.info("用户核身输入项:{}",result.getVerifyRes());
        Boolean isVerify = false;
        for (JSONObject jsonObject:result.getVerifyRes()){
            if ("contact_verify".equals(jsonObject.get("item"))){
                isVerify = (Boolean)jsonObject.get("is_verify");
                log.info("添加紧急联系人:{}",isVerify);
            }
        }
        try {
            context.addFact(DecisionInputConstant.USER_IDENTIFY_CHECK, StatusEnum.SUCCESS);
            if (isVerify){
                UserIdentifyCheckResult checkResult = service.addEmergencyContact(lendTransBo);
                log.info("addemergency result:{}",JSONObject.toJSONString(checkResult));
                if (checkResult == null || checkResult.getStatus() == StatusEnum.PROCESS){
                    return createPausedProcessResult("添加紧急联系人失败");
                }else if (checkResult.getStatus() == StatusEnum.FAIL){
                    lendTransBo.getLendProcess().setCreditResult(CreditApplyResult.builder().status(StatusEnum.FAIL)
                            .retMsg(Optional.ofNullable(checkResult.getRetMsg()).orElse("授信失败"))
                            .retCode(Optional.ofNullable(checkResult.getRetCode()).orElse(null))
                            .reason(Optional.ofNullable(checkResult.getRetMsg()).orElse(null)).build());
                    context.addFact(DecisionInputConstant.USER_IDENTIFY_CHECK, StatusEnum.FAIL);
                }
            }
        }catch (Exception e){
            log.warn("添加紧急联系人异常",e);
            return createPausedProcessResult("添加紧急联系人异常");
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}

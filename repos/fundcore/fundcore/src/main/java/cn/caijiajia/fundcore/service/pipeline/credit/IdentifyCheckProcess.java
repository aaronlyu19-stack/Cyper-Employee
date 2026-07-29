package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.UserIdentifyCheckResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 用户核身查询
 */
@Slf4j
@Component
public class IdentifyCheckProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        // 用户ID
        String uid = lendForm.getUid();
        //获取用户openId
        String openId = lendTransBo.getLendProcess().getOpenId();
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.OPEN_ID, openId);
        dataJson.put(GwParamKeyConstant.UID, uid);

        try {
            UserIdentifyCheckResult result = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.USER_REGISTER_CHECK,
                    JSONObject.toJSONString(dataJson), UserIdentifyCheckResult.class);
            log.info("用户核身返回报文:{}", JSONObject.toJSONString(result));
            //将用户核审结果传入上下文
            if (result != null && StatusEnum.FAIL == result.getStatus()) {
                context.addFact(DecisionInputConstant.USER_IDENTIFY_CHECK, StatusEnum.FAIL);
                lendTransBo.getLendProcess().setIdentifyCheckResult(UserIdentifyCheckResult.builder()
                        .status(StatusEnum.FAIL)
                        .retMsg(Optional.ofNullable(result.getRetMsg()).orElse("用户核身失败"))
                        .verifyRes(result.getVerifyRes())
                        .build());
            } else if (result != null && StatusEnum.SUCCESS == result.getStatus()) {
                boolean checkResult = result.getCheckIdentity();
                context.addFact(DecisionInputConstant.USER_IDENTIFY_CHECK,
                        checkResult ? StatusEnum.SUCCESS : StatusEnum.FAIL);
            } else {
                return createPausedProcessResult("用户核身异常");
            }
        } catch (Exception e) {
            log.warn(String.format("用户%s的核身异常", uid), e);
            return createPausedProcessResult("用户核身异常");
        }
//        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}

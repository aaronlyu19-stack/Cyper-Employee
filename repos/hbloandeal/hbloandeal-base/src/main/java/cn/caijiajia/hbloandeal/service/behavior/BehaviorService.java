package cn.caijiajia.hbloandeal.service.behavior;

import cn.caijiajia.cardengine.common.constant.SignCardResultCode;
import cn.caijiajia.cardengine.common.resp.PreBindDebitCardResp;
import cn.caijiajia.cardengine.common.resp.ResumeBindDebitCardResp;
import cn.caijiajia.clientface.api.UserBehaviorService;
import cn.caijiajia.clientface.api.bo.UserBehaviorBo;
import cn.caijiajia.clientface.api.constants.BehaviorResultEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorProcessEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorSceneEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorStepEnum;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.constant.signcard.VCodeSceneCode;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendInput;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeVerifyInput;
import cn.caijiajia.hbloandeal.lend.req.VcodeVerifyReq;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author luzhenyu
 * @date 2020/06/28
 */
@Slf4j
@Service
public class BehaviorService {

    private static final String SEND_CONTRACT_VCODE = "SEND_CONTRACT_VCODE";
    private static final String VERIFY_CONTRACT_VCODE = "VERIFY_CONTRACT_VCODE";

    @Autowired
    private UserBehaviorService userBehaviorService;

    public void saveContractBehavior(VcodeVerifyReq vcodeVerifyReq, ResumeBindDebitCardResp resp) {
        try {
            String behaviorResult = BehaviorResultEnum.SUCCESS.name();
            if (SignCardResultCode.isFailed(resp.getStatus())) {
                behaviorResult = BehaviorResultEnum.FAIL.name();
            }
            if (VCodeSceneCode.LEND.name().equals(vcodeVerifyReq.getScene())) {
                Map<String, Object> userBehavior = Maps.newHashMap();
                userBehavior.put("type", VERIFY_CONTRACT_VCODE);
                UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                        .scene(UserBehaviorSceneEnum.LEND.name())
                        .process(UserBehaviorProcessEnum.LEND_CONFIRM.name())
                        .step(UserBehaviorStepEnum.CONTRACT_VCODE.name())
                        .userBehavior(JSON.toJSONString(userBehavior))
                        .behaviorResult(behaviorResult)
                        .resultDescribe(resp.getMessage())
                        .build();
                userBehaviorService.saveBehavior(userBehaviorBo);
            } else if (VCodeSceneCode.BIND_DEBIT_CARD.name().equals(vcodeVerifyReq.getScene())
                    || VCodeSceneCode.SIGN_DEBIT_CARD.name().equals(vcodeVerifyReq.getScene())) {
                Map<String, Object> userBehavior = Maps.newHashMap();
                userBehavior.put("type", VERIFY_CONTRACT_VCODE);
                UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                        .scene(UserBehaviorSceneEnum.LEND.name())
                        .process(UserBehaviorProcessEnum.BIND_CARD.name())
                        .step(UserBehaviorStepEnum.CONTRACT_VCODE.name())
                        .resultDescribe(resp.getMessage())
                        .userBehavior(JSON.toJSONString(userBehavior))
                        .behaviorResult(BehaviorResultEnum.FAIL.name())
                        .build();
                userBehaviorService.saveBehavior(userBehaviorBo);
            }
        } catch (Exception e) {
            log.warn("「saveContractBehavior」保存埋点异常：{}", ParameterThreadLocal.getRequestId(), e);
        }
    }

    public void saveContractBehavior(VCodeSendInput input, PreBindDebitCardResp resp) {
        try {
            UserBehaviorBo userBehaviorBo;
            if (VCodeSceneCode.LEND.equals(input.getScene())) {
                Map<String, Object> userBehavior = Maps.newHashMap();
                userBehavior.put("cardNo", input.getCardNo());
                userBehavior.put("scene", UserBehaviorSceneEnum.LEND.name());
                userBehavior.put("type", SEND_CONTRACT_VCODE);
                userBehaviorBo = UserBehaviorBo.builder()
                        .scene(UserBehaviorSceneEnum.LEND.name())
                        .process(UserBehaviorProcessEnum.LEND_CONFIRM.name())
                        .step(UserBehaviorStepEnum.CONTRACT_VCODE.name())
                        .resultDescribe(resp.getMessage())
                        .userBehavior(JSON.toJSONString(userBehavior))
                        .behaviorResult(BehaviorResultEnum.FAIL.name())
                        .build();
                userBehaviorService.saveBehavior(userBehaviorBo);
            } else if (VCodeSceneCode.BIND_DEBIT_CARD.equals(input.getScene()) || VCodeSceneCode.SIGN_DEBIT_CARD.equals(input.getScene())) {
                Map<String, Object> userBehavior = Maps.newHashMap();
                userBehavior.put("type", SEND_CONTRACT_VCODE);
                userBehavior.put("cardNo", input.getCardNo());
                userBehavior.put("scene", UserBehaviorSceneEnum.LEND.name());

                userBehaviorBo = UserBehaviorBo.builder()
                        .scene(UserBehaviorSceneEnum.LEND.name())
                        .process(UserBehaviorProcessEnum.BIND_CARD.name())
                        .step(UserBehaviorStepEnum.DEBIT_CARD_COMMIT.name())
                        .resultDescribe(resp.getMessage())
                        .userBehavior(JSON.toJSONString(userBehavior))
                        .behaviorResult(BehaviorResultEnum.FAIL.name())
                        .build();
                userBehaviorService.saveBehavior(userBehaviorBo);
            }
        } catch (Exception e) {
            log.warn("「saveContractBehavior」保存埋点异常：{}", ParameterThreadLocal.getRequestId(), e);
        }
    }

    public void verifyCardPoint(VCodeVerifyInput vCodeVerifyInput, ResumeBindDebitCardResp resp) {
        UserBehaviorBo userBehaviorBo = new UserBehaviorBo();
        userBehaviorBo.setProcess(vCodeVerifyInput.getCardPointProcess());
        userBehaviorBo.setScene(vCodeVerifyInput.getCardPointScene());
        userBehaviorBo.setStep(vCodeVerifyInput.getCardPointStep());
        userBehaviorBo.setSupplier(vCodeVerifyInput.getCardPointSupplier());
        userBehaviorBo.setStepDetail(vCodeVerifyInput.getCardPointStepDetail());
        userBehaviorBo.setResultDescribe(JSON.toJSONString(resp));
        userBehaviorBo.setBehaviorResult(resp.getStatus().name());
        userBehaviorService.saveBehavior(userBehaviorBo);
    }
}

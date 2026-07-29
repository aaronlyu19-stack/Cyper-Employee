package cn.caijiajia.hbloandeal.card.service;

import cn.caijiajia.cardengine.common.resp.PreBindDebitCardResp;
import cn.caijiajia.clientface.api.UserBehaviorService;
import cn.caijiajia.clientface.api.bo.UserBehaviorBo;
import cn.caijiajia.clientface.api.constants.UserBehaviorProcessEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorStepEnum;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbapplycollector.common.constants.ErrorResponseConstants;
import cn.caijiajia.hbapplycollector.common.enums.QuickBindCardStepEnum;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeVerifyInput;
import cn.caijiajia.hbloandeal.card.bo.BankInfoReq;
import cn.caijiajia.hbloandeal.card.bo.DebitBindReq;
import cn.caijiajia.hbloandeal.card.constant.CommonConstant;
import cn.caijiajia.hbloandeal.card.req.CardV2BindReq;
import cn.caijiajia.hbloandeal.card.req.QuickBindResultNotifyReq;
import cn.caijiajia.hbloandeal.common.bo.QuickBindCardBehaviorBo;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.response.CardBinResp;
import cn.caijiajia.paymentengine.common.response.OneClickBindCardResultResp;
import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 绑卡埋点记录服务
 *
 * @author sjh
 * @date 2021/11/19 5:48 PM
 */
@Slf4j
@Service
public class BurialPointRecordService {
    @Autowired
    private UserBehaviorService userBehaviorService;

    public void cardInfoByCardNo(BankInfoReq bankInfoReq, CardBinResp cardBinResp, Exception e) {
        UserBehaviorBo userBehaviorBo = new UserBehaviorBo();
        userBehaviorBo.setScene(bankInfoReq.getCardPointScene());
        userBehaviorBo.setProcess(bankInfoReq.getCardPointProcess());
        userBehaviorBo.setStep(bankInfoReq.getCardPointStep());
        userBehaviorBo.setSupplier(bankInfoReq.getCardPointSupplier());
        userBehaviorBo.setStepDetail(bankInfoReq.getCardPointStepDetail());
        if (e != null) {
            userBehaviorBo.setBehaviorResult(CommonConstant.FAIL);
            userBehaviorBo.setResultDescribe(e.getMessage());
        } else if (cardBinResp == null || StringUtils.isEmpty(cardBinResp.getBankName())) {
            userBehaviorBo.setBehaviorResult(CommonConstant.FAIL);
            userBehaviorBo.setResultDescribe(JSON.toJSONString(cardBinResp));
        } else {
            userBehaviorBo.setUserBehavior(JSON.toJSONString(cardBinResp));
            userBehaviorBo.setBehaviorResult(CommonConstant.SUCCESS);
        }
        userBehaviorService.saveBehavior(userBehaviorBo);
    }


    /**
     * 获取绑定储蓄卡页信息/获取绑定信用卡页信息
     *
     * @param bankInfoReq
     */
    public void cardSupportBindInfoPoint(BankInfoReq bankInfoReq) {
        UserBehaviorBo userBehaviorBo = new UserBehaviorBo();
        userBehaviorBo.setScene(bankInfoReq.getCardPointScene());
        userBehaviorBo.setProcess(bankInfoReq.getCardPointProcess());
        userBehaviorBo.setStep(bankInfoReq.getCardPointStep());
        userBehaviorBo.setSupplier(bankInfoReq.getCardPointSupplier());
        userBehaviorBo.setStepDetail(bankInfoReq.getCardPointStepDetail());
        userBehaviorBo.setBehaviorResult(CommonConstant.SUCCESS);
        userBehaviorService.saveBehavior(userBehaviorBo);
    }

    public void bindCardPoint(BankInfoReq bankInfoReq, BaseResp baseResp, Exception e) {
        UserBehaviorBo userBehaviorBo = new UserBehaviorBo();
        userBehaviorBo.setScene(bankInfoReq.getCardPointScene());
        userBehaviorBo.setProcess(bankInfoReq.getCardPointProcess());
        userBehaviorBo.setStep(bankInfoReq.getCardPointStep());
        userBehaviorBo.setSupplier(bankInfoReq.getCardPointSupplier());
        userBehaviorBo.setStepDetail(bankInfoReq.getCardPointStepDetail());
        if (e != null) {
            userBehaviorBo.setBehaviorResult(CommonConstant.FAIL);
            if (e instanceof HttpClientException) {
                HttpClientException exception = (HttpClientException) e;
                userBehaviorBo.setResultDescribe(exception.getErrorBody());
            } else {
                userBehaviorBo.setResultDescribe(e.getMessage());
            }
        } else {
            userBehaviorBo.setUserBehavior(JSON.toJSONString(baseResp));
            userBehaviorBo.setBehaviorResult(CommonConstant.SUCCESS);
        }
        userBehaviorService.saveBehavior(userBehaviorBo);
    }

    public void verifyCardPoint(VCodeVerifyInput vCodeVerifyInput, BaseResp baseResp, Exception e) {
        UserBehaviorBo userBehaviorBo = new UserBehaviorBo();
        userBehaviorBo.setProcess(vCodeVerifyInput.getCardPointProcess());
        userBehaviorBo.setScene(vCodeVerifyInput.getCardPointScene());
        userBehaviorBo.setStep(vCodeVerifyInput.getCardPointStep());
        userBehaviorBo.setSupplier(vCodeVerifyInput.getCardPointSupplier());
        userBehaviorBo.setStepDetail(vCodeVerifyInput.getCardPointStepDetail());
        if (e != null) {
            if (e instanceof HttpClientException) {
                HttpClientException exception = (HttpClientException) e;
                userBehaviorBo.setResultDescribe(exception.getErrorBody());
            } else {
                userBehaviorBo.setResultDescribe(e.getMessage());
            }
            userBehaviorBo.setBehaviorResult(CommonConstant.FAIL);
        } else {
            userBehaviorBo.setUserBehavior(JSON.toJSONString(baseResp));
            userBehaviorBo.setBehaviorResult(CommonConstant.SUCCESS);
        }
        userBehaviorService.saveBehavior(userBehaviorBo);
    }

    /**
     * 保存一键绑卡埋点
     *
     * @param behaviorBo
     */
    public void saveQuickBindCardBehavior(UserBehaviorBo behaviorBo) {
        try {
            if (Objects.isNull(behaviorBo)) {
                return;
            }
            userBehaviorService.saveBehavior(behaviorBo);
        } catch (Exception e) {
            log.warn("「saveQuickBindCardBehavior」保存埋点失败：{}", ParameterThreadLocal.getRequestId(), e);
        }
    }

    public UserBehaviorBo convertQuickBindBehavior(OneClickBindCardResultResp oneClickBindCardResultResp,QuickBindResultNotifyReq req) {
        if (oneClickBindCardResultResp == null) {
            return null;
        }
        String behaviorResult = TransStatus.SUCCESS.name().equals(oneClickBindCardResultResp.getTransStatus()) ?
                CommonConstant.SUCCESS : CommonConstant.FAILED;
        QuickBindCardBehaviorBo behaviorBo = QuickBindCardBehaviorBo
                .builder()
                .cardNo(oneClickBindCardResultResp.getCardNo())
                .cardType(oneClickBindCardResultResp.getCardType())
                .mobile(oneClickBindCardResultResp.getBankMobile())
                .userName(oneClickBindCardResultResp.getUserName())
                .certificateNo(oneClickBindCardResultResp.getCertificateNo())
                .contractNo(oneClickBindCardResultResp.getContractNo())
                .build();
        return UserBehaviorBo.builder()
                .uid(oneClickBindCardResultResp.getUid())
                .scene(req.getCardPointScene())
                .process(UserBehaviorProcessEnum.BIND_CARD.name())
                .step(CardTypeEnum.DEBIT.name().equals(oneClickBindCardResultResp.getCardType()) ? UserBehaviorStepEnum.DEBIT_CARD_COMMIT.name()
                        : UserBehaviorStepEnum.CREDIT_CARD_COMMIT.name())
                .supplier(oneClickBindCardResultResp.getPayChannel())
                .behaviorResult(behaviorResult)
                .userBehavior(JSON.toJSONString(behaviorBo))
                .resultDescribe(ErrorResponseConstants.SUCCESS_MSG)
                .stepDetail(String.valueOf(QuickBindCardStepEnum.SUCCESS.getDescribe()))
                .build();
    }

    /**
     * @param debitBindReq
     * @param resp
     */
    public void preBindDebitCardResp(DebitBindReq debitBindReq, PreBindDebitCardResp resp) {
        UserBehaviorBo userBehaviorBo = new UserBehaviorBo();
        userBehaviorBo.setScene(debitBindReq.getCardPointScene());
        userBehaviorBo.setProcess(debitBindReq.getCardPointProcess());
        userBehaviorBo.setStep(debitBindReq.getCardPointStep());
        userBehaviorBo.setSupplier(debitBindReq.getCardPointSupplier());
        userBehaviorBo.setStepDetail(debitBindReq.getCardPointStepDetail());
        userBehaviorBo.setBehaviorResult(resp.getStatus().name());
        userBehaviorBo.setResultDescribe(resp.getMessage());
        userBehaviorService.saveBehavior(userBehaviorBo);
    }

    public void preBindDebitCardResp(CardV2BindReq bindCardReq) {
        UserBehaviorBo userBehaviorBo = new UserBehaviorBo();
        userBehaviorBo.setScene(bindCardReq.getCardPointScene());
        userBehaviorBo.setProcess(bindCardReq.getCardPointProcess());
        userBehaviorBo.setStep(bindCardReq.getCardPointStep());
        userBehaviorBo.setSupplier(bindCardReq.getCardPointSupplier());
        userBehaviorBo.setStepDetail(bindCardReq.getCardPointStepDetail());
        userBehaviorService.saveBehavior(userBehaviorBo);
    }
}

package cn.caijiajia.paymentengine.service.performer.impl;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardResp;
import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.bankgateway.common.bo.TryBindCardResp;
import cn.caijiajia.bankgateway.common.constant.msxf.SceneType;
import cn.caijiajia.bankgateway.common.dto.ValidationLogDto;
import cn.caijiajia.paymentengine.common.configuration.PaymentEngineConfigFunctions;
import cn.caijiajia.paymentengine.common.constant.SwitchConfigConstant;
import cn.caijiajia.paymentengine.common.enums.ChannelBindCardResult;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.SceneCodeEnum;
import cn.caijiajia.paymentengine.domain.bo.card.TryBindCardParams;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardResult;
import cn.caijiajia.paymentengine.feign.impl.BankGateWayFeignClient;
import cn.caijiajia.paymentengine.service.performer.IBindCardPerformer;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import cn.caijiajia.switchs.starter.core.SwitchContext;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description: 资方渠道绑卡
 * @author: wuqingwu
 * @create: 2021/12/02 16:04
 */
@Service("dockingBindCardPerformer")
public class DockingBindCardPerformerImpl implements IBindCardPerformer {


    @Autowired
    private BankGateWayFeignClient bankGateWayFeignClient;

    @Autowired
    private PaymentEngineConfigFunctions configFunctions;

    @Autowired
    private SwitchContext switchContext;

    @Override
    public BindCardResult tryBindCard(TryBindCardParams tryBindCardParams) {
        TryBindCardReq tryBindCardReq = new TryBindCardReq();
        tryBindCardReq.setCardNo(tryBindCardParams.getCardNo());
        tryBindCardReq.setIdNumber(tryBindCardParams.getCertificateNo());
        tryBindCardReq.setUid(tryBindCardParams.getUid());
        tryBindCardReq.setUserMobile(tryBindCardParams.getBankMobile());
        tryBindCardReq.setOpenBank(tryBindCardParams.getBankName());
        tryBindCardReq.setUserName(tryBindCardParams.getUserName());
        tryBindCardReq.setBank(tryBindCardParams.getAssetBank().name());
        tryBindCardReq.setSceneType(getSceneType(tryBindCardParams.getSceneCode()));
        tryBindCardReq.setPreLoan(getPreLoan(tryBindCardParams.getSubSceneCode()));
        tryBindCardReq.setExtParam(tryBindCardParams.getExtInfo());

        TryBindCardResp result = bankGateWayFeignClient.tryBindCard(tryBindCardReq);
        if (result == null || StringUtils.isBlank(result.getStatus())) {
            throw PEExceptionUtils.newServerException(HBCode.BIND_CARD_CHANNEL_ERROR);
        }
        if (!switchContext.getSwitch(SwitchConfigConstant.NEED_PAYMENT_SEND_GRAY_SWITCH,Boolean.class,false) &&
                ChannelBindCardResult.valueOf(result.getStatus()).isSuccessStatus() && !result.getSendVcode()) {
            throw PEExceptionUtils.newServerException(HBCode.BIND_CARD_CHANNEL_NOT_SEND_CODE_ERROR);
        }
        return BindCardResult.builder()
                .sendVcode(BooleanUtils.isTrue(result.getSendVcode()))
                .result(ChannelBindCardResult.valueOf(result.getStatus()))
                .channelCode(result.getCode())
                .message(result.getMessage()).build();
    }

    private Boolean getPreLoan(String subSceneCode) {
        if(StringUtils.isBlank(subSceneCode)){
            return Boolean.FALSE;
        }
        return configFunctions.checkContainPreLoanSubSceneCode(subSceneCode);
    }

    private SceneType getSceneType(SceneCodeEnum sceneCode) {
        String sceneTypeFromSceneCode = configFunctions.getSceneTypeFromSceneCode(sceneCode);
        if(StringUtils.isNotBlank(sceneTypeFromSceneCode)){
            return SceneType.valueOf(sceneTypeFromSceneCode);
        }
        return null;
    }

    @Override
    public BindCardResult confirmBindCard(TryBindCardParams tryBindCardParams) {
        ConfirmBindCardReq confirmBindCardReq = ConfirmBindCardReq.builder()
                .bank(tryBindCardParams.getAssetBank().name())
                .uid(tryBindCardParams.getUid())
                .cardNo(tryBindCardParams.getCardNo())
                .idNumber(tryBindCardParams.getCertificateNo())
                .userMobile(tryBindCardParams.getBankMobile())
                .userName(tryBindCardParams.getUserName())
                .vcode(tryBindCardParams.getVerifyValue())
                .openBank(tryBindCardParams.getBankName())
                .preLoan(getPreLoan(tryBindCardParams.getSubSceneCode()))
                .build();

        ConfirmBindCardResp confirmBindCardResp = bankGateWayFeignClient.confirmBindCard(confirmBindCardReq);
        if (confirmBindCardResp == null || StringUtils.isBlank(confirmBindCardResp.getResult())) {
            throw PEExceptionUtils.newServerException(HBCode.BIND_CARD_CHANNEL_ERROR);
        }
        return BindCardResult.builder()
                .result(ChannelBindCardResult.valueOf(confirmBindCardResp.getResult()))
                .verifyToken(confirmBindCardResp.getTransSerialNo())
                .channelCode(confirmBindCardResp.getCode())
                .message(confirmBindCardResp.getMessage()).build();
    }

    @Override
    public BindCardResult queryBindCardResult(TryBindCardParams tryBindCardParams) {
        ValidationLogDto validationLogDto = bankGateWayFeignClient.queryValidationInfo(tryBindCardParams.getUid(), tryBindCardParams.getAssetBank().name(), tryBindCardParams.getVerifyToken());
        if (validationLogDto == null || StringUtils.isBlank(validationLogDto.getStatus())) {
            throw PEExceptionUtils.newServerException(HBCode.BIND_CARD_CHANNEL_ERROR);
        }
        return BindCardResult.builder()
                .result(ChannelBindCardResult.valueOf(validationLogDto.getStatus()))
//                .channelCode(validationLogDto.get())
                .message(validationLogDto.getMessage()).build();
    }
}

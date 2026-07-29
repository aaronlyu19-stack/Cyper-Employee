package cn.caijiajia.paymentengine.service.card.impl;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.paymentengine.common.configuration.PaymentEngineConfigFunctions;
import cn.caijiajia.paymentengine.common.enums.*;
import cn.caijiajia.paymentengine.domain.bo.card.*;
import cn.caijiajia.paymentengine.service.card.IBindCardService;
import cn.caijiajia.paymentengine.service.card.ICommonChannelBindCardService;
import cn.caijiajia.paymentengine.service.card.IVerifyInfoService;
import cn.caijiajia.paymentengine.service.performer.IBindCardPerformer;
import cn.caijiajia.paymentengine.service.performer.impl.DockingBindCardPerformerImpl;
import cn.caijiajia.paymentengine.service.performer.impl.PaymentBindCardPerformerImpl;
import cn.caijiajia.paymentengine.util.DateUtil;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * @description: 渠道绑卡
 * @author: wuqingwu
 * @create: 2021/12/02 11:20
 */
@Service
@Slf4j
public class CommonChannelBindCardServiceImpl implements ICommonChannelBindCardService {

    @Autowired
    private PaymentBindCardPerformerImpl paymentBindCardPerformer;
    @Autowired
    private DockingBindCardPerformerImpl dockingBindCardPerformer;
    @Autowired
    private IBindCardService bindCardService;
    @Autowired
    private IVerifyInfoService verifyInfoService;
    @Autowired
    private PaymentEngineConfigFunctions configFunctions;


    @Override
    public void tryBindCard(BindCardApplyBo bindCardApplyBo) {
        TryBindCardParams tryBindCardParams = TryBindCardParams.builder()
                .uid(bindCardApplyBo.getUid())
                .userName(bindCardApplyBo.getUserName())
                .cardNo(bindCardApplyBo.getCardNo())
                .cardType(bindCardApplyBo.getCardType())
                .bankMobile(bindCardApplyBo.getBankMobile())
                .bankName(bindCardApplyBo.getBankName())
                .assetBank(bindCardApplyBo.getAssetBank())
                .assetId(bindCardApplyBo.getAssetId())
                .certificateNo(bindCardApplyBo.getCertificateNo())
                .certificateType(bindCardApplyBo.getCertificateType())
                .requestSource(bindCardApplyBo.getRequestSource())
                .verifySerial(UUID.randomUUID().toString())
                .sceneCode(bindCardApplyBo.getSceneCode())
                .subSceneCode(bindCardApplyBo.getSubSceneCode())
                .extInfo(bindCardApplyBo.getReqExtInfo())
                .paymentSignChannelList(bindCardApplyBo.getPaymentSignChannelList())
                .loanLifeToken(bindCardApplyBo.getLoanLifeToken())
                .cardChannel(bindCardApplyBo.getCardChannel().name())
                .build();
        BindCardResult resultResp = null;
        try {
            bindCardApplyBo.setSubmitAt(DateUtil.getNowDate());
            resultResp = getBindCardPerformer(bindCardApplyBo.getTransChannel()).tryBindCard(tryBindCardParams);
            bindCardApplyBo.setFinishedAt(DateUtil.getNowDate());
            resultResp.setVerifySerial(tryBindCardParams.getVerifySerial());
        }catch (CjjServerException e){
            log.warn("渠道绑卡异常:{}",e.getLocalizedMessage());
            throw PEExceptionUtils.newServerException(e.getCode(),e.getMessage());
        } catch (Exception e){
            log.warn("渠道绑卡异常:{}",e.getLocalizedMessage());
            throw PEExceptionUtils.newServerException(HBCode.BIND_CARD_CHANNEL_ERROR);
        }
        bindCardApplyBo.setBindCardResult(resultResp);
    }

    @Override
    public void confirmBindCard(BindCardConfirmBo bindCardConfirmBo) {
        TryBindCardParams tryBindCardParams = TryBindCardParams.builder()
                .uid(bindCardConfirmBo.getUid())
                .userName(bindCardConfirmBo.getUserName())
                .cardNo(bindCardConfirmBo.getCardNo())
                .cardType(bindCardConfirmBo.getCardType())
                .bankMobile(bindCardConfirmBo.getBankMobile())
                .bankName(bindCardConfirmBo.getBankName())
                .assetBank(bindCardConfirmBo.getAssetBank())
                .assetId(bindCardConfirmBo.getAssetId())
                .certificateNo(bindCardConfirmBo.getCertificateNo())
                .certificateType(bindCardConfirmBo.getCertificateType())
                .requestSource(bindCardConfirmBo.getRequestSource())
                .verifySerial(bindCardConfirmBo.getVerifySerial())
                .verifyValue(bindCardConfirmBo.getVerifyValue())
                .verifyToken(bindCardConfirmBo.getVerifyToken())
                .subSceneCode(bindCardConfirmBo.getSubSceneCode())
                .extInfo(bindCardConfirmBo.getReqExtInfo())
                .build();
        BindCardResult resultResp = null;
        try {
            bindCardConfirmBo.setSubmitAt(DateUtil.getNowDate());
            resultResp = getBindCardPerformer(bindCardConfirmBo.getTransChannel()).confirmBindCard(tryBindCardParams);
            bindCardConfirmBo.setFinishedAt(DateUtil.getNowDate());
            resultResp.setVerifySerial(tryBindCardParams.getVerifySerial());
        } catch (Exception e){
            log.warn("渠道验证异常:{}",e.getLocalizedMessage());
            resultResp = BindCardResult.builder().result(ChannelBindCardResult.FAILED)
                    .channelCode(String.valueOf(HBCode.BIND_CARD_CHANNEL_ERROR.getCode()))
                    .message(HBCode.BIND_CARD_CHANNEL_ERROR.getMsg()).build();
        }
        if(resultResp.getResult().isFinishedStatus()){
            bindCardService.updBindCardInfo(buildCardTrans(resultResp,bindCardConfirmBo.getTransSerial(),bindCardConfirmBo.getTransChannel()),buildVerifyInfo(bindCardConfirmBo,resultResp));
        } else if(TransChannelEnum.DOCKING == bindCardConfirmBo.getTransChannel() && StringUtils.isNotBlank(resultResp.getVerifyToken())){
            verifyInfoService.updateByVerifySerial(VerifyInfo.builder()
                    .verifySerial(bindCardConfirmBo.getVerifySerial())
                    .verifyToken(resultResp.getVerifyToken())
                    .build());
        }
    }

    @Override
    public void queryBindCardResult(VerifyInfo verifyInfo) {
        TryBindCardParams tryBindCardParams = TryBindCardParams.builder()
                .uid(verifyInfo.getUid())
                .assetBank(verifyInfo.getAssetBank())
                .assetId(verifyInfo.getAssetId())
                .verifyToken(verifyInfo.getVerifyToken())
                .build();
        BindCardResult resultResp = null;
        try {
            resultResp = getBindCardPerformer(verifyInfo.getTransChannel()).queryBindCardResult(tryBindCardParams);
        } catch (Exception e){
            log.warn("渠道验证异常:{}",e.getLocalizedMessage());
            verifyInfo.setVerifyStatus(VerifyStatusEnum.VERIFYING);
            return;
        }
        if(resultResp.getResult().isFinishedStatus()){
            bindCardService.updBindCardInfo(buildCardTrans(resultResp,verifyInfo.getTransSerial(),verifyInfo.getTransChannel()),
                    VerifyInfo.builder()
                            .verifySerial(verifyInfo.getVerifySerial())
                            .finishedAt(DateUtil.getNowDate())
                            .verifyMsg(resultResp.getMessage())
                            .verifyStatus(resultResp.getResult().isSuccessStatus() ? VerifyStatusEnum.VERIFIED_SUCCESS : VerifyStatusEnum.VERIFIED_FAIL)
                            .build());
            verifyInfo.setVerifyStatus(resultResp.getResult().isSuccessStatus() ? VerifyStatusEnum.VERIFIED_SUCCESS : VerifyStatusEnum.VERIFIED_FAIL);
        }

    }


    private CardTrans buildCardTrans(BindCardResult bindCardResult,String transSerial,TransChannelEnum transChannel) {
        if(bindCardResult.getResult().isSuccessStatus()){
            return CardTrans.builder()
                    .transSerial(transSerial)
                    .transTag(TransTagEnum.SIGN_SUCCESS)
                    .hbCode(HBCode.HBCODE_SUCCESS_CODE.getCode())
                    .statusDesc(VerifyStatusEnum.VERIFIED_SUCCESS.getCaption())
                    .build();
        }
        Integer hbCode = null;
        if(TransChannelEnum.PAYMENT  == transChannel){
            hbCode = configFunctions.convert2HBCode(StringUtils.isBlank(bindCardResult.getChannelCode()) ? null : Integer.parseInt(bindCardResult.getChannelCode()),bindCardResult.getMessage(), HBCodeType.PAYMENT_COMMON_BIND_CARD);
        } else {
            hbCode = configFunctions.convertHBCodeBymessage(bindCardResult.getMessage(), HBCodeType.DOCKING_COMMON_BIND_CARD);
        }
        return CardTrans.builder()
                .transSerial(transSerial)
                .transTag(TransTagEnum.SIGN_FAILED)
                .hbCode(hbCode)
                .statusDesc(bindCardResult.getMessage())
                .build();
    }

    private VerifyInfo buildVerifyInfo(BindCardConfirmBo bindCardConfirmBo,BindCardResult bindCardResult) {
        return VerifyInfo.builder()
                .verifySerial(bindCardConfirmBo.getVerifySerial())
                .finishedAt(bindCardConfirmBo.getFinishedAt())
                .verifyCode(bindCardConfirmBo.getVerifyValue())
                .verifyMsg(bindCardResult.getResult().isSuccessStatus() ? VerifyStatusEnum.VERIFIED_SUCCESS.getCaption() : bindCardResult.getMessage())
                .verifyToken(bindCardResult.getVerifyToken())
                .verifyStatus(bindCardResult.getResult().isSuccessStatus() ? VerifyStatusEnum.VERIFIED_SUCCESS : VerifyStatusEnum.VERIFIED_FAIL)
                .build();

    }
    private IBindCardPerformer getBindCardPerformer(TransChannelEnum transChannel) {
        switch (transChannel){
            case DOCKING:
                return dockingBindCardPerformer;
            case PAYMENT:
                return paymentBindCardPerformer;
            default:
                throw PEExceptionUtils.newServerException(HBCode.BIND_CARD_CHANNEL_EMPTY_ERROR);
        }
    }
}

package cn.caijiajia.paymentengine.service.card.impl;

import cn.caijiajia.bankgateway.common.dto.ValidationLogDto;
import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.paymentengine.common.bo.CardRelationBo;
import cn.caijiajia.paymentengine.common.configuration.PaymentEngineConfigFunctions;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.enums.VerifyStatusEnum;
import cn.caijiajia.paymentengine.common.request.*;
import cn.caijiajia.paymentengine.common.response.BindCardResultResp;
import cn.caijiajia.paymentengine.common.response.ConfirmBindCardResp;
import cn.caijiajia.paymentengine.common.response.ConfirmNoCodeBindCardResp;
import cn.caijiajia.paymentengine.common.response.TryBindCardResp;
import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.bo.card.VerifyInfo;
import cn.caijiajia.paymentengine.domain.context.*;
import cn.caijiajia.paymentengine.feign.impl.CustomerCenterFeignClient;
import cn.caijiajia.paymentengine.service.bo.BindCardWithoutCodeBo;
import cn.caijiajia.paymentengine.service.card.IBindCardBizFlowService;
import cn.caijiajia.paymentengine.service.card.ICardInfoService;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.card.IVerifyInfoService;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import cn.caijiajia.paymentengine.util.RespUtil;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description: 银行卡绑定
 * @author: wuqingwu
 * @create: 2021/11/23 15:28
 */
@Service
@Slf4j
public class BindCardBizFlowServiceImpl implements IBindCardBizFlowService {

    @Autowired
    private BizFlowClient bizFlowClient;
    @Autowired
    private ICardTransService cardTransService;
    @Autowired
    private IVerifyInfoService verifyInfoService;
    @Autowired
    private ICardInfoService cardInfoService;
    @Autowired
    private PaymentEngineConfigFunctions configFunctions;
    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;
    @Autowired
    private CustomerCenterFeignClient customerCenterFeignClient;
    /**
     * 银行卡绑定申请
     * @param tryBindCardReq
     * @return
     */
    @Override
    public TryBindCardResp tryBindCard(TryBindCardReq tryBindCardReq) {
        CardTrans cardTrans = cardTransService.getByBizSerial(tryBindCardReq.getBizSerial());
        if(cardTrans != null){
            return RespUtil.createResp(HBCode.CARD_APPLY_REDUNDANCY.getCode()
                    ,HBCode.CARD_APPLY_REDUNDANCY.getMsg()
                    , TryBindCardResp.builder().transStatus(cardTrans.getTransStatus().name())
                            .bizSerial(tryBindCardReq.getBizSerial())
                            .transSerial(cardTrans.getTransSerial())
                            .transChannel(cardTrans.getTransChannel() != null ? cardTrans.getTransChannel().name() : null)
                            .build());
        }

        BindCardApplyContext bindCardApplyContext = buildBindCardContext(tryBindCardReq);
        try {
            BizflowResp bizflowResp = null;
            //新流程
            if(configFunctions.checkNewBizFlowByUid(bindCardApplyContext.getUid())){
                SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                        .bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.TRY_BIND_FLOW))
                        .bizSerial(bindCardApplyContext.getBizControlSerial())
                        .facts(Maps.newHashMap())
                        .build();
                bizflowResp = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> {
                    return bindCardApplyContext;
                }).getBizflowResp();
            }else {
                //老流程
                BizFlowReq<BindCardApplyContext> executeReq = new BizFlowReq<>();
                executeReq.setBizKey(BizFlowConstants.PAYMENTENGINE_COMMON_BIND_CARD_APPLY_FLOW);
                executeReq.setBizSerial(bindCardApplyContext.getBizControlSerial());
                executeReq.setFacts(Maps.newHashMap());
                executeReq.setRequestParam(bindCardApplyContext);

                bizflowResp = bizFlowClient.runBizFlow(executeReq);
            }


            if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                log.warn("银行卡绑定申请流程异常:{}",bizflowResp.getMessage());
                String resultDesc = configFunctions.mappingResultDesc(bizflowResp.getMessage());
                int hbCode = bindCardApplyContext.getHbCode() != null ? bindCardApplyContext.getHbCode() : HBCode.BIZ_FLOW_EXECUTE_ERROR.getCode();
                cardTransService.initAbortByBizSerial(tryBindCardReq.getBizSerial(), hbCode, resultDesc);
                return RespUtil.createResp(hbCode
                        ,resultDesc
                        , TryBindCardResp.builder().transStatus(TransStatus.ABORT.name())
                                .bizSerial(tryBindCardReq.getBizSerial())
                                .transChannel(bindCardApplyContext.getBindCardApplyBo() != null && bindCardApplyContext.getBindCardApplyBo().getTransChannel() != null ?
                                        bindCardApplyContext.getBindCardApplyBo().getTransChannel().name() : null)
                                .build());
            }
            return RespUtil.createSuccessResp(bindCardApplyContext.getTryBindCardResp());
        } catch (Exception e){
            log.warn("银行卡绑定申请业务异常:{}",e.getMessage());
            return RespUtil.createDefalutErrorResp(e.getMessage(),TryBindCardResp.builder()
                    .transStatus(TransStatus.ABORT.name()).bizSerial(tryBindCardReq.getBizSerial())
                    .transChannel(bindCardApplyContext.getBindCardApplyBo() != null && bindCardApplyContext.getBindCardApplyBo().getTransChannel() != null ?
                            bindCardApplyContext.getBindCardApplyBo().getTransChannel().name() : null)
                    .build());
        }

    }

    @Override
    public ConfirmBindCardResp confirmBindCard(ConfirmBindCardReq confirmBindCardReq) {
        CardTrans oCardTrans = cardTransService.getByTransSerial(confirmBindCardReq.getTransSerial());
        if(oCardTrans != null && oCardTrans.getTransStatus().isSuccessStatus()){

            ConfirmBindCardResp confirmBindCardResp = ConfirmBindCardResp.builder()
                    .cardId(oCardTrans.getCardId())
                    .transSerial(oCardTrans.getTransSerial())
                    .transStatus(oCardTrans.getTransStatus().name())
                    .transChannel(oCardTrans.getTransChannel().name())
                    .resExtInfo(oCardTrans.getExtInfo())
                    .build();
            confirmBindCardResp.setHbCode(oCardTrans.getHbCode() == null || oCardTrans.getHbCode() == 0 ? HBCode.HBCODE_DEFAULT_CODE.getCode() : oCardTrans.getHbCode());
            confirmBindCardResp.setMessage(oCardTrans.getStatusDesc());
            return confirmBindCardResp;
        }
        BindCardConfirmContext bindCardConfirmContext = buildConfirmBindCardContext(confirmBindCardReq);

        try {
            BizflowResp bizflowResp = null;
            //新流程
            if(oCardTrans != null && configFunctions.checkNewBizFlowByUid(oCardTrans.getUid())){
                SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                        .bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.CONFIRM_BIND_FLOW))
                        .bizSerial(bindCardConfirmContext.getBizControlSerial())
                        .facts(Maps.newHashMap())
                        .build();
                bizflowResp = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> {
                    return bindCardConfirmContext;
                }).getBizflowResp();
            }else {
                //老流程
                BizFlowReq<BindCardConfirmContext> executeReq = new BizFlowReq<>();
                executeReq.setBizKey(BizFlowConstants.PAYMENTENGINE_COMMON_BIND_CARD_HANDLE_FLOW);
                executeReq.setBizSerial(bindCardConfirmContext.getBizControlSerial());
                executeReq.setFacts(Maps.newHashMap());
                executeReq.setRequestParam(bindCardConfirmContext);
                bizflowResp = bizFlowClient.runBizFlow(executeReq);
            }

            if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                log.warn("银行卡绑定确认流程异常:{}",bizflowResp.getMessage());
                String resultDesc = configFunctions.mappingResultDesc(bizflowResp.getMessage());
                int hbCode = bindCardConfirmContext.getHbCode() != null ? bindCardConfirmContext.getHbCode() : HBCode.BIZ_FLOW_EXECUTE_ERROR.getCode();
                CardTrans cardTrans = buildCardTrans(BizFlowStatus.PAUSED.equals(bizflowResp.getResult()), confirmBindCardReq.getTransSerial(), hbCode, resultDesc);
                if(cardTrans != null){
                    cardTransService.updateByTransSerial(cardTrans);
                }
                return RespUtil.createResp(hbCode
                        ,resultDesc
                        , ConfirmBindCardResp.builder()
                                .transStatus(TransStatus.FAILURE.name())
                                .verifyStatus(VerifyStatusEnum.ABORT.name())
                                .transSerial(confirmBindCardReq.getTransSerial())
                                .transChannel(bindCardConfirmContext.getBindCardConfirmBo() != null && bindCardConfirmContext.getBindCardConfirmBo().getTransChannel() != null ?
                                        bindCardConfirmContext.getBindCardConfirmBo().getTransChannel().name() : null)
                                .build());
            }
            return bindCardConfirmContext.getConfirmBindCardResp();
        } catch (Exception e){
            log.warn("银行卡绑定申请业务异常:{}",e.getMessage());
            return RespUtil.createDefalutErrorResp(e.getMessage(),ConfirmBindCardResp.builder()
                    .transStatus(TransStatus.FAILURE.name()).verifyStatus(VerifyStatusEnum.ABORT.name())
                    .transSerial(confirmBindCardReq.getTransSerial())
                    .transChannel(bindCardConfirmContext.getBindCardConfirmBo() != null && bindCardConfirmContext.getBindCardConfirmBo().getTransChannel() != null ?
                            bindCardConfirmContext.getBindCardConfirmBo().getTransChannel().name() : null)
                    .build());
        }
    }

    @Override
    public BaseResp bindDefaultCard(BindDefaultCardReq bindDefaultCardReq) {
        BindDefaultCardContext bindDefaultCardContext = BindDefaultCardContext.builder()
                .bindDefaultCardReq(bindDefaultCardReq)
                .bizControlSerial(IDUtils.genUUID())
                .build();
        try {

            BizflowResp bizflowResp = null;
            //新流程
            if(configFunctions.checkNewBizFlowByUid(bindDefaultCardReq.getUid())){
                SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                        .bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.DEFAULT_CARD_FLOW))
                        .bizSerial(bindDefaultCardContext.getBizControlSerial())
                        .facts(Maps.newHashMap())
                        .build();
                bizflowResp = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> {
                    return bindDefaultCardContext;
                }).getBizflowResp();
            }else {
                //老流程
                BizFlowReq<BindDefaultCardContext> executeReq = new BizFlowReq<>();
                executeReq.setBizKey(BizFlowConstants.PAYMENTENGINE_BIND_DEFAULT_CARD_HANDLE_FLOW);
                executeReq.setBizSerial(bindDefaultCardContext.getBizControlSerial());
                executeReq.setFacts(Maps.newHashMap());
                executeReq.setRequestParam(bindDefaultCardContext);
                bizflowResp = bizFlowClient.runBizFlow(executeReq);
            }


            if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                log.warn("设置默认卡流程异常:{}",bizflowResp.getMessage());
                String resultDesc = configFunctions.mappingResultDesc(bizflowResp.getMessage());
                int hbCode = bindDefaultCardContext.getHbCode() != null ? bindDefaultCardContext.getHbCode() : HBCode.BIZ_FLOW_EXECUTE_ERROR.getCode();
                return RespUtil.createBaseResp(hbCode,resultDesc);
            }
            return RespUtil.createBaseResp(HBCode.HBCODE_SUCCESS_CODE.getCode(), HBCode.HBCODE_SUCCESS_CODE.getMsg());
        } catch (Exception e){
            log.warn("设置默认卡申请业务异常:{}",e.getMessage());
            return RespUtil.createBaseResp(HBCode.HBCODE_DEFAULT_CODE.getCode(),e.getMessage());
        }
    }

    @Override
    public BindCardResultResp bindCardResult(BindCardResultReq bindCardResultReq) {
        CardTrans cardTrans = cardTransService.getByTransSerial(bindCardResultReq.getTransSerial());
        if(cardTrans == null){
            return RespUtil.createResp(HBCode.SERIAL_NOT_EXIST_ERROR.getCode(),
                    String.format(HBCode.SERIAL_NOT_EXIST_ERROR.getMsg(), bindCardResultReq.getTransSerial()), BindCardResultResp.builder().build());
        }
        //终态直接返回
        if(cardTrans.getTransStatus().isFinishedStatus()){
            BindCardResultResp bindCardResultResp = BindCardResultResp.builder()
                    .transSerial(cardTrans.getTransSerial())
                    .transStatus(cardTrans.getTransStatus().name())
                    .cardId(cardTrans.getCardId())
                    .build();
            bindCardResultResp.setHbCode(cardTrans.getHbCode());
            bindCardResultResp.setMessage(cardTrans.getStatusDesc());
            return bindCardResultResp;
        }
        //拉起流程执行
        VerifyInfo verifyInfo = verifyInfoService.getByTransSerial(bindCardResultReq.getTransSerial());
        if(verifyInfo == null){
            return RespUtil.createResp(HBCode.SERIAL_NOT_EXIST_ERROR.getCode(),
                    String.format(HBCode.SERIAL_NOT_EXIST_ERROR.getMsg(), bindCardResultReq.getTransSerial()), BindCardResultResp.builder().build());
        }
        try {
            restoreBizFlow(verifyInfo.fetchExtInfo().getBizControlSerial(),BizFlowConstants.PAYMENTENGINE_BIND_CARD_HANDLE_SUB_FLOW,verifyInfo.getUid());
        } catch (Exception e){
            log.warn("查询绑卡结果拉起流程异常:{}",e.getMessage());
        }
        //获取最新结果返回
        cardTrans = cardTransService.getByTransSerial(bindCardResultReq.getTransSerial());
        BindCardResultResp bindCardResp = BindCardResultResp.builder()
                .transSerial(cardTrans.getTransSerial())
                .transStatus(cardTrans.getTransStatus().name())
                .cardId(cardTrans.getCardId())
                .build();
        bindCardResp.setHbCode(cardTrans.getHbCode());
        bindCardResp.setMessage(cardTrans.getStatusDesc());
        return bindCardResp;
    }

    @Override
    public void receiveBindCardResult(String uid, String channelSerial) {
        Args.notBlank(uid,"uid");
        Args.notBlank(channelSerial,"channelSerial");
        VerifyInfo verifyInfo = verifyInfoService.getByUidAndVerifyToken(uid,channelSerial);
        if(verifyInfo == null){
            throw PEExceptionUtils.newServerException(HBCode.SERIAL_NOT_EXIST_ERROR.getCode(),
                    String.format(HBCode.SERIAL_NOT_EXIST_ERROR.getMsg(),channelSerial));
        }
        if(!verifyInfo.getVerifyStatus().isPreVerify()){
            return;
        }
        //拉起流程
        try {
            restoreBizFlow(verifyInfo.fetchExtInfo().getBizControlSerial(),BizFlowConstants.PAYMENTENGINE_BIND_CARD_HANDLE_SUB_FLOW,verifyInfo.getUid());
        } catch (Exception e){
            log.warn("接收绑卡结果消息结果拉起流程异常:{}",e.getMessage());
            throw e;
        }
    }

    /**
     * 无码绑卡，获取try时入参数据，进行四要素校验及card系统绑卡
     * @param bizSerial
     * @return
     */
    @Override
    public String  confirmNoCodeBindCard(String bizSerial) {
        CardTrans cardTrans = cardTransService.getByBizSerial(bizSerial);
        if(cardTrans == null ){
            throw PEExceptionUtils.newServerException(HBCode.SERIAL_NOT_EXIST_ERROR.getCode(),
                    String.format(HBCode.SERIAL_NOT_EXIST_ERROR.getMsg(),bizSerial));
        }
        if(TransStatus.ABORT != cardTrans.getTransStatus() || HBCode.BIND_CARD_CHANNEL_NOT_SEND_CODE_ERROR.getCode() != cardTrans.getHbCode()){
            throw PEExceptionUtils.newServerException(HBCode.CONFIRM_BIND_CARD_DATA_ERROR.getCode(),
                    String.format(HBCode.CONFIRM_BIND_CARD_DATA_ERROR.getMsg(),bizSerial));
        }
         String cardId = cardInfoService.bindCardWithoutCode(BindCardWithoutCodeBo.builder()
                .bankMobile(cardTrans.getBankMobile())
                .certificateNo(cardTrans.getCertificateNo())
                .cardNo(cardTrans.getCardNo())
                .cardType(CardType.DEBIT)
                .userName(cardTrans.getUserName())
                .uid(cardTrans.getUid())
                .cardChannel(cardTrans.getSystemNo())
                .transSerial(cardTrans.getTransSerial())
                .build());
        //需要记录资方绑卡关系场景
        Boolean needFundRelation = (Boolean) cardTrans.getExtInfo().getOrDefault(CommonConst.NEED_FUND_RELATION,false);
        if(BooleanUtils.isTrue(needFundRelation) && cardTrans.getAssetBank() != null && StringUtils.isNotBlank(cardTrans.getAssetId())){
            CardRelationBo cardRelationBo = CardRelationBo.builder()
                    .uid(cardTrans.getUid())
                    .transSerial(cardTrans.getTransSerial())
                    .systemNo(cardTrans.getSystemNo())
                    .assetBank(cardTrans.getAssetBank())
                    .assetId(cardTrans.getAssetId())
                    .cardId(cardId)
                    .build();
            customerCenterFeignClient.updateCardRelation(cardRelationBo);
        }
        return cardId;

    }

    /**
     * 静默绑卡(支持同步协议信息)
     * @param noCodeBindCardReq 请求对象
     * @return 响应
     */
    @Override
    public ConfirmNoCodeBindCardResp noCodeBindCard(NoCodeBindCardReq noCodeBindCardReq) {
        NoCodeBindCardContext noCodeBindCardContext = NoCodeBindCardContext.builder()
                .uid(noCodeBindCardReq.getUid())
                .bizSerial(noCodeBindCardReq.getBizSerial())
                .noCodeBindCardReq(noCodeBindCardReq)
                .build();
        SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                .bizKey(BizFlowConstants.PAYMENTENGINE_NO_CODE_BIND_CARD_FLOW)
                .bizSerial(noCodeBindCardContext.getBizSerial())
                .facts(Maps.newHashMap())
                .build();
        try {

            BizflowResp bizflowResp = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> {
                return noCodeBindCardContext;
            }).getBizflowResp();
            if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                log.warn("银行卡静默绑定流程异常:{}",bizflowResp.getMessage());
                String resultDesc = configFunctions.mappingResultDesc(bizflowResp.getMessage());
                int hbCode = noCodeBindCardContext.getHbCode() != null ? noCodeBindCardContext.getHbCode() : HBCode.BIZ_FLOW_EXECUTE_ERROR.getCode();
                return RespUtil.createResp(hbCode,resultDesc,ConfirmNoCodeBindCardResp.builder().build());
            }
            return RespUtil.createSuccessResp(ConfirmNoCodeBindCardResp.builder().cardId(noCodeBindCardContext.getCardId()).build());
        } catch (Exception e){
            log.warn("银行卡静默绑定申请业务异常:{}",e.getMessage());
            return RespUtil.createDefalutErrorResp(e.getMessage(),ConfirmNoCodeBindCardResp.builder().build());
        }
    }


    private void restoreBizFlow(String bizSerial, String bizKey, String uid) {
        BizFlowReq req = new BizFlowReq();
        req.setBizKey(bizKey);
        if(configFunctions.checkManualNotifyFlowByUid(uid)){
            req.setBizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.CONFIRM_SUB_BIND_FLOW));
            req.setIgnoreNextHandleTime(true);
        }
        req.setBizSerial(bizSerial);
        BizflowResp bizflowResp = bizFlowClient.runBizFlow(req);
        if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
            throw PEExceptionUtils.newServerException(HBCode.BIZ_FLOW_EXECUTE_ERROR.getCode(),bizflowResp.getMessage());
        }
    }

    private CardTrans buildCardTrans(boolean needReBack, String transSerial, int hbCode, String resultDesc) {
        CardTrans cardTrans = cardTransService.getByTransSerial(transSerial);
        if(cardTrans != null && cardTrans.getTransStatus().isFinishedStatus()){
            return null;
        }
        CardTrans updCardTrans = CardTrans.builder().transSerial(transSerial).transStatus(TransStatus.FAILURE).hbCode(hbCode).statusDesc(resultDesc).build();
        if(needReBack){
            updCardTrans.setExtInfo(cardTrans.getExtInfo());
            updCardTrans.getExtInfo().put(CommonConst.REBACK_FLAG,CommonConst.WAITING);
        }
        return updCardTrans;
    }

    private BindCardConfirmContext buildConfirmBindCardContext(ConfirmBindCardReq confirmBindCardReq) {
        return BindCardConfirmContext.builder()
                .bizControlSerial(IDUtils.genUUID())
                .confirmBindCardReq(confirmBindCardReq)
                .loanLifeToken(confirmBindCardReq.getLoanLifeToken())
                .build();
    }

    private BindCardApplyContext buildBindCardContext(TryBindCardReq tryBindCardReq) {
        return BindCardApplyContext.builder()
                .bizControlSerial(IDUtils.genUUID())
                .bizSerial(tryBindCardReq.getBizSerial())
                .uid(tryBindCardReq.getUid())
                .tryBindCardReq(tryBindCardReq)
                .loanLifeToken(tryBindCardReq.getLoanLifeToken())
                .build();
    }
}

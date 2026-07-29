package cn.caijiajia.paymentengine.service.card.impl;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.payment.common.bo.SignLogBo;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.req.BindCardSupportBankListReq;
import cn.caijiajia.payment.common.req.SignLogReq;
import cn.caijiajia.payment.common.resp.BindCardSupportBankListResp;
import cn.caijiajia.payment.common.resp.SignLogResp;
import cn.caijiajia.paymentengine.common.configuration.PaymentEngineConfigFunctions;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.HBCodeType;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.enums.TransTagEnum;
import cn.caijiajia.paymentengine.common.request.OneClickBindCardApplyReq;
import cn.caijiajia.paymentengine.common.request.OneClickBindCardBankListReq;
import cn.caijiajia.paymentengine.common.request.OneClickBindCardResultReq;
import cn.caijiajia.paymentengine.common.response.OneClickBindCardApplyResp;
import cn.caijiajia.paymentengine.common.response.OneClickBindCardBankListResp;
import cn.caijiajia.paymentengine.common.response.OneClickBindCardResultResp;
import cn.caijiajia.paymentengine.common.vo.BankInfoVo;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.context.OneClickBindCardContext;
import cn.caijiajia.paymentengine.feign.impl.PaymentValidationClient;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.card.IOneClickBindCardService;
import cn.caijiajia.paymentengine.util.DateUtil;
import cn.caijiajia.paymentengine.util.RespUtil;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.assertj.core.util.Lists;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/03 14:11
 */
@Service
@Slf4j
public class OneClickBindCardServiceImpl implements IOneClickBindCardService {

    @Autowired
    private PaymentValidationClient paymentValidationClient;
    @Autowired
    private BizFlowStatelessClient bizFlowStatelessClient;
    @Autowired
    private ICardTransService cardTransService;

    @Autowired
    private BizFlowClient bizFlowClient;
    @Autowired
    private PaymentEngineConfigFunctions configFunctions;
    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;
    @Autowired
    private ModelMapper modelMapper;

    /**
     * 一键绑卡查询支持的银行卡列表
     * @param oneClickBindCardBankListReq
     * @return
     */
    @Override
    public OneClickBindCardBankListResp getBankList(OneClickBindCardBankListReq oneClickBindCardBankListReq) {
        BindCardSupportBankListReq supportBankListReq = buildSupportBankListReq(oneClickBindCardBankListReq);
        BindCardSupportBankListResp supportBankList = paymentValidationClient.getSupportBankList(supportBankListReq);
        if(supportBankList == null || CollectionUtils.isEmpty(supportBankList.getBindCardBankInfoList())){
            throw ExceptionUtils.newServerException(HBCode.SUPPORTED_BANK_EMPTY_ERROR);
        }
        List<BankInfoVo> bankInfoList = Lists.newArrayList();
        supportBankList.getBindCardBankInfoList().forEach(bindCardBankInfo -> {
            bankInfoList.add(BankInfoVo.builder()
                    .transType(oneClickBindCardBankListReq.getTransType().name())
                    .subTransType(bindCardBankInfo.getBindType())
                    .payChannel(bindCardBankInfo.getPayChannel())
                    .cardType(bindCardBankInfo.getCardType())
                    .bankCode(bindCardBankInfo.getBankCode())
                    .bankName(bindCardBankInfo.getBankName())
                    .build());
        });
        return OneClickBindCardBankListResp.builder().bankInfoList(bankInfoList).build();
    }


    /**
     * 一键绑卡申请提交入口
     * @param oneClickBindCardApplyReq
     * @return
     */
    @Override
    public OneClickBindCardApplyResp submitApply(OneClickBindCardApplyReq oneClickBindCardApplyReq) {
        OneClickBindCardContext bindCardContext = getOneClickBindCardContext(oneClickBindCardApplyReq);

        try {
            BizflowResp bizflowResp = null;
            //新流程
            if(configFunctions.checkNewBizFlowByUid(oneClickBindCardApplyReq.getUid())){
                SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                        .bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.ONE_APPLY_V1_0_0))
                        .bizSerial(oneClickBindCardApplyReq.getBizSerial())
                        .facts(Maps.newHashMap())
                        .build();
                bizflowResp = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> {
                    return bindCardContext;
                }).getBizflowResp();
            }else {
                //老流程
                BizFlowReq<OneClickBindCardContext> executeReq = new BizFlowReq<>();
                executeReq.setBizKey(BizFlowConstants.PAYMENTENGINE_ONE_CLICK_BIND_CARD_APPLY_FLOW);
                executeReq.setBizSerial(oneClickBindCardApplyReq.getBizSerial());
                executeReq.setFacts(Maps.newHashMap());
                executeReq.setRequestParam(bindCardContext);
                bizflowResp = bizFlowStatelessClient.runBizFlow(executeReq);
            }

            if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                log.warn("一键绑卡提交流程异常:{}",bizflowResp.getMessage());
                String resultDesc = configFunctions.mappingResultDesc(bizflowResp.getMessage());
                int hbCode = bindCardContext.getHbCode() != null ? bindCardContext.getHbCode() : HBCode.BIZ_FLOW_EXECUTE_ERROR.getCode();
                cardTransService.initAbortByBizSerial(oneClickBindCardApplyReq.getBizSerial(),hbCode,resultDesc);
                return RespUtil.createResp(hbCode,resultDesc,
                        OneClickBindCardApplyResp.builder().transStatus(TransStatus.ABORT.name()).bizSerial(oneClickBindCardApplyReq.getBizSerial()).build());
            }
            return RespUtil.createSuccessResp(bindCardContext.getOneClickBindCardApplyResp());
        } catch (Exception e){
            log.warn("一键绑卡提交业务异常:{}",e.getMessage());
            return RespUtil.createDefalutErrorResp(e.getMessage(),OneClickBindCardApplyResp.builder()
                    .transStatus(TransStatus.ABORT.name()).bizSerial(oneClickBindCardApplyReq.getBizSerial()).build());
        }

    }

    @Override
    public OneClickBindCardResultResp queryResult(OneClickBindCardResultReq oneClickBindCardResultReq) {
        CardTrans cardTrans = cardTransService.getByBizSerial(oneClickBindCardResultReq.getBizSerial());
        if(cardTrans == null){
            throw ExceptionUtils.newServerException(HBCode.RESP_DATA_EMPTY_ERROR);
        }
        if(cardTrans.getTransStatus().isFinishedStatus()){
            return convertResult(cardTrans);
        }
        queryPaymentResult(cardTrans);
        return convertResult(cardTrans);
    }

    private void queryPaymentResult(CardTrans cardTrans) {
        SignLogReq signLogReq = new SignLogReq();
        signLogReq.setPageNum(1);
        signLogReq.setPageSize(1);
        signLogReq.setBizSerial(cardTrans.getTransSerial());
        signLogReq.setUid(cardTrans.getUid());
        signLogReq.setType(cardTrans.getSubTransType());
        SignLogResp signLogResp = paymentValidationClient.getSignLog(signLogReq);
        if(signLogResp == null || CollectionUtils.isEmpty(signLogResp.getRecords())){
            return;
        }
        SignLogBo signLogBo = signLogResp.getRecords().get(0);
        if(!(CommonConst.SUCCESS.equals(signLogBo.getStatus()) || CommonConst.FAILED.equals(signLogBo.getStatus()))){
            return;
        }
        cardTrans.setFinishedAt(DateUtil.getNowDate());
        cardTrans.setCardNo(signLogBo.getCardNo());
        cardTrans.setOuterOrderNo(signLogBo.getThirdPartyMerchSerial());
        cardTrans.setBankName(signLogBo.getBankName());
        cardTrans.setBankMobile(signLogBo.getMobile());
        if(CommonConst.SUCCESS.equals(signLogBo.getStatus())){
            restoreBizFlow(cardTrans);
            return;
        }
        if(CommonConst.FAILED.equals(signLogBo.getStatus())){
            cardTrans.setTransStatus(TransStatus.FAILURE);
            cardTrans.setTransTag(TransTagEnum.SIGN_FAILED);
            cardTrans.setStatusDesc(signLogBo.getThirdPartyResult());
            cardTrans.setHbCode(configFunctions.convert2HBCode(signLogBo.getHbCode(),signLogBo.getThirdPartyResult(), HBCodeType.ONE_CLICK_BIND_CARD));
        }
    }

    private void restoreBizFlow(CardTrans cardTrans) {
        try {
            BizFlowReq req = new BizFlowReq();
            req.setBizKey(BizFlowConstants.PAYMENTENGINE_ONE_CLICK_BIND_CARD_HANDLE_FLOW);
            if(configFunctions.checkManualNotifyFlowByUid(cardTrans.getUid())){
                req.setBizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.ONE_HANDLE_V1_0_0));
                req.setIgnoreNextHandleTime(true);
            }
            req.setBizSerial(cardTrans.getBizSerial());
            bizFlowClient.runBizFlow(req);
        } catch (Exception e){
            log.warn("查询一键绑卡结果拉起bizFlow流程异常,{}",e.getLocalizedMessage());
        }
        CardTrans newCardTrans = cardTransService.getByBizSerial(cardTrans.getBizSerial());
        cardTrans.setTransStatus(newCardTrans.getTransStatus());
        cardTrans.setTransTag(newCardTrans.getTransTag());
        cardTrans.setStatusDesc(newCardTrans.getStatusDesc());
        cardTrans.setHbCode(newCardTrans.getHbCode());
    }

    private OneClickBindCardResultResp convertResult(CardTrans cardTrans) {
        OneClickBindCardResultResp resultResp = new OneClickBindCardResultResp();
        modelMapper.map(cardTrans,resultResp);
        resultResp.setResExtInfo(cardTrans.getExtInfo());
        return resultResp;
    }

    private OneClickBindCardContext getOneClickBindCardContext(OneClickBindCardApplyReq oneClickBindCardApplyReq) {
        return OneClickBindCardContext.builder().uid(oneClickBindCardApplyReq.getUid())
                .bizSerial(oneClickBindCardApplyReq.getBizSerial())
                .oneClickBindCardApplyReq(oneClickBindCardApplyReq)
                .build();
    }

    private BindCardSupportBankListReq buildSupportBankListReq(OneClickBindCardBankListReq oneClickBindCardBankListReq) {
        BindCardSupportBankListReq supportBankListReq = new BindCardSupportBankListReq();
        supportBankListReq.setPayChannel(oneClickBindCardBankListReq.getPayChannel() == null ? PayChannelEnum.BAIDUFULLCARDPAY:oneClickBindCardBankListReq.getPayChannel());
        supportBankListReq.setBindTypeList(CollectionUtils.isEmpty(oneClickBindCardBankListReq.getSubTransTypeList())? Lists.newArrayList(SignCardTypeEnum.ONE_CLICK_BIND) : oneClickBindCardBankListReq.getSubTransTypeList());
        supportBankListReq.setReqExtInfo(oneClickBindCardBankListReq.getReqExtInfo());
        return supportBankListReq;
    }
}

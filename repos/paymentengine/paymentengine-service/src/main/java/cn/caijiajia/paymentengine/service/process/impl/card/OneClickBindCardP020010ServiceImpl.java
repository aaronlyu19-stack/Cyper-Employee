package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bankgateway.common.dto.BindCardViewDto;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.req.BindCardParamsReq;
import cn.caijiajia.payment.common.resp.BindCardParamsResp;
import cn.caijiajia.paymentengine.common.configuration.PaymentEngineConfigFunctions;
import cn.caijiajia.paymentengine.common.configuration.entity.HBCodeConfig;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.HBCodeType;
import cn.caijiajia.paymentengine.domain.bo.card.OneClickBindCardApplyBo;
import cn.caijiajia.paymentengine.domain.context.OneClickBindCardContext;
import cn.caijiajia.paymentengine.feign.impl.BankGateWayFeignClient;
import cn.caijiajia.paymentengine.service.performer.impl.PaymentOnceBindCardPerformerImpl;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.DateUtil;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 获取银行参数
 * @author: wuqingwu
 * @create: 2021/11/05 11:36
 */
@Slf4j
@Process(BizFlowConstants.ONE_CLICK_BIND_CARD_APPLY_NODE_P020010)
public class OneClickBindCardP020010ServiceImpl extends AbstractBizFlowServiceImpl {


    @Autowired
    private PaymentOnceBindCardPerformerImpl paymentOnceBindCardPerformer;

    @Autowired
    private PaymentEngineConfigFunctions configFunctions;

    @Autowired
    private BankGateWayFeignClient bankGateWayFeignClient;

    @Override
    public String getName() {
        return BizFlowConstants.ONE_CLICK_BIND_CARD_APPLY_NODE_P020010;
    }

    @Override
    public ProcessResult process(OneClickBindCardContext oneClickBindCardContext) {
        OneClickBindCardApplyBo oneClickBindCardApplyBo = oneClickBindCardContext.getOneClickBindCardApplyBo();
        if(oneClickBindCardApplyBo.getAssetBank() != null && configFunctions.needFundViewBIndCard(oneClickBindCardApplyBo.getAssetBank(),oneClickBindCardApplyBo.getAssetId())){
            BindCardViewDto bindCardViewDto = queryFundViewUrl(oneClickBindCardApplyBo);
            if(bindCardViewDto == null || StringUtils.isBlank(bindCardViewDto.getBindCardUrl())){
                log.warn("获取资方绑卡视图url响应错误");
                oneClickBindCardContext.setHbCode(HBCode.BIND_CARD_CHANNEL_ERROR.getCode());
                throw PEExceptionUtils.newServerException(HBCode.BIND_CARD_CHANNEL_ERROR);
            }
            oneClickBindCardApplyBo.setBankUrl(bindCardViewDto.getBindCardUrl());
            return createSuccessProcessResult();
        }
        BindCardParamsReq bindCardParamsReq = buildParamsReq(oneClickBindCardApplyBo);
        oneClickBindCardApplyBo.setSubmitAt(DateUtil.getNowDate());
        BindCardParamsResp bindCardParamsResp = paymentOnceBindCardPerformer.getPayParams(bindCardParamsReq);
        if(bindCardParamsResp == null){
            log.warn("payment 获取绑卡申请参数响应错误");
            oneClickBindCardContext.setHbCode(HBCode.GET_BANK_PARAM_ERROR.getCode());
            throw PEExceptionUtils.newServerException(HBCode.GET_BANK_PARAM_ERROR);
        }
        if(bindCardParamsResp.getHbCode() == null || !CommonConst.PAYMWNT_SUCCESS_HB_CODE.equals(bindCardParamsResp.getHbCode())
            || !CommonConst.SUCCESS.equals(bindCardParamsResp.getSubmitStatus())){
            Integer hbCode = configFunctions.convert2HBCode(bindCardParamsResp.getHbCode(),bindCardParamsResp.getMessage(), HBCodeType.ONE_CLICK_BIND_CARD);
            oneClickBindCardContext.setHbCode(hbCode);
            throw PEExceptionUtils.newServerException(hbCode,bindCardParamsResp.getMessage());
        }
        refreshBo(oneClickBindCardApplyBo,bindCardParamsResp);
        return createSuccessProcessResult();
    }


    private void refreshBo(OneClickBindCardApplyBo oneClickBindCardApplyBo, BindCardParamsResp bindCardParamsResp) {
        oneClickBindCardApplyBo.setBankUrl(bindCardParamsResp.getBankUrl());
        oneClickBindCardApplyBo.setBankParams(bindCardParamsResp.getBankParams());
    }

    private BindCardParamsReq buildParamsReq(OneClickBindCardApplyBo oneClickBindCardApplyBo) {
        BindCardParamsReq bindCardParamsReq = new BindCardParamsReq();
        bindCardParamsReq.setBizSerial(oneClickBindCardApplyBo.getTransSerial());
        bindCardParamsReq.setBindType(oneClickBindCardApplyBo.getSubTransType());
        bindCardParamsReq.setPayChannel(oneClickBindCardApplyBo.getPayChannel());
        bindCardParamsReq.setUid(oneClickBindCardApplyBo.getUid());
        bindCardParamsReq.setUserName(oneClickBindCardApplyBo.getUserName());
        bindCardParamsReq.setCertificateType(oneClickBindCardApplyBo.getCertificateType());
        bindCardParamsReq.setCertificateNo(oneClickBindCardApplyBo.getCertificateNo());
        bindCardParamsReq.setBankMobile(oneClickBindCardApplyBo.getBankMobile());
        bindCardParamsReq.setBankCode(oneClickBindCardApplyBo.getBankCode());
        bindCardParamsReq.setCardType(oneClickBindCardApplyBo.getCardType());
        bindCardParamsReq.setPageUrl(oneClickBindCardApplyBo.getPageUrl());
        return bindCardParamsReq;
    }

    private BindCardViewDto queryFundViewUrl(OneClickBindCardApplyBo oneClickBindCardApplyBo) {
        return bankGateWayFeignClient.queryBindCardViewInfo(BindCardViewDto.builder()
                .uid(oneClickBindCardApplyBo.getUid())
                .certificateNo(oneClickBindCardApplyBo.getCertificateNo())
                .certificateType(oneClickBindCardApplyBo.getCertificateType().name())
                .returnUrl(oneClickBindCardApplyBo.getPageUrl())
                .bank(oneClickBindCardApplyBo.getAssetBank().name()).build());

    }

}

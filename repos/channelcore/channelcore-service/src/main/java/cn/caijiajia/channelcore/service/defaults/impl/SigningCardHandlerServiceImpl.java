package cn.caijiajia.channelcore.service.defaults.impl;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.CardSigningInBo;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.BizFlowKey;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.defaults.ISigningCardHandlerService;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Map;
import java.util.UUID;

/**
 * <pre>
 * 签约服务
 * bizflow新流程
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/5
 */
@Slf4j
@Service
public class SigningCardHandlerServiceImpl implements ISigningCardHandlerService {

    @Autowired
    private BizFlowExeService bizFlowExeService;
    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public DefaultResponseBody handle(SigningCardRequest cardRequest) {
        CardSigningInBo inBo = this.convertToBo(cardRequest);
        final String requestNo = inBo.getRequestNo();
        Map<String, Object> params = Maps.newHashMap();
        params.put(BizFact.BIND_CARD_SIGNING.getCode(), Indicator.Y.name());
        params.put(BizFact.CARD_SIGNING_IN_BO.getCode(), inBo);

        BizflowResp bizflowResp = bizFlowExeService.callBackBizFlow(requestNo, params);
        if (bizflowResp == null) {
            if(configsUtil.commonInGray(CommonGraySwitch.SIGN_CARD_SMS,HttpReqContextLocal.getChannel(),null)){
                return handleSync(cardRequest);
            }else {
                return DefaultResponseBody.failure(ChannelBusinessErrorEnum.SINGN_CARD_ERROR);
            }
        }
        Map<String, Object> respFacts = bizflowResp.getFacts();
        String bindCardSignResult = FactsUtils.getFactsString(respFacts, BizFact.BIND_CARD_SIGN_RESULT.getCode(), Indicator.N.name());
        String bindCardSignError = FactsUtils.getFactsString(respFacts, BizFact.BIND_CARD_SIGN_ERROR.getCode());
        if (!Indicator.Y.name().equals(bindCardSignResult)) {
            ChannelBusinessErrorEnum businessErrorEnum = Arrays.stream(ChannelBusinessErrorEnum.values())
                    .filter(it -> it.getCode().equals(bindCardSignError)).findFirst().orElse(ChannelBusinessErrorEnum.SINGN_CARD_ERROR);
            return DefaultResponseBody.failure(businessErrorEnum);
        }
        return DefaultResponseBody.success();
    }

    @Override
    public DefaultResponseBody handleSync(SigningCardRequest cardRequest) {
        if(configsUtil.commonInGray(CommonGraySwitch.SIGN_CARD_SMS,HttpReqContextLocal.getChannel(),null)){
            cardRequest.setRequestNo(UUID.randomUUID().toString());
        }
        CardSigningInBo inBo = this.convertToBo(cardRequest);
        final String requestNo = inBo.getRequestNo();
        Map<String, Object> params = Maps.newHashMap();
        params.put(BizFact.CARD_SIGNING_IN_BO.getCode(), inBo);
        final String bizKey = BizFlowKey.SIGN_CARD_PROCESS.getBizKey();
        BizflowResp bizflowResp = bizFlowExeService.runBizFlow(bizKey, requestNo, BizContext.builder().cardSigningInBo(inBo).build(), params);
        if (bizflowResp == null) {
            return DefaultResponseBody.failure(ChannelBusinessErrorEnum.SINGN_CARD_ERROR);
        }
        Map<String, Object> respFacts = bizflowResp.getFacts();
        String bindCardSignResult = FactsUtils.getFactsString(respFacts, BizFact.BIND_CARD_SIGN_RESULT.getCode(), Indicator.N.name());
        String bindCardSignError = FactsUtils.getFactsString(respFacts, BizFact.BIND_CARD_SIGN_ERROR.getCode());
        if (!Indicator.Y.name().equals(bindCardSignResult)) {
            ChannelBusinessErrorEnum businessErrorEnum = Arrays.stream(ChannelBusinessErrorEnum.values())
                    .filter(it -> it.getCode().equals(bindCardSignError)).findFirst().orElse(ChannelBusinessErrorEnum.SINGN_CARD_ERROR);
            return DefaultResponseBody.failure(businessErrorEnum);
        }
        return DefaultResponseBody.success();
    }

    private CardSigningInBo convertToBo(SigningCardRequest cardRequest) {
        CardSigningInBo inBo = new CardSigningInBo();
        inBo.setUserId(cardRequest.getUserId());
        inBo.setCardNo(cardRequest.getCardNo());
        inBo.setChannel(HttpReqContextLocal.getChannel());
        inBo.setRequestNo(cardRequest.getRequestNo());
        inBo.setSeqNo(cardRequest.getSeqNo());
        inBo.setVerifyCode(cardRequest.getVerifyCode());
        inBo.setThirdOrderNo(cardRequest.getThirdOrderNo());
        inBo.setRepaySerial(cardRequest.getRepaySerial());
        return inBo;
    }
}

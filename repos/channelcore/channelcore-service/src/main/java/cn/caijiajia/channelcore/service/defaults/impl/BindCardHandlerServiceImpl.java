package cn.caijiajia.channelcore.service.defaults.impl;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeInBo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.common.account.IAccountService;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.BizFlowKey;
import cn.caijiajia.channelcore.service.consts.CertificateType;
import cn.caijiajia.channelcore.service.defaults.IBindCardHandlerService;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.localized.BindCardLocalService;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * <pre>
 * 绑卡服务
 * bizflow新流程
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/5
 */
@Slf4j
@Service
public class BindCardHandlerServiceImpl implements IBindCardHandlerService {

    @Resource
    private UserInfoLocalService userInfoLocalService;
    @Resource
    private BindCardLocalService bindCardLocalService;
    @Resource
    private IAccountService accountService;
    @Autowired
    private BizFlowExeService bizFlowExeService;
    @Autowired
    private LendTrackingService lendTrackingService;

    @Override
    public BindCardResponse handle(BindCardRequest request) {
        String channel = HttpReqContextLocal.getChannel();
        log.info("绑卡功能->渠道:{}请求参数:{}", channel, JSONObject.toJSON(request));
        // 幂等校验
        BindCard card = bindCardLocalService.getCardBySerial(channel, null, request.getRequestNo());
        PreconditionUtil.checkArgument(null == card, () -> new ServiceException(ChannelBusinessErrorEnum.REQUEST_NO_REPEAT.getCode(), ChannelBusinessErrorEnum.REQUEST_NO_REPEAT.getMsg()));
        // 构建绑卡对象
        BindCardInBo cardInBo = this.convertToDo(request);

        //获取 loanLifeToken
        String loanLifeToken = lendTrackingService.trackingInit(cardInBo.getUid(), cardInBo.getChannel(), LendBizActionCode.TRADE_APILEND_CARD);
        cardInBo.setLoanLifeToken(loanLifeToken);

        //执行bzflow并埋点
        BizflowResp<BizContext> bizFlowResp = lendTrackingService.tracking(Pair.of(request, cardInBo), this::runBizFlow,
                LendBizActionCode.TRADE_APILEND_CARD,
                cardInBo.getUid(), channel,loanLifeToken);

        // 处理绑卡响应
        if (null == bizFlowResp) {
            BindCardResponse response = new BindCardResponse();
            response.setResult(RespChannelCoreCode.STATUS_F.getCode());
            response.setReasonCode(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode());
            response.setReasonMsg(ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg());
            return response;
        }

        Map<String, Object> facts = bizFlowResp.getFacts();
        String bindCardResult = FactsUtils.getFactsString(facts, BizFact.BIND_CARD_RESULT.getCode(), Indicator.N.name());
        if (Indicator.N.name().equals(bindCardResult)) {
            String errorCode = FactsUtils.getFactsString(facts, "errorCode");
            String bindCardSignError = FactsUtils.getFactsString(facts, BizFact.BIND_CARD_SIGN_ERROR.getCode(), errorCode);
            String errorMsg = FactsUtils.getFactsString(facts, "errorMsg");
            BindCardResponse response = new BindCardResponse();
            response.setResult(RespChannelCoreCode.STATUS_F.getCode());
            response.setReasonCode(bindCardSignError);
            response.setReasonMsg(errorMsg);
            if (ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode().equals(response.getReasonCode())) {
                response.setSignStatus("Y");
            } else {
                response.setSignStatus("N");
            }
            return response;
        }
        BindCardResponse response = new BindCardResponse();
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        response.setSignStatus("N");
        response.setUserId(request.getUserId());
        response.setSeqNo((String) facts.get("seqNo"));
        return response;
    }

    private BizflowResp<BizContext> runBizFlow(Pair<BindCardRequest,BindCardInBo> runParams){
        String channel = HttpReqContextLocal.getChannel();
        BindCardRequest request = runParams.getLeft();
        BindCardInBo cardInBo = runParams.getRight();

        // 构建上下文参数
        Map<String, Object> params = Maps.newHashMap();
        params.put("userId", request.getUserId());
        String mobile = request.getMobile();
        if (StringUtils.isNotBlank(mobile)) {
            params.put("mobile", mobile);
            params.put("mobilemd5", DigestUtils.md5Hex(mobile).toUpperCase());
        }
        params.put("cardType", request.getCardType());
        params.put("channel", channel);
        params.put("businessType", cardInBo.getBusinessType());
        return bizFlowExeService.runBizFlow(BizFlowKey.BIND_CARD_MAIN_PROCESS.getBizKey(), request.getRequestNo(), BizContext.builder().bindCardInBo(cardInBo).build(), params);
    }

    private BindCardInBo convertToDo(BindCardRequest cardRequest) {
        String cuid = cardRequest.getUserId();
        String channel = HttpReqContextLocal.getChannel();
        UserInfo userInfo = userInfoLocalService.getUserByCuidAndChannel(cuid, channel);
        PreconditionUtil.checkArgument(null != userInfo, () -> new ServiceException(ChannelBusinessErrorEnum.ACCOUNT_NOT_EXIST.getCode(), ChannelBusinessErrorEnum.ACCOUNT_NOT_EXIST.getMsg()));

        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, userInfo.getUid());
        BindCardInBo cardInBo = BindCardInBo.builder()
                .serial(cardRequest.getRequestNo())
                .cuid(cuid)
                .uid(userInfo.getUid())
                .cardNo(cardRequest.getBankCard())
                .name(cardRequest.getUserName())
                .mobile(cardRequest.getUserMobile())
                .channel(channel)
                .cardType(cardRequest.getCardType())
                /* 信用卡额度，单位为分，储蓄卡不需要传 */
                .creditLimit(cardRequest.getCardLimit())
                .certificateNo(cardRequest.getIdNumber())
                .certificateType(CertificateType.ID_CARD.name())
                .bankCode(cardRequest.getBankNo())
                .bankName(cardRequest.getBankName())
                .bankAddress(cardRequest.getBankAddress())
                .assetBank(cardRequest.getAssetBank())
                .assetId(cardRequest.getAssetId())
                .build();

        //支持差异层自定义输入businessType
        if (StringUtils.isNotBlank(cardRequest.getBusinessType())) {
            cardInBo.setBusinessType(cardRequest.getBusinessType());
        } else {
            //根据uid获取业务类型
            UserTradBusineTypeOutBo userTradBusineTypeOutBo = accountService.routeTradBusType(UserTradBusineTypeInBo.builder().uid(userInfo.getUid()).channel(channel).build());
            if (userTradBusineTypeOutBo != null) {
                cardInBo.setBusinessType(userTradBusineTypeOutBo.getBusineType());
                //轻资产单独设置assetBank
                if (ApiBusinessTypeEnum.API_LIGHT.name().equals(cardInBo.getBusinessType())) {
                    log.info("bind card route API_LIGHT by requestNo {} and uid {} and channel {}", cardRequest.getRequestNo(), userInfo.getUid(), channel);
                    cardInBo.setAssetBank(userTradBusineTypeOutBo.getLightAssetChannel());
                    cardInBo.setAssetId(userTradBusineTypeOutBo.getAssetId());
                }
            }
        }
        return cardInBo;
    }
}

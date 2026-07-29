package cn.caijiajia.channelcore.difference.defaults.handle.card;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeInBo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.common.account.IAccountService;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.consts.CertificateType;
import cn.caijiajia.channelcore.service.defaults.IBindCardHandlerService;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.localized.BindCardLocalService;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * @author xun.wang
 * @description BindCardHandlerService
 * @date 2020/7/17 11:21 上午
 */
@RestFulHandler(name = "bindCard", describe = "【接口】绑卡接口")
public class BindCardHandlerService extends AbsRestFulHandlerService<BindCardRequest, BindCardResponse> {

    @Resource
    private UserInfoLocalService userInfoLocalService;
    @Resource
    private IBindCardService bindCardService;
    @Resource
    private BindCardLocalService bindCardLocalService;
    @Resource
    private IAccountService accountService;
    @Resource
    private IUserService userService;
    @Autowired
    private IBindCardHandlerService bindCardHandlerService;
    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private LendTrackingService lendTrackingService;

    @Override
    public void verifyParameter(BindCardRequest request) throws BizException {
        if (StringUtils.equals(CardType.CREDIT.name(), request.getCardType())) {
            Integer cardLimit = request.getCardLimit();
            if (null == cardLimit || cardLimit.intValue() <= 0) {
                throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "信用卡额度不能为空");
            }
        }
    }


    @Override
    public BindCardResponse handle(BindCardRequest request) throws ServiceException {
        String channel = HttpReqContextLocal.getChannel();
        String key = "CC:UA:bindCard:" + request.getBankCard() + channel;
        try {
            distributedLock.lock(key);
            logger.info("######绑卡:{}" , key);
            return this.process(request);
        } catch (Exception e) {
            logger.error("处理发生错误:bindCard:" + key, e);
            throw e;
        } finally {
            distributedLock.unlock(key);
        }
    }

    private BindCardResponse process(BindCardRequest request) {
        String channel = HttpReqContextLocal.getChannel();
        if (SystemChannel.contain(channel)) {
            return bindCardHandlerService.handle(request);
        }

        logger.info("绑卡功能->渠道:{}请求参数:{}", channel, JSONObject.toJSON(request));
        BindCard card = bindCardLocalService.getCardBySerial(channel, null, request.getRequestNo());
        if (null != card) {
            throw new ServiceException(ChannelBusinessErrorEnum.REQUEST_NO_REPEAT.getCode(),
                    ChannelBusinessErrorEnum.REQUEST_NO_REPEAT.getMsg());
        }
        BindCardInBo cardInBo = (BindCardInBo) convertToDo(request);

        String loanLifeToken = lendTrackingService.trackingInit(cardInBo.getUid(), cardInBo.getChannel(), LendBizActionCode.TRADE_APILEND_CARD);
        cardInBo.setLoanLifeToken(loanLifeToken);

        //执行bzflow并埋点
        BizflowResp bizflowResp = lendTrackingService.tracking(Pair.of(request, cardInBo), this::startBindCardBizFlow,
                LendBizActionCode.TRADE_APILEND_CARD,
                cardInBo.getUid(), channel,loanLifeToken);

        if (null == bizflowResp) {
            BindCardResponse response = new BindCardResponse();
            response.setResult(RespChannelCoreCode.STATUS_F.getCode());
            response.setReasonCode(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode());
            response.setReasonMsg(ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg());
            return response;
        }
        if (BizFlowStatus.SUCCESS != bizflowResp.getResult()) {
            BindCardResponse response = new BindCardResponse();
            response.setResult(RespChannelCoreCode.STATUS_F.getCode());
            response.setReasonCode((String) bizflowResp.getFacts().get("errorCode"));
            response.setReasonMsg((String) bizflowResp.getFacts().get("errorMsg"));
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
        response.setSeqNo((String) bizflowResp.getFacts().get("seqNo"));
        return response;
    }

    private BizflowResp startBindCardBizFlow(Pair<BindCardRequest,BindCardInBo> runParams){
        String channel = HttpReqContextLocal.getChannel();
        BindCardRequest request = runParams.getLeft();
        BindCardInBo cardInBo = runParams.getRight();

        Map<String, Object> facts = Maps.newHashMap();
        facts.put("userId", request.getUserId());
        String mobile = request.getMobile();
        if (StringUtils.isNotBlank(mobile)) {
            facts.put("mobile", mobile);
            facts.put("mobilemd5", DigestUtils.md5Hex(mobile).toUpperCase());
        }
        facts.put("cardType", request.getCardType());

        facts.put("bindCardInBo", cardInBo);
        facts.put("channel", channel);
        facts.put("businessType", cardInBo.getBusinessType());
        return bindCardService.startBindCardBizFlow(channel, facts,
                BizContext.builder().bindCardInBo(cardInBo).bindCardRequest(request).build());
    }

    @Override
    public Object convertToDo(Request request) {
        BindCardRequest cardRequest = (BindCardRequest) request;
        String cuid = cardRequest.getUserId();
        String channel = HttpReqContextLocal.getChannel();
        UserInfo userInfo = userInfoLocalService.getUserByCuidAndChannel(cuid, channel);
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
                Optional.ofNullable(userInfo).map(UserInfo::getUid).orElse(""));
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
                    cardInBo.setAssetBank(userTradBusineTypeOutBo.getLightAssetChannel());
                    cardInBo.setAssetId(userTradBusineTypeOutBo.getAssetId());
                }
            }
        }


        return cardInBo;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }

    /**
     * 校验信用卡还款日 1-31日
     **/
    private void verifyDate(String date) {
        try {
            if (Integer.parseInt(date) > 0 && Integer.parseInt(date) < 32) {

            } else {
                throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "信用卡还款日应为1-31日");
            }
            ;
        } catch (NumberFormatException e) {
            logger.error("信用卡还款日应为1-31日,date is {}", date, e);
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "信用卡还款日应为1-31日");
        }
    }

    static final Pattern pattern = Pattern.compile("^[-\\+]?[\\d]*$");

    /**
     * 信用卡额度 整数
     **/
    private void isInteger(String str) {
        if (!pattern.matcher(str).matches()) {
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "信用卡额度应为整数");
        }
    }
}

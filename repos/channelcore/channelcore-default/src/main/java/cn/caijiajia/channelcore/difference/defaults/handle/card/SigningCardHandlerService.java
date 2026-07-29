package cn.caijiajia.channelcore.difference.defaults.handle.card;

import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.constants.enums.TrackingStatus;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.TrackingBo;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.card.CardSigningInBo;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.LendScene;
import cn.caijiajia.channelcore.service.defaults.ISigningCardHandlerService;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.localized.BindCardLocalService;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

/**
 * @author xun.wang
 * @description BindCardHandlerService
 * @date 2020/7/17 11:21 上午
 */
@Slf4j
@RestFulHandler(name = "signingCard", describe = "【接口】银行卡签约验证接口")
public class SigningCardHandlerService extends AbsRestFulHandlerService<SigningCardRequest, DefaultResponseBody> {
    @Resource
    private IBindCardService bindCardService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private UserInfoLocalService userInfoLocalService;
    @Autowired
    private ISigningCardHandlerService signingCardHandlerService;
    @Autowired
    private LendTrackingService lendTrackingService;
    @Resource
    private BindCardLocalService bindCardLocalService;
    @Autowired
    private SigningCardWithoutUidHandlerService signingCardWithoutUidHandlerService;

    @Override
    public void verifyParameter(SigningCardRequest request) throws BizException {
        // 预借款绑卡验证
        BindCard card = bindCardLocalService.getCardBySerial(HttpReqContextLocal.getChannel(), request.getUserId(), request.getRequestNo());
        if (card != null && LendScene.PRE_LEND.name().equals(card.getLendScene())) {
            request.setSigningCardWithoutUid(Indicator.Y);
            signingCardWithoutUidHandlerService.verifyParameter(request);
        }
    }

    @Override
    public DefaultResponseBody handle(SigningCardRequest cardRequest) throws ServiceException {
        // 无uid绑卡验证
        if (Indicator.Y.equals(cardRequest.getSigningCardWithoutUid())) {
            return signingCardWithoutUidHandlerService.handle(cardRequest);
        }
        logger.info("短信卡签约请求参数:{}", JSONObject.toJSON(cardRequest));
        CardSigningInBo inBo=convertToBo(cardRequest);
        String channel =inBo.getChannel();
        String cuid = inBo.getUserId();
        if (SystemChannel.contain(channel)) {
            return signingCardHandlerService.handle(cardRequest);
        }

        UserInfo userInfo = userInfoLocalService.getUserByCuidAndChannel(cuid, channel);
        boolean result;
        if (userInfo != null && configsUtil.inCardSignGrayNew(channel, userInfo.getUid())) {
            log.info("sendCardSigningCode switch to V2 by uid {} and channel {}", userInfo.getUid(), channel);

            //绑卡验签并埋点
            result = lendTrackingService.tracking(inBo, bindCardService::cardSigningV2,
                    LendBizActionCode.TRADE_APILEND_CARD_SIGN,
                    userInfo.getUid(),channel,
                    this::judgeResult,inBo.getLoanLifeToken());
        } else {
            result = bindCardService.cardSigning(inBo);
        }
        DefaultResponseBody response=null;
        if(result){
            response=DefaultResponseBody.success();
        }else{
            response=DefaultResponseBody.failure(ChannelBusinessErrorEnum.SINGN_CARD_ERROR);
        }
        return response;
    }

    private TrackingBo judgeResult(boolean result) {
        return BooleanUtils.isFalse(result)?new TrackingBo().setStatus(TrackingStatus.FAIL):null;
    }

    private CardSigningInBo convertToBo(SigningCardRequest cardRequest){
        CardSigningInBo inBo=new CardSigningInBo();
        inBo.setUserId(cardRequest.getUserId());
        inBo.setCardNo(cardRequest.getCardNo());
        inBo.setChannel(HttpReqContextLocal.getChannel());
        inBo.setRequestNo(cardRequest.getRequestNo());
        inBo.setSeqNo(cardRequest.getSeqNo());
        inBo.setVerifyCode(cardRequest.getVerifyCode());
        return inBo;
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }
}

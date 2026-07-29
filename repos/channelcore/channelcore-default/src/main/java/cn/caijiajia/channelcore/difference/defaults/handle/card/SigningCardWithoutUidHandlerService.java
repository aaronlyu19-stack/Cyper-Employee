package cn.caijiajia.channelcore.difference.defaults.handle.card;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.card.CardSigningInBo;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * 无uid银行卡签约验证接口
 *
 * @author wangtaotao
 * @date 2025/5/21
 */
@Slf4j
@RestFulHandler(name = "signingCardWithoutUid", describe = "【接口】无uid银行卡签约验证接口")
public class SigningCardWithoutUidHandlerService extends AbsRestFulHandlerService<SigningCardRequest, DefaultResponseBody> {
    @Resource
    private IBindCardService bindCardService;

    @Override
    public void verifyParameter(SigningCardRequest request) throws BizException {

    }

    @Override
    public DefaultResponseBody handle(SigningCardRequest cardRequest) throws ServiceException {
        logger.info("无uid短信卡签约请求参数:{}", JSONObject.toJSON(cardRequest));
        // 绑卡验证签约
        CardSigningInBo inBo = convertToBo(cardRequest);
        try {
            boolean result = bindCardService.cardSigningWithoutUid(inBo);
            // 响应
            return result ? DefaultResponseBody.success() : DefaultResponseBody.failure(ChannelBusinessErrorEnum.SINGN_CARD_ERROR);
        } catch (Exception e) {
            logger.error("处理发生错误:signingCardWithoutUid:", e);
            if (e instanceof ServiceException) {
                ServiceException se = (ServiceException) e;
                return DefaultResponseBody.failure(se.getErrorCode(), se.getErrorMessage());
            }
            return DefaultResponseBody.failure(ChannelBusinessErrorEnum.SINGN_CARD_ERROR);
        }
    }

    private CardSigningInBo convertToBo(SigningCardRequest cardRequest) {
        CardSigningInBo inBo = new CardSigningInBo();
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

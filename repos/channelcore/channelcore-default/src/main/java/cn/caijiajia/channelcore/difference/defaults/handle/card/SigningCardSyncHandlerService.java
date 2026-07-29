package cn.caijiajia.channelcore.difference.defaults.handle.card;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.consts.LendScene;
import cn.caijiajia.channelcore.service.defaults.ISigningCardHandlerService;
import cn.caijiajia.channelcore.service.localized.BindCardLocalService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

/**
 * 银行卡同步签约验证接口
 *
 * @author wangtaotao
 */
@Slf4j
@RestFulHandler(name = "signingCardSync", describe = "【接口】银行卡同步签约验证接口")
public class SigningCardSyncHandlerService extends AbsRestFulHandlerService<SigningCardRequest, DefaultResponseBody> {
    @Autowired
    private ISigningCardHandlerService signingCardHandlerService;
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
        logger.info("短信卡同步签约请求参数:{}", JSONObject.toJSON(cardRequest));
        return signingCardHandlerService.handleSync(cardRequest);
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

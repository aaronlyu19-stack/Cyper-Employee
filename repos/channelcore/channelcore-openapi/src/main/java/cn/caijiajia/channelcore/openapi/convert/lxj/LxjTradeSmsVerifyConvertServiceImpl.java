package cn.caijiajia.channelcore.openapi.convert.lxj;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


/**
 * <pre>
 * 乐享借交易短信验证
 * </pre>
 */
@Service
public class LxjTradeSmsVerifyConvertServiceImpl implements IConvertService {
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;

    @Override
    public String scene() {
        return RouteKey.TRADE_SMS_VERIFY;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        SigningCardRequest signingCardRequest = (SigningCardRequest) requestBody;
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);

        BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndSignStatus(channel, signingCardRequest.getUserId(), CardSignStatusEnum.N.name());
        PreconditionUtil.checkArgument(bindCard != null, () -> new ParamCheckException("未找到记录!"));

        // 获取绑卡信息
        signingCardRequest.setRequestNo(bindCard.getSerial());
        signingCardRequest.setThirdOrderNo(bindCard.getThirdOrderNo());
        signingCardRequest.setCardId(bindCard.getBankCardNo());
        return signingCardRequest;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        return resp;
    }

    @Override
    public String channel() {
        return SystemConstant.LXJ_ROUTENAME;
    }
}

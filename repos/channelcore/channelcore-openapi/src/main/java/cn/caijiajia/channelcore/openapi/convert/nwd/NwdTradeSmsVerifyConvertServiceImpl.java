package cn.caijiajia.channelcore.openapi.convert.nwd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdResCode;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdSigningCardStatus;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdSigningCardResponse;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


/**
 * <pre>
 * 你我贷交易短信验证
 * </pre>
 *
 * @author wangtaotao
 */
@Service
public class NwdTradeSmsVerifyConvertServiceImpl extends NwdBaseConvertService<NwdSigningCardResponse> implements IConvertService {
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public String scene() {
        return RouteKey.TRADE_SMS_VERIFY;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        SigningCardRequest signingCardRequest = (SigningCardRequest) requestBody;
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);

        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(signingCardRequest.getApplyNo(),channel);
        PreconditionUtil.checkArgument(userApply != null, () -> new ParamCheckException("credit Illegal"));
        signingCardRequest.setUserId(userApply.getCuid());

        BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndSignStatus(channel, signingCardRequest.getUserId(), CardSignStatusEnum.N.name());
        PreconditionUtil.checkArgument(bindCard != null, () -> new ParamCheckException("未找到记录!"));

        // 获取绑卡信息
        signingCardRequest.setRequestNo(bindCard.getSerial());
        signingCardRequest.setThirdOrderNo(bindCard.getThirdOrderNo());
        signingCardRequest.setCardNo(bindCard.getBankCardNo());
        return signingCardRequest;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        return resp;
    }

    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        if (throwable instanceof ParamCheckException) {
            ParamCheckException ex = (ParamCheckException) throwable;
            return super.error(NwdResCode.PARAM_ERROR, ex.getErrorMessage());
        }
        String errorMessage = super.exceptionMsgConvert(throwable, NwdSigningCardStatus.TRADE_SIGN_CARD_ERROR.getMsg());
        if (StringUtils.isNotBlank(errorMessage)) {
            return super.success(NwdSigningCardResponse.builder()
                    .status(NwdSigningCardStatus.TRADE_SIGN_CARD_ERROR.getCode())
                    .desc(errorMessage)
                    .build());
        }
        return null;
    }
}

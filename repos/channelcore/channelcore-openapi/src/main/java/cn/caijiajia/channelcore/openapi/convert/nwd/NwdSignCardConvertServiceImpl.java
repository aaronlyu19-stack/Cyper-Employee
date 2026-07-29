package cn.caijiajia.channelcore.openapi.convert.nwd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdResCode;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdSigningCardStatus;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdSigningCardResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;



/**
 * <pre>
 * 你我贷绑卡签约
 * </pre>
 *
 * @author wangtaotao
 */
@Service("nwdSignCardConvertServiceImpl")
public class NwdSignCardConvertServiceImpl extends NwdBaseConvertService<NwdSigningCardResponse> implements IConvertService {

    @Override
    public String scene() {
        return RouteKey.SIGNING_CARD;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        return resp;
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        if (throwable instanceof ParamCheckException) {
            ParamCheckException ex = (ParamCheckException) throwable;
            return super.error(NwdResCode.PARAM_ERROR, ex.getErrorMessage());
        }
        SigningCardRequest signingCardRequest = (SigningCardRequest) request;
        String errorMessage = super.exceptionMsgConvert(throwable, NwdSigningCardStatus.CARD_ERROR.getMsg());
        if (StringUtils.isNotBlank(errorMessage)) {
            final NwdSigningCardResponse signingCardResponse = NwdSigningCardResponse.builder()
                    .status(NwdSigningCardStatus.CARD_ERROR.getCode())
                    .desc(errorMessage)
                    .needSms(true)
                    .signNo(signingCardRequest.getRequestNo())
                    .build();
            return super.success(signingCardResponse);
        }
        return null;
    }

    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }
}

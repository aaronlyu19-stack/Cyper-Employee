package cn.caijiajia.channelcore.openapi.convert.dxm.card;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmBindCardFailCode;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.convert.dxm.DxmBaseConvertService;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmSigningCardResp;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;


/**
 * <pre>
 * 小赢卡贷绑卡
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class DxmSignCardConvertServiceImpl extends DxmBaseConvertService implements IConvertService {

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
        SigningCardRequest signingCardRequest = (SigningCardRequest) request;
        DxmSigningCardResp signingCardResp = DxmSigningCardResp.builder()
                .bindStatus(1)
                .bindId(signingCardRequest.getRequestNo())
                .build();

        if (!RespChannelCoreCode.STATUS_S.getCode().equals(responseBody.getResult())) {
            signingCardResp.setBindStatus(2);
            signingCardResp.setFailCode(DxmBindCardFailCode.B0003.name());
            signingCardResp.setFailReason(DxmBindCardFailCode.B0003.getMsg());
        }
        return super.success(signingCardResp);
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        String errorMessage = throwable.getMessage();
        DxmResCode resCode = DxmResCode.WRONG_ERROR;
        if (throwable instanceof ParamCheckException) {
            resCode = DxmResCode.ARG_ERROR;
            errorMessage = StringUtils.replace(errorMessage, "必填！", "");
        }
        return super.error(resCode,errorMessage);
    }

    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }
}

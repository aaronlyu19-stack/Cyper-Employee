package cn.caijiajia.channelcore.openapi.convert.nwd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdCreditStatus;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdResCode;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdQueryCreditResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Optional;


/**
 * <pre>
 * 你我贷用户进件结果查询
 * </pre>
 */
@Service("nwdQueryCreditConvertServiceImpl")
public class NwdQueryCreditConvertServiceImpl extends NwdBaseConvertService<NwdQueryCreditResponse> implements IConvertService {

    @Override
    public String scene() {
        return RouteKey.QUERY_CREDIT;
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
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            // 授信处理中
            if (ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.getCode().equals(se.getErrorCode())) {
                final NwdQueryCreditResponse creditResponse = NwdQueryCreditResponse.builder()
                        .bizCode(NwdCreditStatus.AUDITING.getCode())
                        .desc(NwdCreditStatus.AUDITING.getMsg())
                        .build();
                return super.success(creditResponse);
            }
        }
        return IConvertService.super.exceptionConvert(throwable, request);
    }

    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }
}

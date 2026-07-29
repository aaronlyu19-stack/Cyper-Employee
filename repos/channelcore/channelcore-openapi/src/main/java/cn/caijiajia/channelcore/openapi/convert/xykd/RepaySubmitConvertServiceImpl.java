package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.xykd.ResCode;
import com.alibaba.fastjson.JSONPath;
import org.springframework.stereotype.Service;

/**
 * @author wuxiaoxing
 * @date 2023/6/14 14:58
 */
@Service("xykdRepaySubmitConvertServiceImpl")
public class RepaySubmitConvertServiceImpl extends BaseConvertService implements IConvertService {

    @Override
    public String scene() {
        return RouteKey.REPAY_SUBMIT;
    }

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        RepaySubmitRequest repaySubmitRequest = (RepaySubmitRequest) request;
        JSONPath.set(resp,"$.content.data.repayNo",repaySubmitRequest.getRepaymentId());
        return resp;
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            String errorCode = ex.getErrorCode();
            String errorMessage = ex.getErrorMessage();
            if (ChannelBusinessErrorEnum.BIND_CARD_SIGN_ERR.getCode().equals(errorCode)) {
                return super.error(ResCode.VCODE_CHECK_ERROR,errorMessage);
            }
            return super.bizError(errorMessage);
        }
        return null;
    }
}

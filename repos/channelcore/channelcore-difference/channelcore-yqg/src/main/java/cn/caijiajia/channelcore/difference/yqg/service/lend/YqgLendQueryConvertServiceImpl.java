package cn.caijiajia.channelcore.difference.yqg.service.lend;

import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgResponseEnum;
import cn.caijiajia.channelcore.difference.yqg.entity.YqgResponse;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;


/**
 * @author wuxiaoxing
 * @date 2023/5/23 13:46
 */
@Service
public class YqgLendQueryConvertServiceImpl implements IConvertService {
    @Override
    public String scene() {
        return YqgMethods.LEND_QUERY.getRouteKey();
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        LendQueryRequest lendQueryRequest = (LendQueryRequest) requestBody;
        if(StringUtils.isEmpty(lendQueryRequest.getUserId())){
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        return resp;
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        return YqgResponse.builder().code(YqgResponseEnum.LEND_ERROR_CODE.getCode()).message(throwable.getMessage()).build();
    }

    @Override
    public String channel() {
        return SystemConstant.YQG_ROUTENAME;
    }
}

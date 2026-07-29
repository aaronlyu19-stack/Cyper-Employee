package cn.caijiajia.channelcore.difference.yqg.service.lend;

import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgResponseEnum;
import cn.caijiajia.channelcore.difference.yqg.entity.YqgResponse;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendListQueryRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;


/**
 * 借款结果查询转换器-洋钱罐
 *
 * @author wangtaotao
 * @date 2023/5/23 13:46
 */
@Service
public class YqgLendListQueryConvertServiceImpl implements IConvertService {

    @Override
    public String scene() {
        return YqgMethods.LEND_LIST_QUERY.getRouteKey();
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        LendListQueryRequest lendListQueryRequest = (LendListQueryRequest) requestBody;
        if (StringUtils.isEmpty(lendListQueryRequest.getUserId())) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getMsg());
        }
        lendListQueryRequest.setStatusList(Lists.newArrayList(LendOrderStatusEnum.LEND_SUCCESS.name(), LendOrderStatusEnum.PAY_OFF.name(), LendOrderStatusEnum.EXCEED.name()));
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        return resp;
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        return YqgResponse.builder().code(YqgResponseEnum.ILLEGAL_ARGS_ERROR.getCode()).message(throwable.getMessage()).build();
    }

    @Override
    public String channel() {
        return SystemConstant.YQG_ROUTENAME;
    }
}

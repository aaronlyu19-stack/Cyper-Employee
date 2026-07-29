package cn.caijiajia.channelcore.difference.yqg.service.repay;

import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgResponseEnum;
import cn.caijiajia.channelcore.difference.yqg.entity.YqgResponse;
import cn.caijiajia.channelcore.difference.yqg.entity.repay.YqgRepaySubmitResponse;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;


/**
 * @author wuxiaoxing
 * @date 2023/5/23 13:46
 */
@Service
public class YqgRepaySubmitConvertServiceImpl implements IConvertService {

    @Override
    public String scene() {
        return YqgMethods.REPAY_SUBMIT.getRouteKey();
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        RepaySubmitRequest repaySubmitRequest = (RepaySubmitRequest) requestBody;
        if(StringUtils.isEmpty(repaySubmitRequest.getUserId())){
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        if(StringUtils.isEmpty(repaySubmitRequest.getCardNo())){
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_BIND.getCode(),
                    ChannelBusinessErrorEnum.CARD_NOT_BIND.getMsg());
        }
        repaySubmitRequest.setExtInfo(JSON.toJSONString(repaySubmitRequest));
        return repaySubmitRequest;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        return resp;
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            String errorCode = ex.getErrorCode();
            if (ChannelBusinessErrorEnum.BIND_CARD_NEED_SIGN.getCode().equals(errorCode)) {
                String seqNo = (String) HttpReqContextLocal.get().getArguments().get("seqNo");
                return YqgRepaySubmitResponse.builder()
                        .codeVerifyNo(seqNo)
                        .build();
            }
        }
        return YqgResponse.builder().code(YqgResponseEnum.REPAY_ERROR_CODE.getCode()).message(throwable.getMessage()).build();
    }

    @Override
    public String channel() {
        return SystemConstant.YQG_ROUTENAME;
    }
}

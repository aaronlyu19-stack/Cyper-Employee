package cn.caijiajia.channelcore.difference.yqg.service.credit;

import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.constants.credit.CreditStatus;
import cn.caijiajia.channelcore.difference.yqg.entity.credit.YqgQueryCreditResponse;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.*;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.utils.DateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;


/**
 * <pre>
 * 洋钱罐用户进件
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class YqgQueryCreditConvertServiceImpl implements IConvertService {

    @Autowired
    private YqgCreditService yqgCreditService;

    @Override
    public String scene() {
        return YqgMethods.QUERY_CREDIT.getRouteKey();
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        QueryCreditRequest queryCreditRequest = (QueryCreditRequest) request;
        QueryCreditResponse queryCreditResponse = (QueryCreditResponse) responseBody;
        return yqgCreditService.queryCredit(queryCreditRequest.getApplyNo(), queryCreditResponse);
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        QueryCreditRequest queryCreditRequest = (QueryCreditRequest) request;
        // 授信处理中
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.getCode().equals(se.getErrorCode())) {
                return YqgQueryCreditResponse.builder()
                        .creditNo(queryCreditRequest.getApplyNo())
                        .status(CreditStatus.PROCESSING.getCode())
                        .processTime(System.currentTimeMillis())
                        .remark(CreditStatus.PROCESSING.getMsg())
                        .expireTime(System.currentTimeMillis())
                        .build();
            }
            if (ChannelBusinessErrorEnum.CREDIT_FAILED.getCode().equals(se.getErrorCode())) {
                return YqgQueryCreditResponse.builder()
                        .creditNo(queryCreditRequest.getApplyNo())
                        .status(CreditStatus.REJECT.getCode())
                        .processTime(System.currentTimeMillis())
                        .expireTime(DateUtil.plusDay(new Date(), 30).getTime())
                        .remark(StringUtils.defaultIfBlank(se.getErrorMessage(), CreditStatus.REJECT.getMsg()))
                        .build();
            }
        }
        return IConvertService.super.exceptionConvert(throwable, request);
    }

    @Override
    public String channel() {
        return SystemConstant.YQG_ROUTENAME;
    }
}

package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.xykd.CreditStatus;
import cn.caijiajia.channelcore.openapi.entity.xykd.QueryCredit;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;


/**
 * <pre>
 * 小赢快贷用户进件结果查询
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service("xykdQueryCreditConvertServiceImpl")
public class QueryCreditConvertServiceImpl extends BaseConvertService implements IConvertService {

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
        // 授信处理中
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.getCode().equals(se.getErrorCode())) {
                final QueryCredit queryCredit = QueryCredit.builder()
                        .status(CreditStatus.AUDITING.name())
                        .build();
                return super.success(queryCredit);
            }
            if (ChannelBusinessErrorEnum.CREDIT_FAILED.getCode().equals(se.getErrorCode())) {
                final QueryCredit queryCredit = QueryCredit.builder()
                        .status(CreditStatus.REFUSE.name())
                        .refuseReason(StringUtils.defaultIfBlank(se.getErrorMessage(), CreditStatus.REFUSE.getMsg()))
                        .build();
                return super.success(queryCredit);
            }
        }
        return IConvertService.super.exceptionConvert(throwable, request);
    }

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }
}

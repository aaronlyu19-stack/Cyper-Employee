package cn.caijiajia.channelcore.difference.yqg.service.credit;

import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.facade.Request;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * <pre>
 * 洋钱罐用户查询授信额度
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class YqgCreditLimitConvertServiceImpl implements IConvertService {

    @Autowired
    private YqgCreditService yqgCreditService;

    @Override
    public String scene() {
        return YqgMethods.CREDIT_LIMIT.getRouteKey();
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        CreditLimitResponse creditLimitResponse = (CreditLimitResponse) responseBody;
        return yqgCreditService.queryLimit(creditLimitResponse);
    }

    @Override
    public String channel() {
        return SystemConstant.YQG_ROUTENAME;
    }
}

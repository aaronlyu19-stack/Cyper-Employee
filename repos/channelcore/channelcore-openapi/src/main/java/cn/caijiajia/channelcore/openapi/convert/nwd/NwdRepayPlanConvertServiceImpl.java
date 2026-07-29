package cn.caijiajia.channelcore.openapi.convert.nwd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdConstants;
import com.alibaba.fastjson.JSONPath;
import org.springframework.stereotype.Service;


/**
 * <pre>
 * 你我贷还款计划
 * </pre>
 *
 */
@Service
public class NwdRepayPlanConvertServiceImpl implements IConvertService {

    @Override
    public String scene() {
        return RouteKey.REPAY_PLAN;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        RepayPlanRequest repayPlanRequest = (RepayPlanRequest)request;
        String applyNo = repayPlanRequest.getApplyNo();
        JSONPath.set(resp, NwdConstants.REPAY_PLAN_RESPONSE_ORDERID,applyNo);
        return resp;
    }

    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }
}

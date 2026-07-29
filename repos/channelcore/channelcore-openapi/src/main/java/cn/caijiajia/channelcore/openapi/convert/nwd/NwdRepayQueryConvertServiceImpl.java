package cn.caijiajia.channelcore.openapi.convert.nwd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdRepayType;
import com.alibaba.fastjson.JSONPath;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * <pre>
 * 你我贷还款查询
 * </pre>
 */
@Service
public class NwdRepayQueryConvertServiceImpl implements IConvertService {
    @Override
    public String scene() {
        return RouteKey.REPAY_QUERY;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        RepayOrder repayOrder = (RepayOrder) HttpReqContextLocal.get().getArguments().get("serviceDataRepayOrder");
        RepayQueryResponse repayQueryResponse = (RepayQueryResponse) responseBody;
        Integer repayType = NwdRepayType.getNwdRepayType(repayOrder.getRepayType());
        if(repayQueryResponse.getInterest() != null && repayQueryResponse.getInterest() > 0){
            repayType = NwdRepayType.OVERDUE.getCode();
        }
        if(!RepayOrderStatusEnum.REPAY_SUCCESS.name().equals(repayQueryResponse.getStatus()) && Objects.isNull(repayQueryResponse.getAmount())){
            JSONPath.set(resp, "$.payload.repayAmount", 0);
        }
        JSONPath.set(resp, "$.payload.repayType", repayType);
        return resp;
    }

    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }
}

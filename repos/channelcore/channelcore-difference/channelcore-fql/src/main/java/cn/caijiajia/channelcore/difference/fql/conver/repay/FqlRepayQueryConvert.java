package cn.caijiajia.channelcore.difference.fql.conver.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.repay.FqlRepayQueryRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.repay.FqlRepayQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;

@Slf4j
@HttpHandlerConvertor(routeName = SystemConstant.FQL_ROUTENAME, routeKey = "fqlRepayQuery")
public class FqlRepayQueryConvert extends FqlGroovyHttpConvertor {

    @Resource
    private IRepayPlanService repayPlanService;

    @Override
    public Request convertorToRequest(Object obj) {
        FqlRepayQueryRequest fqlRepayQueryRequest = JSON.parseObject(obj.toString(), FqlRepayQueryRequest.class);
        ValidateUtil.validate(fqlRepayQueryRequest);

        return RepayQueryRequest.builder()
                .userId(fqlRepayQueryRequest.getOpenId())
                .repaymentId(StringUtils.isBlank(fqlRepayQueryRequest.getFqlTransId()) ? StringUtils.substring(fqlRepayQueryRequest.getPartnerTransId(),1) : fqlRepayQueryRequest.getFqlTransId())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        return (FqlRepayQueryResponse) obj;
    }
}

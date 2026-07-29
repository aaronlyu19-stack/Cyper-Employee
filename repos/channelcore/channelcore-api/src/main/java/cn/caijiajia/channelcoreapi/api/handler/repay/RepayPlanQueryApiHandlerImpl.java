package cn.caijiajia.channelcoreapi.api.handler.repay;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayPlanQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayPlanQueryResp;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.repay.RepayPlanQueryBO;
import cn.caijiajia.channelcoreapi.service.loan.RepayPlanQueryService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 还款计划查询
 *
 * @author: wuqingwu
 * @create: 2025/02/12 15:19
 */
@Service
public class RepayPlanQueryApiHandlerImpl implements IApiHandler<RepayPlanQueryReq, RepayPlanQueryResp> {

    @Autowired
    private RepayPlanQueryService repayPlanQueryService;

    @Override
    public String method() {
        return Method.REPAY_PLAN_QUERY.getMethod();
    }

    @Override
    public RepayPlanQueryResp handle(RepayPlanQueryReq repayPlanQueryReq) {
        ValidateUtil.checkArgument(!StringUtils.isAllBlank(repayPlanQueryReq.getChannelLoanId(), repayPlanQueryReq.getOrderStatus()),
                "订单号和订单状态不能同时为空");
        //对象映射
        RepayPlanQueryBO repayPlanQueryBO = RepayMapping.INSTANCE.convertRepayPlanQueryBO(repayPlanQueryReq);
        return repayPlanQueryService.repayPlanQuery(repayPlanQueryBO);
    }

    @Override
    public Class<RepayPlanQueryReq> requestClass() {
        return RepayPlanQueryReq.class;
    }
}

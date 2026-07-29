package cn.caijiajia.channelcore.difference.fql.conver.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.repay.FqlRepayTrialRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.repay.FqlRepayTrialResponse;
import cn.caijiajia.channelcore.difference.fql.exception.FqlBizException;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Slf4j
@HttpHandlerConvertor(routeName = SystemConstant.FQL_ROUTENAME, routeKey = "repayTrial")
public class FqlRepayTrialConvert extends FqlGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        FqlRepayTrialRequest fqlRepayTrialRequest = JSON.parseObject(obj.toString(), FqlRepayTrialRequest.class);
        ValidateUtil.validate(fqlRepayTrialRequest);
        return RepayTrialRequest.builder()
                .userId(fqlRepayTrialRequest.getOpenId())
                .thirdOrderNo(StringUtils.substring(fqlRepayTrialRequest.getPartnerOrderId(), 1))
                .periodNos("all")
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayTrialResponse)) {
            logger.error("非法的响应对象");
            throw new FqlBizException("返回的格式非法.");
        }
        return convertRepayTrialResponse((RepayTrialResponse) obj);
    }

    private FqlRepayTrialResponse convertRepayTrialResponse(RepayTrialResponse response) {
        OrderInfoResp orderInfoResp = (OrderInfoResp) HttpReqContextLocal.getArgs().get("serviceDataOrderPlan");
        int paidAmount = 0;
        int dueAmount = 0;
        for (OrderPlanResp plan : orderInfoResp.getPlans()) {
            paidAmount += plan.getAmount() - plan.getLeftAmount();
            dueAmount += plan.getAmount();
        }
        return FqlRepayTrialResponse.builder()
                .repayDay(DateUtil.getDayOfMonth(orderInfoResp.getPlans().get(0).getRepaymentDate().getTime()))
                .monPay(NumberUtil.fen2YuanDouble(orderInfoResp.getPlans().get(0).getAmount()))
                .dueAmount(NumberUtil.fen2YuanDouble(dueAmount))
                .paidAmount(NumberUtil.fen2YuanDouble(paidAmount))
                .repayAmount(NumberUtil.fen2YuanDouble(response.getAmount()))
                .capitalAmount(NumberUtil.fen2YuanDouble(response.getPrincipal()))
                .feeAmount(NumberUtil.fen2YuanDouble(response.getFee() + response.getWarrantyFee() + response.getPrepaymentFee()))
                .serviceFee(NumberUtil.fen2YuanDouble(response.getFee()))
                .guaranteeFee(NumberUtil.fen2YuanDouble(response.getWarrantyFee()))
                .penaltyAmount(NumberUtil.fen2YuanDouble(response.getLateFee() + response.getInterest()))
                .prepayReduceAmount(NumberUtil.fen2YuanDouble(dueAmount - paidAmount - response.getAmount()))
                .ldAmount(NumberUtil.fen2YuanDouble(response.getPrepaymentFee()))
                .build();
    }

}

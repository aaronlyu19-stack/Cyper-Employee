package cn.caijiajia.channelcore.difference.tcfq.conver.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.tcfq.conver.TcfqGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.repay.TcfqRepayPlanRequest;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.repay.TcfqRepayPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 还款计划查询
 *
 * @author wangtaotao
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCFQ_ROUTENAME, routeKey = "repayPlan")
public class TcfqRepayPlanConvert extends TcfqGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        TcfqRepayPlanRequest tcfqRepayPlanRequest = JSON.parseObject(obj.toString(), TcfqRepayPlanRequest.class);
        ValidateUtil.validate(tcfqRepayPlanRequest);
        return RepayPlanRequest.builder()
                .userId(tcfqRepayPlanRequest.getUserId())
                .thirdOrderNo(tcfqRepayPlanRequest.getThirdOrderNo())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayPlanResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        return convertRepayPlanResponse((RepayPlanResponse) obj);
    }


    private TcfqRepayPlanResponse convertRepayPlanResponse(RepayPlanResponse response) {
        TcfqRepayPlanResponse tcfqRepayPlanResponse = new TcfqRepayPlanResponse();
        BeanUtils.copyProperties(response, tcfqRepayPlanResponse);
        if (RespChannelCoreCode.STATUS_S.getCode().equals(response.getResult())) {
            //分期计划合并金额计算
            List<TcfqRepayPlanResponse.PlanResponse> tcfqRepayPlans = new ArrayList<>();
            List<RepayPlanResponse.PlanResponse> repayPlans = response.getRepayPlans();
            if (!CollectionUtils.isEmpty(repayPlans)) {
                repayPlans.forEach(repayPlan -> {
                    TcfqRepayPlanResponse.PlanResponse planResponse = new TcfqRepayPlanResponse.PlanResponse();
                    BeanUtils.copyProperties(repayPlan, planResponse);
                    tcfqRepayPlans.add(planResponse);
                });
            }
            tcfqRepayPlanResponse.setRepayPlans(tcfqRepayPlans);
        }
        return tcfqRepayPlanResponse;
    }

}

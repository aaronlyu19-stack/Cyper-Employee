package cn.caijiajia.channelcore.difference.aqy.conver.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.aqy.conver.AqyGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.repay.AqyRepayPlanRequest;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.repay.AqyRepayPlanResponse;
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
@HttpHandlerConvertor(routeName = SystemConstant.AQY_ROUTENAME, routeKey = "repayPlan")
public class AqyRepayPlanConvert extends AqyGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        AqyRepayPlanRequest aqyRepayPlanRequest = JSON.parseObject(obj.toString(), AqyRepayPlanRequest.class);
        ValidateUtil.validate(aqyRepayPlanRequest);
        return RepayPlanRequest.builder()
                .userId(aqyRepayPlanRequest.getUserId())
                .thirdOrderNo(aqyRepayPlanRequest.getThirdOrderNo())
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


    private AqyRepayPlanResponse convertRepayPlanResponse(RepayPlanResponse response) {
        AqyRepayPlanResponse aqyRepayPlanResponse = new AqyRepayPlanResponse();
        BeanUtils.copyProperties(response, aqyRepayPlanResponse);
        if (RespChannelCoreCode.STATUS_S.getCode().equals(response.getResult())) {
            //分期计划合并金额计算
            List<AqyRepayPlanResponse.PlanResponse> tcfqRepayPlans = new ArrayList<>();
            List<RepayPlanResponse.PlanResponse> repayPlans = response.getRepayPlans();
            if (!CollectionUtils.isEmpty(repayPlans)) {
                repayPlans.forEach(repayPlan -> {
                    AqyRepayPlanResponse.PlanResponse planResponse = new AqyRepayPlanResponse.PlanResponse();
                    BeanUtils.copyProperties(repayPlan, planResponse);
                    tcfqRepayPlans.add(planResponse);
                });
            }
            aqyRepayPlanResponse.setRepayPlans(tcfqRepayPlans);
        }
        return aqyRepayPlanResponse;
    }

}

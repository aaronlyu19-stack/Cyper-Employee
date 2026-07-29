package cn.caijiajia.channelcore.difference.hello.conver.repay;

import java.util.stream.Collectors;

import com.alibaba.fastjson.JSON;

import cn.caijiajia.channelcore.difference.hello.constants.HelloSystemConstant;
import cn.caijiajia.channelcore.difference.hello.conver.HelloGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.repay.HelloPlanResponse;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.repay.HelloRepayPlanRequest;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.repay.HelloRepayPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.enums.PlanStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;


/**
 * @author lizhongbao
 * @description RepayPlanConvert
 * @date 2020/9/21 11:00
 */
@HttpHandlerConvertor(routeName =HelloSystemConstant.RouteName_Code,routeKey =  "repayPlan")
public class HelloRepayPlanConvert extends HelloGroovyHttpConvertor {


    @Override
    public Request convertorToRequest(Object obj) {
        HelloRepayPlanRequest helloRepayPlanRequest = JSON.parseObject(obj.toString(), HelloRepayPlanRequest.class);
        ValidateUtil.validate(helloRepayPlanRequest);

        RepayPlanRequest repayPlanRequest = convertRepayPlanRequest(helloRepayPlanRequest);
        return repayPlanRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayPlanResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        HelloRepayPlanResponse helloRepayPlanResponse = convertRepayPlanResponse((RepayPlanResponse) obj);
        return helloRepayPlanResponse;
    }

    private RepayPlanRequest convertRepayPlanRequest(HelloRepayPlanRequest request) {
        RepayPlanRequest repayPlanRequest = RepayPlanRequest.builder()
                .userId(request.getOpenId())
                .thirdOrderNo(request.getLoanApplyId())
                .build();

        return repayPlanRequest;
    }

    private HelloRepayPlanResponse convertRepayPlanResponse(RepayPlanResponse response) {
        if (RespChannelCoreCode.STATUS_S.getCode().equals(response.getResult())) {
            //根据最后一期的状态判定result状态
            Integer result = 0;
            Integer lastStatus = response.getRepayPlans().get(response.getRepayPlans().size() - 1).getBillStatus();
            if (lastStatus.equals(PlanStatusEnum.PAY_OFF.getCode())) {
                result = 4;
            }
            return HelloRepayPlanResponse.builder()
                    .result(result)
                    .repayPlan(
                            response.getRepayPlans().stream().map(repayPlan -> {
                                        HelloPlanResponse planResponse = new HelloPlanResponse();
                                        return planResponse.convertFrom(repayPlan);
                                    }
                            ).collect(Collectors.toList())
                    )
                    .build();

        } else {
            return HelloRepayPlanResponse.builder()
                    .result(1)
                    .build();
        }
    }

}

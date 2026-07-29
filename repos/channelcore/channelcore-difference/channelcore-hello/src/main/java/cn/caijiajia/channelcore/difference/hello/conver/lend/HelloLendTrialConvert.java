package cn.caijiajia.channelcore.difference.hello.conver.lend;

import cn.caijiajia.channelcore.difference.hello.constants.HelloSystemConstant;
import cn.caijiajia.channelcore.difference.hello.conver.HelloGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.lend.HelloLendTrialPlanResponse;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.lend.HelloLendTrialRequest;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.lend.HelloLendTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import java.math.BigDecimal;
import java.util.Date;
import java.util.stream.Collectors;

/**
 * @author lizhongbao
 * @description LendTrialConvert
 * @date 2020/9/21 11:00
 */
@HttpHandlerConvertor(routeName = HelloSystemConstant.RouteName_Code,routeKey =  "lendTrial")
public class HelloLendTrialConvert extends HelloGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        HelloLendTrialRequest helloLendTrialRequest = JSON.parseObject(obj.toString(), HelloLendTrialRequest.class);
        ValidateUtil.validate(helloLendTrialRequest);

        LendTrialRequest lendTrialRequest = convertLendTrialRequest(helloLendTrialRequest);
        return lendTrialRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof LendTrialResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        HelloLendTrialResponse helloLendTrialResponse = convertLendTrialResponse((LendTrialResponse) obj);
        return helloLendTrialResponse;
    }

    private LendTrialRequest convertLendTrialRequest(HelloLendTrialRequest request) {
        JSONObject extInfo=new JSONObject();
        extInfo.put("repayType",request.getRepayType());
        extInfo.put("productId",request.getProductId());
        LendTrialRequest lendTrialRequest = LendTrialRequest.builder()
                .userId(request.getOpenId())
                .requestNo(request.getCreditApplyId())
                .productId(request.getProductId())
                .amount(request.getAmount())
                .stage(request.getTotalPeriod())
                .extInfo(JSON.toJSONString(extInfo))
                .build();

        return lendTrialRequest;
    }

    private HelloLendTrialResponse convertLendTrialResponse(LendTrialResponse response) {
        LendTrialResp lendTrialResp = (LendTrialResp) HttpReqContextLocal.get().getArguments().get("serviceData");
        HelloLendTrialResponse helloLendTrialResponse = HelloLendTrialResponse.builder()
                .interestRate(Math.round(lendTrialResp.getCustomerIRR().multiply(new BigDecimal(10000)).doubleValue()) + "")
                .rateCode(3)
                .totalPeriod(response.getRepayPlans().size())
                .repayPlan(response.getRepayPlans().stream().map(plan -> {
                    HelloLendTrialPlanResponse helloLendTrialPlanResponse = new HelloLendTrialPlanResponse();
                    helloLendTrialPlanResponse.setFee(plan.getWarrantyFee());
                    helloLendTrialPlanResponse.setInterest(plan.getFee());
                    helloLendTrialPlanResponse.setPeriod(plan.getPeriodNo());
                    helloLendTrialPlanResponse.setPrincipal(plan.getPrincipal());
                    helloLendTrialPlanResponse.setRepayDate(DateUtil.convert2Str(DateUtil.getLongToDate(plan.getDueTime()), "yyyy-MM-dd"));
                    return helloLendTrialPlanResponse;
                }).collect(Collectors.toList()))
                .build();

        return helloLendTrialResponse;
    }

}

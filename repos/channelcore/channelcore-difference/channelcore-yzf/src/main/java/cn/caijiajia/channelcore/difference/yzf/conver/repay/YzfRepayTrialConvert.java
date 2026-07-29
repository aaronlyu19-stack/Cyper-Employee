package cn.caijiajia.channelcore.difference.yzf.conver.repay;

import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.difference.yzf.conver.YzfGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.repay.YzfRepayTrialRequest;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.repay.YzfRepayTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@HttpHandlerConvertor(routeName = YzfSystemConstant.RouteName_Code, routeKey = "repayTrial")
public class YzfRepayTrialConvert extends YzfGroovyHttpConvertor {


    @Override
    public Request convertorToRequest(Object obj) {
        YzfRepayTrialRequest yzfRepayTrialRequest = JSON.parseObject(obj.toString(), YzfRepayTrialRequest.class);
        ValidateUtil.validate(yzfRepayTrialRequest);

        RepayTrialRequest repayTrialRequest = RepayTrialRequest.builder()
                .userId(yzfRepayTrialRequest.getUserId())
                .thirdOrderNo(yzfRepayTrialRequest.getThirdOrderNo())
                .periodNos(yzfRepayTrialRequest.getPeriodNos())
                .build();
        return repayTrialRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayTrialResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        YzfRepayTrialResponse yzfRepayTrialResponse = convertRepayTrialResponse((RepayTrialResponse) obj);
        return yzfRepayTrialResponse;
    }

    private YzfRepayTrialResponse convertRepayTrialResponse(RepayTrialResponse response) {
        YzfRepayTrialResponse yzfResponse = new YzfRepayTrialResponse();
        BeanUtils.copyProperties(response, yzfResponse);
        if(CollectionUtils.isNotEmpty(response.getPlanRepayTrialList())){
            List<YzfRepayTrialResponse.StageRepayTrial> yzfPlanList = response.getPlanRepayTrialList().stream().map(plan -> {
                YzfRepayTrialResponse.StageRepayTrial yzfPlan = new YzfRepayTrialResponse.StageRepayTrial();
                BeanUtils.copyProperties(plan, yzfPlan);
                yzfPlan.setFee(NumberUtil.intValue(plan.getFee()) + NumberUtil.intValue(plan.getEarlySettleFee()));
                yzfPlan.setInterest(NumberUtil.intValue(plan.getInterest()) + NumberUtil.intValue(plan.getLateFee()));
                return yzfPlan;
            }).collect(Collectors.toList());
            yzfResponse.setPlanRepayTrialList(yzfPlanList);
        }

        if (RespChannelCoreCode.STATUS_S.getCode().equals(response.getResult())) {
            yzfResponse.setFee(response.getFee() + response.getPrepaymentFee());
            yzfResponse.setInterest(response.getInterest() + response.getLateFee());
        }
        return yzfResponse;
    }

}

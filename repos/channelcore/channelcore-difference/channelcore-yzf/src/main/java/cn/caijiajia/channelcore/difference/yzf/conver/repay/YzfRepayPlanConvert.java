package cn.caijiajia.channelcore.difference.yzf.conver.repay;

import cn.caijiajia.channelcore.constants.enums.RepayTypeEnum;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.RepayPlanHandlerService;
import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.difference.yzf.conver.YzfGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.repay.YzfRepayPlanRequest;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.repay.YzfRepayPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.PlanStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.PriceFormatUtils;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;

import java.util.*;

@HttpHandlerConvertor(routeName = YzfSystemConstant.RouteName_Code, routeKey = "repayPlan")
public class YzfRepayPlanConvert extends YzfGroovyHttpConvertor {


    @Override
    public Request convertorToRequest(Object obj) {
        YzfRepayPlanRequest yzfRepayPlanRequest = JSON.parseObject(obj.toString(), YzfRepayPlanRequest.class);
        ValidateUtil.validate(yzfRepayPlanRequest);

        RepayPlanRequest repayPlanRequest = convertRepayPlanRequest(yzfRepayPlanRequest);
        return repayPlanRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayPlanResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        YzfRepayPlanResponse yzfRepayPlanResponse = convertRepayPlanResponse((RepayPlanResponse) obj);
        return yzfRepayPlanResponse;
    }

    private RepayPlanRequest convertRepayPlanRequest(YzfRepayPlanRequest request) {
        RepayPlanRequest repayPlanRequest = RepayPlanRequest.builder()
                .userId(request.getUserId())
                .thirdOrderNo(request.getThirdOrderNo())
                .build();

        return repayPlanRequest;
    }

    private YzfRepayPlanResponse convertRepayPlanResponse(RepayPlanResponse response) {
        YzfRepayPlanResponse yzfResponse = new YzfRepayPlanResponse();
        BeanUtils.copyProperties(response, yzfResponse);
        if (RespChannelCoreCode.STATUS_S.getCode().equals(response.getResult())) {
            //分期计划合并金额计算
            List<YzfRepayPlanResponse.PlanResponse> yzfRepayPlans = new ArrayList<>();
            List<RepayPlanResponse.PlanResponse> repayPlans = response.getRepayPlans();
            if (!CollectionUtils.isEmpty(repayPlans)) {
                repayPlans.stream().forEach(repayPlan -> {
                    YzfRepayPlanResponse.PlanResponse yzfRepayPlan = new YzfRepayPlanResponse.PlanResponse();
                    BeanUtils.copyProperties(repayPlan, yzfRepayPlan);
                    yzfRepayPlan.setFee(repayPlan.getFee() + repayPlan.getPrepaymentFee());
                    yzfRepayPlan.setInterest(repayPlan.getInterest() + repayPlan.getLateFee());
                    yzfRepayPlan.setActFee(repayPlan.getActFee() + repayPlan.getActPrepaymentFee());
                    yzfRepayPlan.setActInterest(repayPlan.getActInterest() + repayPlan.getActLateFee());
                    yzfRepayPlan.setReduceAmount(getReduceAmount(repayPlan));
                    //有调减时应还金额不能变
                    yzfRepayPlan.setAmount(yzfRepayPlan.getAmount() + yzfRepayPlan.getReduceAmount());
                    yzfRepayPlan.setWarrantyFee(sumShouldAndReduce(yzfRepayPlan.getWarrantyFee(),repayPlan.getWorkOrderWarrantyFeeDownAmount()));
                    yzfRepayPlan.setFee(sumShouldAndReduce(yzfRepayPlan.getFee(),repayPlan.getWorkOrderFeeDownAmount()));
                    yzfRepayPlan.setInterest(sumShouldAndReduce(yzfRepayPlan.getInterest(),repayPlan.getWorkOrderInterestDownAmount()));
                    yzfRepayPlan.setInterest(sumShouldAndReduce(yzfRepayPlan.getInterest(),repayPlan.getWorkOrderLateFeeDownAmount()));
                    // 兼容出让后结清场景
                    if (Indicator.Y.name().equals(repayPlan.getSoldPayoff())) {
                        // 还款方式: 线下还款
                        yzfRepayPlan.setPayType(RepayTypeEnum.OFFLINE_REPAY.name());
                        // 分期状态: 已还
                        yzfRepayPlan.setBillStatus(PlanStatusEnum.PAY_OFF.getCode());
                        // 备注: 当期已还清，已还款%s元
                        yzfRepayPlan.setRemark(String.format(RepayPlanHandlerService.TEMPLATE_REPAY_DETAIL_REMARK_PAYOFF, PriceFormatUtils.getStringFormatValue(yzfRepayPlan.getAmount(), true)));
                        // 结清时间: 出让后结清时间
                        yzfRepayPlan.setPayOffTime(Optional.ofNullable(repayPlan.getSoldPayoffTime()).map(Date::getTime).orElse(null));
                        // 实还金额: 等于应还金额
                        yzfRepayPlan.setActPrincipal(yzfRepayPlan.getPrincipal());
                        yzfRepayPlan.setActInterest(yzfRepayPlan.getInterest());
                        yzfRepayPlan.setActWarrantyFee(yzfRepayPlan.getWarrantyFee());
                        yzfRepayPlan.setActFee(yzfRepayPlan.getFee());
                        yzfRepayPlan.setActAmount(yzfRepayPlan.getAmount());
                    }
                    yzfRepayPlans.add(yzfRepayPlan);
                });
            }
            yzfResponse.setRepayPlans(yzfRepayPlans);
        }
        return yzfResponse;
    }

    private Integer sumShouldAndReduce(Integer shouldAmt,Integer reduceAmt){
        if(getAmount(reduceAmt) > 0){
            return shouldAmt + getAmount(reduceAmt);
        }
        return shouldAmt;
    }

    private Integer getReduceAmount(RepayPlanResponse.PlanResponse stagePlan){
        return getAmount(stagePlan.getWorkOrderFeeDownAmount()) + getAmount(stagePlan.getWorkOrderWarrantyFeeDownAmount()) + getAmount(stagePlan.getWorkOrderLateFeeDownAmount()) + getAmount(stagePlan.getWorkOrderInterestDownAmount());
    }

    private int getAmount(Integer amount){
        if(Objects.isNull(amount)) return 0;
        return amount;
    }
}

package cn.caijiajia.channelcore.difference.bairong.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.conver.BairongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.repay.BairongRepayPlanRequest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.repay.BairongRepayPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@HttpHandlerConvertor(routeName = BairongSystemConstant.RouteName_Code, routeKey = "repayPlan")
public class BairongRepayPlanConvert extends BairongGroovyHttpConvertor {

    @Resource
    private ILendBasicService lendBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        BairongRepayPlanRequest bairongRepayPlanRequest = JSON.parseObject(obj.toString(), BairongRepayPlanRequest.class);
        ValidateUtil.validate(bairongRepayPlanRequest);
        String channel = HttpReqContextLocal.getChannel();
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(String.valueOf(bairongRepayPlanRequest.getLoanId()), channel);
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }

        RepayPlanRequest repayPlanRequest = RepayPlanRequest.builder()
                .userId(lendOrder.getCuid())
                .thirdOrderNo(lendOrder.getSerial())
                .build();

        return repayPlanRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayPlanResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        BairongRepayPlanResponse bairongRepayPlanResponse = convertRepayPlanResponse((RepayPlanResponse) obj);
        return bairongRepayPlanResponse;
    }

    private BairongRepayPlanResponse convertRepayPlanResponse(RepayPlanResponse repayPlanResponse) {
        BairongRepayPlanResponse bairongRepayPlanResponse = BairongRepayPlanResponse.builder().build();
        List<BairongRepayPlanResponse.RepayPlan> bairongRepayPlanList = new ArrayList<>();
        bairongRepayPlanResponse.setRepayPlan(bairongRepayPlanList);
        List<RepayPlanResponse.PlanResponse> repayPlans = repayPlanResponse.getRepayPlans();
        if (CollectionUtils.isNotEmpty(repayPlans)) {
            for (RepayPlanResponse.PlanResponse planResponse : repayPlans) {
                BairongRepayPlanResponse.RepayPlan bairongRepayPlan = BairongRepayPlanResponse.RepayPlan.builder().build();
                //百融还款计划状态码和还呗标准文档一致
                bairongRepayPlan.setStatus(planResponse.getBillStatus());
                bairongRepayPlan.setPeriodNo(planResponse.getPeriodNo());
                bairongRepayPlan.setRepaymentType(planResponse.getPayType()!=null?convertRepayType(planResponse.getPayType()):null);
                bairongRepayPlan.setRepayAmount(planResponse.getAmount());
                bairongRepayPlan.setRepayPrincipal(planResponse.getPrincipal());
                bairongRepayPlan.setRepayInterest(planResponse.getFee());
                bairongRepayPlan.setRepayPenaltyInt(planResponse.getInterest());
                bairongRepayPlan.setRepayBreakFee(planResponse.getPrepaymentFee());
                bairongRepayPlan.setRepayGuaranteeFee(planResponse.getWarrantyFee());
                bairongRepayPlan.setAlreadyRepayAmount(planResponse.getActAmount());
                bairongRepayPlan.setAlreadyRepayPrincipal(planResponse.getActPrincipal());
                bairongRepayPlan.setAlreadyRepayInterest(planResponse.getActFee());
                bairongRepayPlan.setAlreadyRepayPenaltyInt(planResponse.getActInterest());
                bairongRepayPlan.setAlreadyRepayBreakFee(planResponse.getActPrepaymentFee());
                bairongRepayPlan.setAlreadyRepayGuaranteeFee(planResponse.getActWarrantyFee());
                bairongRepayPlan.setDueTime(planResponse.getDueTime());
                bairongRepayPlan.setCanRepayTime(planResponse.getDueTime());
                bairongRepayPlan.setSuccessTime(planResponse.getPayOffTime());
                bairongRepayPlanList.add(bairongRepayPlan);
            }
        }
        return bairongRepayPlanResponse;
    }

    private Integer convertRepayType(String payType) {
        switch (payType) {
            case "MANUAL_REPAY":
                return 1;
            case "AUTO_DEDUCT":
                return 2;
            case "AO_OFFLINE":
            case "OUTER_OFFLINE":
                return 3;
            default:
                return 4;
        }
    }


}

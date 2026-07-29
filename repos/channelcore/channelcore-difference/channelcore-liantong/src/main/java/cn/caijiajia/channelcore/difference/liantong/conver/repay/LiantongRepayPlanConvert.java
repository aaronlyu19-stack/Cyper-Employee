package cn.caijiajia.channelcore.difference.liantong.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.conver.LiantongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.repay.LiantongRepayPlanRequest;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.repay.LiantongRepayPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@HttpHandlerConvertor(routeName = LiantongSystemConstant.RouteName_Code, routeKey = "repayPlan")
public class LiantongRepayPlanConvert extends LiantongGroovyHttpConvertor {

    @Resource
    private ILendBasicService lendBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        LiantongRepayPlanRequest liantongRepayPlanRequest = JSON.parseObject(obj.toString(), LiantongRepayPlanRequest.class);
        ValidateUtil.validate(liantongRepayPlanRequest);
        String channel = HttpReqContextLocal.getChannel();
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(liantongRepayPlanRequest.getLoanNo(), channel);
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
        LiantongRepayPlanResponse liantongRepayPlanResponse = convertRepayPlanResponse((RepayPlanResponse) obj);
        return liantongRepayPlanResponse;
    }

    private LiantongRepayPlanResponse convertRepayPlanResponse(RepayPlanResponse repayPlanResponse) {
        LiantongRepayPlanResponse liantongRepayPlanResponse = LiantongRepayPlanResponse.builder().build();
        OrderInfoResp orderInfoResp = (OrderInfoResp) HttpReqContextLocal.get().getArguments().get("serviceData");
        liantongRepayPlanResponse.setLoanNo(repayPlanResponse.getThirdOrderNo());
        liantongRepayPlanResponse.setStatus(convertOrderStatus(orderInfoResp.getLendStatus()));
        liantongRepayPlanResponse.setTotalInstallmentNo(String.valueOf(orderInfoResp.getTotalStage()));
        int leftAmount=0;
        List<LiantongRepayPlanResponse.RepayPlanInfo> repayPlanInfo = new ArrayList<>();
        liantongRepayPlanResponse.setRepayPlanInfo(repayPlanInfo);
        List<OrderPlanResp> repayPlans = orderInfoResp.getPlans();
        if (CollectionUtils.isNotEmpty(repayPlans)) {
            for (OrderPlanResp planResponse : repayPlans) {
                LiantongRepayPlanResponse.RepayPlanInfo liantongRepayPlan = LiantongRepayPlanResponse.RepayPlanInfo.builder().build();
                liantongRepayPlan.setRepayPlanId(planResponse.getStagePlanNo());
                liantongRepayPlan.setInstallmentNo(String.valueOf(planResponse.getStageNo()));
                liantongRepayPlan.setStatus(convertPlanStatus(planResponse.getLendStatus(), planResponse.getExceedStatus()));
                liantongRepayPlan.setAgreedRepayDate(DateUtil.convert2Str(planResponse.getRepaymentDate(), DateUtil.SECOND_DATE_FORMAT));
                liantongRepayPlan.setLatestRepayDate(DateUtil.convert2Str(planResponse.getRepaymentDate(), DateUtil.SECOND_DATE_FORMAT));
                liantongRepayPlan.setTotalAmount(planResponse.getAmount());
                liantongRepayPlan.setPrincipal(planResponse.getPrincipal());
                liantongRepayPlan.setInterest(planResponse.getFee());
                liantongRepayPlan.setBreachOverdue(planResponse.getLateFee() + planResponse.getInterest());
                liantongRepayPlan.setBreachEarlySettle(planResponse.getPrepaymentFee());
                liantongRepayPlan.setGuFee(planResponse.getWarrantyFee());
                liantongRepayPlan.setArrearsAmount(planResponse.getLeftAmount());
                leftAmount+=planResponse.getLeftAmount();
                liantongRepayPlan.setArrearsGuFee(planResponse.getLeftWarrantyFee());
                //计算逾期天数
                liantongRepayPlan.setBreachOver("2".equals(liantongRepayPlan.getStatus()) ? String.valueOf(holdDays(planResponse.getRepaymentDate())) : "0");
                liantongRepayPlan.setIsPreferential("1");
                repayPlanInfo.add(liantongRepayPlan);
            }
            liantongRepayPlanResponse.setArrearsAmount(leftAmount);
        }
        return liantongRepayPlanResponse;
    }

    //计算间隔天数
    private static long holdDays(Date repaymentDate) {
        return (new Date().getTime() - repaymentDate.getTime()) / (1000 * 60 * 60 * 24);
    }

    private String convertOrderStatus(String lendStatus) {
        switch (lendStatus) {
            case "LENDING":
            case "THIRD_PAYING":
                return "1";
            case "PAY_OFF":
                return "3";
            case "EXCEED":
            case "WRITING_OFF":
            case "WRITE_OFF":
            case "SOLD":
                return "2";
            default:
                return null;
        }
    }

    private String convertPlanStatus(String lendStatus, String exceedStatus) {
        switch (lendStatus) {
            case "LENDING":
            case "THIRD_PAYING":
                if ("M0".equals(exceedStatus)) {
                    return "1";
                } else {
                    return "2";
                }
            case "PAY_OFF":
                return "3";
            case "WRITING_OFF":
            case "WRITE_OFF":
            case "SOLD":
                return "2";
            default:
                return null;
        }
    }

}

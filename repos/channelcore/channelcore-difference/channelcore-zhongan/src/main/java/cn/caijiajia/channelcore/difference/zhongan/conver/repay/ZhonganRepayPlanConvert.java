package cn.caijiajia.channelcore.difference.zhongan.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.conver.ZhonganGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganResponseBody;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.repay.ZhonganRepayPlanRequest;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.repay.ZhonganRepayPlanResponse;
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
import java.util.List;

@HttpHandlerConvertor(routeName = ZhonganSystemConstant.RouteName_Code, routeKey = "repayPlan")
public class ZhonganRepayPlanConvert extends ZhonganGroovyHttpConvertor {

    @Resource
    private ILendBasicService lendBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        ZhonganRepayPlanRequest zhonganRepayPlanRequest = JSON.parseObject(obj.toString(), ZhonganRepayPlanRequest.class);
        ValidateUtil.validate(zhonganRepayPlanRequest);
        String channel = HttpReqContextLocal.getChannel();
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(zhonganRepayPlanRequest.getLoanOuterNo(), channel);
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
        ZhonganRepayPlanResponse zhonganRepayPlanResponse = convertRepayPlanResponse((RepayPlanResponse) obj);
        ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
        zhonganResponseBody.setResult(zhonganRepayPlanResponse);
        return zhonganResponseBody;
    }

    private ZhonganRepayPlanResponse convertRepayPlanResponse(RepayPlanResponse repayPlanResponse) {
        ZhonganRepayPlanResponse zhonganRepayPlanResponse = ZhonganRepayPlanResponse.builder().build();
        OrderInfoResp orderInfoResp = (OrderInfoResp) HttpReqContextLocal.get().getArguments().get("serviceData");
        zhonganRepayPlanResponse.setLoanOuterNo(repayPlanResponse.getThirdOrderNo());
        List<ZhonganRepayPlanResponse.RepayPlanInfo> repayPlanInfo = new ArrayList<>();
        zhonganRepayPlanResponse.setRepayPlanInfo(repayPlanInfo);
        List<OrderPlanResp> repayPlans = orderInfoResp.getPlans();
        if (CollectionUtils.isNotEmpty(repayPlans)) {
            for (OrderPlanResp planResponse : repayPlans) {
                ZhonganRepayPlanResponse.RepayPlanInfo zhonganRepayPlan = ZhonganRepayPlanResponse.RepayPlanInfo.builder().build();
                zhonganRepayPlan.setRepayPlanId(String.valueOf(planResponse.getStageNo()));
                zhonganRepayPlan.setLoanDate(DateUtil.convert2Str(orderInfoResp.getLendTime(), DateUtil.STANDARD_DATE_TIME_FORMAT));
                zhonganRepayPlan.setStatus(convertPlanStatus(planResponse));
                zhonganRepayPlan.setAgreedRepayDate(DateUtil.convert2Str(planResponse.getRepaymentDate(), DateUtil.STANDARD_DATE_FORMAT));
                zhonganRepayPlan.setLatestRepayDate(DateUtil.convert2Str(planResponse.getRepaymentDate(), DateUtil.STANDARD_DATE_FORMAT));
                zhonganRepayPlan.setInstallmentNo(planResponse.getStageNo());
                zhonganRepayPlan.setTotalInstallmentNo(orderInfoResp.getTotalStage());
                zhonganRepayPlan.setRepayAmount(this.transNumber(planResponse.getAmount()));
                zhonganRepayPlan.setPrincipal(this.transNumber(planResponse.getPrincipal()));
                zhonganRepayPlan.setInterest(this.transNumber(planResponse.getFee()));
                zhonganRepayPlan.setCharge(this.transNumber(planResponse.getWarrantyFee()));
                zhonganRepayPlan.setPenalty(this.transNumber(planResponse.getInterest()) + this.transNumber(planResponse.getLateFee()));
                zhonganRepayPlan.setBreachEarlySettle(this.transNumber(planResponse.getPrepaymentFee()));
                zhonganRepayPlan.setRepaidPrincipal(this.transNumber(planResponse.getPrincipal()) - this.transNumber(planResponse.getLeftPrincipal()));
                zhonganRepayPlan.setRepaidInterest(this.transNumber(planResponse.getFee()) - this.transNumber(planResponse.getLeftFee()));
                zhonganRepayPlan.setRepaidCharge(this.transNumber(planResponse.getWarrantyFee()) - this.transNumber(planResponse.getLeftWarrantyFee()));
                zhonganRepayPlan.setRepaidPenalty(this.transNumber(planResponse.getLateFee()) + this.transNumber(planResponse.getInterest()) - this.transNumber(planResponse.getLeftLateFee()) - this.transNumber(planResponse.getLeftInterest()));
                zhonganRepayPlan.setRepaidBreachEarlySettle(this.transNumber(planResponse.getPrepaymentFee()) - this.transNumber(planResponse.getLeftPrepaymentFee()));
                zhonganRepayPlan.setIsOverDue("M0".equals(planResponse.getExceedStatus()) ? "2" : "1");
                repayPlanInfo.add(zhonganRepayPlan);
            }
        }
        return zhonganRepayPlanResponse;
    }


    private Integer convertPlanStatus(OrderPlanResp planResponse) {

        if ("LENDING".equals(planResponse.getLendStatus())) {
            if (planResponse.getLeftAmount() > 0&&planResponse.getLeftAmount()<planResponse.getAmount()) {
                return 2;
            } else {
                return 1;
            }
        }

        if ("PAY_OFF".equals(planResponse.getLendStatus())) {
            return 3;
        }

        if ("THIRD_PAYING".equals(planResponse.getLendStatus())) {
            return 4;
        }
        return 0;
    }

    private int transNumber(Integer number){
        return number==null?0:number;
    }

}

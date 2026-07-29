package cn.caijiajia.channelcore.difference.vivo.handle;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoPlanRequest;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.PlanStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.PriceFormatUtils;
import com.google.common.collect.Lists;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@RestFulHandler(name = "vivoOrdersRepayPlan", describe = "【接口】还款计划服务")
public class VivoRepayPlanHandlerService extends AbsRestFulHandlerService<VivoPlanRequest, VivoPlanResponse> {
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private IUserService userService;
    @Resource
    private ConfigsUtil configsUtil;

    public static final String TEMPLATE_REPAY_DETAIL_REMARK_FULL_OVERDUE = "含本金%s元，手续费%s元，罚息&滞纳金%s元";

    public static final String TEMPLATE_REPAY_DETAIL_REMARK_FULL = "含本金%s元，手续费%s元";

    public static final String TEMPLATE_REPAY_DETAIL_REMARK_PAYOFF = "当期已还清，已还款%s元";

    @Override
    public void verifyParameter(VivoPlanRequest request) throws BizException {

    }

    @Override
    public VivoPlanResponse handle(VivoPlanRequest request) throws ServiceException {
        VivoPlanResponse response = new VivoPlanResponse();
        List<RepayPlanResponse> repayPlanResponses = new ArrayList<>();
        response.setRepayPlanResponses(repayPlanResponses);
        String channel = HttpReqContextLocal.getChannel();
        List<RepayPlanRequest> repayPlanRequests = request.getRepayPlanRequests();
        for (RepayPlanRequest repayPlanRequest : repayPlanRequests) {
            repayPlanResponses.add(this.handleRepayPlan(repayPlanRequest, channel));
        }
        return response;

    }

    private RepayPlanResponse handleRepayPlan(RepayPlanRequest request, String channel) {
        UserInfo userInfo = userService.queryByCuidAndChannel(request.getUserId(), channel);
        if (userInfo == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(userInfo).map(UserInfo::getUid).orElse(""));
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(request.getThirdOrderNo(), channel);
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        HttpReqContextLocal.get().getArguments().put("serviceDataOrder"+request.getThirdOrderNo(), lendOrder);
        if (LendOrderStatusEnum.LEND_SUCCESS.name().equals(lendOrder.getLoanStatus()) || LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
            logger.info("订单状态正确，继续查询还款计划，订单号：{}", lendOrder.getOrderNo());
        } else {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NO_PLAN.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NO_PLAN.getMsg());
        }
        //调用公共还款计划逻辑
        OrderInfoResp orderInfoResp = null;
        try {
            RepayPlanReq req = RepayPlanReq.builder().serial(request.getThirdOrderNo()).channel(channel).build();
            orderInfoResp = repayPlanService.getRepayPlan(req);
            //将公共service响应放入threadLocal方便convert层取值
            HttpReqContextLocal.get().getArguments().put("serviceData", orderInfoResp);
        } catch (ServiceException e) {
            logger.warn("还款计划获取失败", e);
            throw e;
        } catch (Exception e) {
            logger.warn("还款计划获取失败", e);
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_PLAN_FAIL.getCode(), ChannelBusinessErrorEnum.REPAY_PLAN_FAIL.getMsg());
        }

        RepayPlanResponse response = new RepayPlanResponse();
        response.setUserId(request.getUserId());
        response.setThirdOrderNo(request.getThirdOrderNo());
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        response.setCardNo(userInfo.getDefaultRepayCard());
        response.setCanPrepay(configsUtil.getChannelParam(channel).getInteger("canPrepay"));
        response.setCanPrepayTime(lendOrder.getUpdatedAt().getTime());
        return convertResult(response, orderInfoResp);
    }

    private RepayPlanResponse convertResult(RepayPlanResponse response, OrderInfoResp orderInfoResp) {
        List<OrderPlanResp> plans = orderInfoResp.getPlans();
        List<RepayPlanResponse.PlanResponse> repayPlans = Lists.newArrayList();
        for (OrderPlanResp plan : plans) {
            RepayPlanResponse.PlanResponse repayPlan = RepayPlanResponse.PlanResponse.builder()
                    .periodNo(plan.getStageNo())
                    .startTime(interestStartDate(plan.getRepaymentDate()).getTime())
                    .dueTime(plan.getRepaymentDate().getTime())
                    .payOffTime(plan.getRepaidAt() == null ? null : plan.getRepaidAt().getTime())
                    .amount(plan.getAmount())
                    .actAmount(plan.getAmount() - plan.getLeftAmount())
                    .principal(plan.getPrincipal())
                    .fee(plan.getFee())
                    .warrantyFee(plan.getWarrantyFee())
                    .interest(plan.getInterest())
                    .lateFee(plan.getLateFee())
                    .prepaymentFee(plan.getPrepaymentFee())
                    .actPrincipal(plan.getPrincipal() - plan.getLeftPrincipal())
                    .actFee(plan.getFee() - plan.getLeftFee())
                    .actWarrantyFee(plan.getWarrantyFee() - plan.getLeftWarrantyFee())
                    .actInterest(plan.getInterest() - plan.getLeftInterest())
                    .actLateFee(plan.getLateFee() - plan.getLeftLateFee())
                    .actPrepaymentFee(plan.getPrepaymentFee() - plan.getLeftPrepaymentFee())
                    .billStatus(PlanStatusEnum.from(plan.getLendStatus(), plan.getExceedStatus()))
                    .payType(plan.getDeductType())
                    .remark(getPlanRemark(plan))
                    .couponFeeDownAmount(plan.getCouponFeeDownAmount())
                    .couponWarrantyFeeDownAmount(plan.getCouponWarrantyFeeDownAmount())
                    .build();
            repayPlans.add(repayPlan);
        }
        response.setRepayPlans(repayPlans);
        return response;
    }

    /**
     * 起息日: 以还款日减一个月加一天为本期的按月计息的起息日
     *
     * @param repaymentAt
     * @return
     */
    private Date interestStartDate(Date repaymentAt) {

        LocalDate interestStartDate = repaymentAt.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
                .plusMonths(-1)
                .plusDays(1);
        return Date.from(interestStartDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private String getPlanRemark(OrderPlanResp orderPlanResp) {

        if ("PAY_OFF".equals(orderPlanResp.getLendStatus())) {
            return String.format(TEMPLATE_REPAY_DETAIL_REMARK_PAYOFF,
                    PriceFormatUtils.getStringFormatValue(orderPlanResp.getAmount(), true));
        }

        Integer overDueFee = orderPlanResp.getLeftInterest() + orderPlanResp.getLeftLateFee();
        if (overDueFee == 0) {
            return String.format(TEMPLATE_REPAY_DETAIL_REMARK_FULL,
                    PriceFormatUtils.getStringFormatValue(orderPlanResp.getPrincipal(), true),
                    PriceFormatUtils.getStringFormatValue(orderPlanResp.getLeftFee() + orderPlanResp.getLeftPrepaymentFee() + orderPlanResp.getLeftWarrantyFee(), true));
        } else {
            return String.format(TEMPLATE_REPAY_DETAIL_REMARK_FULL_OVERDUE,
                    PriceFormatUtils.getStringFormatValue(orderPlanResp.getPrincipal(), true),
                    PriceFormatUtils.getStringFormatValue(orderPlanResp.getLeftFee() + orderPlanResp.getLeftPrepaymentFee() + orderPlanResp.getLeftWarrantyFee(), true),
                    PriceFormatUtils.getStringFormatValue(overDueFee, true));
        }
    }


    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }
}

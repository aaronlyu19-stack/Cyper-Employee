package cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.TradeMsgRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRush;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.PlanStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.PriceFormatUtils;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

/**
 * 自动扣款推送处理器
 */
@RabbitMqHandler(routeKey = "channelcore.queue.tradeMsg", describe = "【消息】自动代扣消息")
public class TradeMsgRabbitMqHandler extends AbsRabbitmqHandlerService<TradeMsgRabbitMqRequest, RabbitMqProcessResponse> {

    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private CommonService commonService;
    @Resource
    private ConfigsUtil configsUtil;

    public static final String TEMPLATE_REPAY_DETAIL_REMARK_FULL_OVERDUE = "含本金%s元，手续费%s元，罚息&滞纳金%s元";

    public static final String TEMPLATE_REPAY_DETAIL_REMARK_FULL = "含本金%s元，手续费%s元";

    public static final String TEMPLATE_REPAY_DETAIL_REMARK_PAYOFF = "当期已还清，已还款%s元";

    @Override
    public void verifyParameter(TradeMsgRabbitMqRequest request) throws BizException {
        TradeMsgRabbitMqRequest req = (TradeMsgRabbitMqRequest) request;
        UserInfo userInfo = userService.queryByUid(req.getUid());
        if (userInfo == null) {
            logger.warn("非api渠道用户，拒绝处理....");
            throw new BizException("非api渠道用户，拒绝处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(TradeMsgRabbitMqRequest request) {
        TradeMsgRabbitMqRequest req = (TradeMsgRabbitMqRequest) request;
        logger.info("接收自动扣款消息:{}" , JSON.toJSON(req));

        List<TradeMsgRabbitMqRequest.RepayDetail> repayDetailList = req.getRepayDetailList();
        Set<String> orderNoMap = new HashSet();
        if (CollectionUtils.isNotEmpty(repayDetailList)) {
            for (TradeMsgRabbitMqRequest.RepayDetail repayDetail : repayDetailList) {
                orderNoMap.add(repayDetail.getStageOrderNo());
            }
            Iterator<String> iterator = orderNoMap.iterator();
            while (iterator.hasNext()) {
                String orderNo = iterator.next();
                //根据订单号获取还款计划信息
                OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(orderNo).build());
                if (orderInfoResp != null) {
                    //结清更新为结清状态
                    if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())) {
                        lendBasicService.updateStatusAndMessageByOrderNo(orderNo, LendOrderStatusEnum.PAY_OFF.name(), LendOrderStatusEnum.PAY_OFF.getDescribe());
                    }
                    LendOrder lendOrder = lendBasicService.queryByOrderNo(orderInfoResp.getOrderNo());
                    //直接调用还款计划查询接口返回消息体
                    RepayPlanRush repayPlanRush = getPlanInfo(lendOrder.getSerial(), lendOrder.getCuid());
                    //推送还款计划
                    String channel = lendOrder.getChannel();
                    commonService.egressPost(channel, "repayPlanNotify", repayPlanRush, null);
                }

            }
        }


        return (RabbitMqProcessResponse) convertToDto(null);
    }

    private RepayPlanRush getPlanInfo(String thirdOrderNo, String userId) {
        String channel = HttpReqContextLocal.getChannel();

        UserInfo userInfo = userService.queryByCuidAndChannel(userId, channel);
        if (userInfo == null) {
            throw new BizException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }

        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(thirdOrderNo, channel);
        if (lendOrder == null) {
            throw new BizException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }

        if (LendOrderStatusEnum.LEND_SUCCESS.name().equals(lendOrder.getLoanStatus()) || LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
            logger.info("订单状态正确，继续查询还款计划，订单号：{}", lendOrder.getOrderNo());
        } else {
            throw new BizException(ChannelBusinessErrorEnum.ORDER_NO_PLAN.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NO_PLAN.getMsg());
        }
        //调用公共还款计划逻辑
        OrderInfoResp orderInfoResp = null;
        try {
            RepayPlanReq req = RepayPlanReq.builder().serial(thirdOrderNo).channel(channel).build();
            orderInfoResp = repayPlanService.getRepayPlan(req);
        } catch (ServiceException e) {
            logger.warn("还款计划获取失败", e);
            throw e;
        } catch (Exception e) {
            logger.warn("还款计划获取失败", e);
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_PLAN_FAIL.getCode(), ChannelBusinessErrorEnum.REPAY_PLAN_FAIL.getMsg());
        }

        RepayPlanRush response = RepayPlanRush.builder()
                .userId(userId)
                .thirdOrderNo(thirdOrderNo)
                .result(RespChannelCoreCode.STATUS_S.getCode())
                .cardNo(userInfo.getDefaultRepayCard())
                .canPrepay(configsUtil.getChannelParam(channel).getInteger("canPrepay"))
                .canPrepayTime(lendOrder.getUpdatedAt().getTime())
                .build();
        return convertResult(response, orderInfoResp);
    }


    private RepayPlanRush convertResult(RepayPlanRush response, OrderInfoResp orderInfoResp) {
        List<OrderPlanResp> plans = orderInfoResp.getPlans();
        List<RepayPlanRush.PlanResponse> repayPlans = Lists.newArrayList();
        for (OrderPlanResp plan : plans) {
            RepayPlanRush.PlanResponse repayPlan = RepayPlanRush.PlanResponse.builder()
                    .periodNo(plan.getStageNo())
                    .startTime(interestStartDate(plan.getRepaymentDate()).getTime())
                    .dueTime(plan.getRepaymentDate().getTime())
                    .payOffTime(plan.getRepaidAt()==null?null:plan.getRepaidAt().getTime())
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
                    PriceFormatUtils.getStringFormatValue(orderPlanResp.getLeftFee(), true));
        } else {
            return String.format(TEMPLATE_REPAY_DETAIL_REMARK_FULL_OVERDUE,
                    PriceFormatUtils.getStringFormatValue(orderPlanResp.getPrincipal(), true),
                    PriceFormatUtils.getStringFormatValue(orderPlanResp.getLeftFee(), true),
                    PriceFormatUtils.getStringFormatValue(overDueFee, true));
        }
    }


    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }

}

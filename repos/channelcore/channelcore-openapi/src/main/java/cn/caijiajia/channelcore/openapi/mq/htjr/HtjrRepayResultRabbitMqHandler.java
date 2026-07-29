package cn.caijiajia.channelcore.openapi.mq.htjr;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.openapi.constant.htjr.HtjrRepayStatusEnum;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrRepayPlanItem;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrRepayQueryResponse;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayNoticeService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.config.constants.RouteKey.REPAY_RESULT_NOTIFY;

/**
 * 入账结果消息
 *
 * @author wuxiaoxing
 * @date 2022/11/6 19:04
 */
@RabbitMqHandler(routeName = SystemConstant.HTJR_ROUTENAME, routeKey = "channelcore.queue.repayengine.repayResult", describe = "【消息】入账结果消息")
public class HtjrRepayResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayApplyResultMsg, RabbitMqProcessResponse> {

    @Autowired
    private IRepayBasicService repayBasicService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private ConfigNotifyService configNotifyService;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private IRepayNoticeService repayNoticeService;

    /**
     * 校验还款申请结果参数。
     *
     * 本方法用于在处理还款申请结果时，对传入的参数进行合法性检查。
     * 特别地，它检查还款明细列表是否为空，因为一个有效的还款申请应该包含至少一条还款明细。
     * 如果还款明细列表为空，说明此次申请可能是一个错误或无效的操作，因此抛出异常以提示调用者。
     *
     * @param request 包含还款申请结果信息的对象，其中包含待校验的还款明细列表。
     * @throws BizException 如果还款明细列表为空，则抛出此异常，提示不存在还款入账明细列表。
     */
    @Override
    public void verifyParameter(RepayApplyResultMsg request) throws BizException {
        repayNoticeService.rebackNotice(request);
        // 检查还款明细列表是否为空
        if (CollectionUtils.isEmpty(request.getRepayDetailList())) {
            // 如果为空，则记录警告信息并抛出业务异常
            logger.warn("不存在还款入账明细列表，无需处理....");
            throw new BizException("不存在还款入账明细列表，无需处理....");
        }
    }


    /**
     * 处理还款申请结果消息的函数。
     *
     * @param request 包含还款申请结果信息的消息对象。
     * @return 返回一个表示处理结果的RabbitMqProcessResponse对象。
     * @throws ServiceException 如果处理过程中发生错误，则抛出服务异常。
     */
    @Override
    public RabbitMqProcessResponse handle(RepayApplyResultMsg request) throws ServiceException {
        // 记录接收到的还款申请结果消息
        logger.info("{}接收入账结果结果消息 : {}", SystemConstant.HTJR_ROUTENAME, JSON.toJSON(request));

        // 根据业务序列号查询还款订单
        RepayOrder repayOrder = repayBasicService.queryByInnerSerial(request.getBizSerial());
        // 如果找到相关还款订单，并且是线上主动还款，则忽略处理
        if (Objects.nonNull(repayOrder)) {
            logger.warn("{} 线上主动还款，忽略", repayOrder.getSerial());
            return (RabbitMqProcessResponse) convertToDto(null);
        }

        List<LendOrder> lendOrders = Lists.newArrayList();
        List<OrderInfoResp> orderInfoResps = Lists.newArrayList();
        // 遍历还款订单号列表
        for (String stageOrderNo : request.getStageOrderNoList()) {
            // 根据订单号和渠道名称查询贷款订单
            LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(stageOrderNo, SystemConstant.HTJR_ROUTENAME);
            // 如果贷款订单不存在，则继续处理下一个订单号
            if (Objects.isNull(lendOrder)) {
                continue;
            }
            OrderInfoResp orderInfoResp = repayPlanService.getRepayPlanV2(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());
            //结清更新为结清状态
            if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())
                    && !LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
                lendBasicService.payOffByOrderNo(lendOrder.getOrderNo(), request.getFinishedTime());
            }
            lendOrders.add(lendOrder);
            orderInfoResps.add(orderInfoResp);
        }

        if (CollectionUtils.isEmpty(lendOrders)) {
            return (RabbitMqProcessResponse) convertToDto(null);
        }
        //还款结果通知
        repayResultNotify(lendOrders,orderInfoResps,request);
        // 返回空的处理结果
        return convertToDto(null);
    }

    private void repayResultNotify(List<LendOrder> lendOrders, List<OrderInfoResp> orderInfoResps, RepayApplyResultMsg request) {

        Map<String, LendOrder> lendOrderMap = lendOrders.stream().collect(Collectors.toMap(LendOrder::getOrderNo, Function.identity()));
        Map<String, OrderInfoResp> orderInfoRespMap = orderInfoResps.stream().collect(Collectors.toMap(OrderInfoResp::getOrderNo, Function.identity()));
        List<HtjrRepayQueryResponse.RepayResult> repayResultList = Lists.newArrayList();

        Map<String, List<PlanRepayDetail>> repayDetailMap = request.getRepayDetailList().stream()
                .filter(repayDetail -> DeductStatus.DEDUCT_SUCCESS.equals(repayDetail.getDeductStatus()) ||
                        DeductStatus.RECORD_SUCCESS.equals(repayDetail.getDeductStatus()))
                .collect(Collectors.groupingBy(PlanRepayDetail::getOrderNo));

        Integer repayAmount = 0;
        for (Map.Entry<String, List<PlanRepayDetail>> planRepayDetailEntry : repayDetailMap.entrySet()) {
            String orderNo = planRepayDetailEntry.getKey();
            List<PlanRepayDetail> repayDetailList = planRepayDetailEntry.getValue();
            LendOrder lendOrder = lendOrderMap.get(orderNo);
            OrderInfoResp orderInfoResp = orderInfoRespMap.get(orderNo);

            Map<String, OrderPlanResp> planInfoMap = orderInfoResp.getPlans().stream().collect(Collectors.toMap(OrderPlanResp::getStagePlanNo, Function.identity()));


            HtjrRepayQueryResponse.RepayResult repayResult = new HtjrRepayQueryResponse.RepayResult();
            Integer orderAmount = 0;
            List<HtjrRepayPlanItem> repayItems = Lists.newArrayList();

            for (PlanRepayDetail planRepayDetail : repayDetailList) {
                orderAmount += planRepayDetail.getRepayAmount();
                repayAmount += planRepayDetail.getRepayAmount();

                OrderPlanResp orderPlanResp = planInfoMap.get(planRepayDetail.getStagePlanNo());

                HtjrRepayPlanItem htjrRepayPlanItem = HtjrRepayPlanItem.builder()
                        .termNo(orderPlanResp.getStageNo())
                        .termAmount(planRepayDetail.getRepayAmount())
                        .termPrincipal(planRepayDetail.getPrinciple())
                        .termInterest(planRepayDetail.getFee())
                        .termPrinPenalty(planRepayDetail.getInterest() + planRepayDetail.getLateFee())
                        .termInterPenalty(0)
                        .termFee(planRepayDetail.getEarlySettleFee())
                        .termInsuranceAmount(0)
                        .termGuaranteeAmount(planRepayDetail.getWarrantyFee())
                        .termGuaranteeConsultAmount(0)
                        .termReductionAmount(0)
                        .shouldRepayDate(DateUtil.convert2Str(orderPlanResp.getRepaymentDate(), DateUtil.SECOND_DATE_FORMAT))
                        .build();

                if(StagePlanStatus.PAY_OFF.name().equals(orderPlanResp.getLendStatus())){
                    htjrRepayPlanItem.setOverdueDays(Math.max(DateUtil.getDiffDays(orderPlanResp.getRepaymentDate(), orderPlanResp.getRepaidAt()), 0));
                }else {
                    htjrRepayPlanItem.setOverdueDays(Math.max(DateUtil.getDiffDays(orderPlanResp.getRepaymentDate(), new Date()), 0));
                }

                repayItems.add(htjrRepayPlanItem);
            }

            repayResult.setRepayItems(repayItems);
            repayResult.setOutOrderNo(lendOrder.getSerial());
            repayResult.setAmount(orderAmount);
            repayResult.setStatus(HtjrRepayStatusEnum.SUCCESS.name());
            repayResult.setResult("success");

            repayResultList.add(repayResult);

        }

        HtjrRepayQueryResponse htjrRepayQueryResponse = new HtjrRepayQueryResponse();

        htjrRepayQueryResponse.setOutOrderNo(request.getRepayApplyNo());
        htjrRepayQueryResponse.setRepayStatus(HtjrRepayStatusEnum.SUCCESS.name());
        htjrRepayQueryResponse.setRepayResult("success");
        htjrRepayQueryResponse.setRepayAmount(repayAmount);
        htjrRepayQueryResponse.setReductionAmount(0);
        htjrRepayQueryResponse.setRepayResultList(repayResultList);
        htjrRepayQueryResponse.setUserId(lendOrders.get(0).getCuid());
        //主营还款默认为线下还款
        htjrRepayQueryResponse.setRepayWay(RepayWay.MANUAL_REPAY.equals(request.getRepayWay())?RepayWay.AO_OFFLINE.name():request.getRepayWay().name());

        // 获取渠道配置信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.HTJR_ROUTENAME);

        String repayResultNotify = channelConfig.getRepayConfig().getRepayResultNotify();
        // 获取渠道别名
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

        // 发起还款入账通知
        configNotifyService.egressPost(lendOrders.get(0).getChannel(), egressAlias, REPAY_RESULT_NOTIFY, repayResultNotify,
                JSON.toJSONString(htjrRepayQueryResponse), Maps.newHashMap(), null, true);
    }

    /**
     * 将请求转换为待处理的RabbitMQ响应对象。
     * <p>
     * 此方法目前仅用于构建一个空的RabbitMQ处理响应对象。具体的响应构建逻辑可能根据实际业务需求进行扩展。
     *
     * @param request 来自客户端的请求对象，当前未使用，但保留以备将来可能的使用。
     * @return 返回一个空的RabbitMQ处理响应对象。
     */
    @Override
    public Object convertToDo(Request request) {
        return RabbitMqProcessResponse.builder().build();
    }


    /**
     * 将给定的值转换为RabbitMqProcessResponse对象。
     * 此方法目前实现在不使用传入值的情况下创建一个空的RabbitMqProcessResponse对象。
     *
     * @param value 传入的值，当前实现中未使用。
     * @return 返回一个新的、空的RabbitMqProcessResponse对象。
     */
    @Override
    public RabbitMqProcessResponse convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }
}

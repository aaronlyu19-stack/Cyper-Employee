package cn.caijiajia.channelcore.openapi.mq.xykd;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.repayengine.RepayengineDelegator;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.constant.xykd.RepayStatus;
import cn.caijiajia.channelcore.openapi.entity.xykd.XykdRepayResultNotify;
import cn.caijiajia.channelcore.openapi.service.xykd.XykdNotifyService;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayNoticeService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author wuxiaoxing
 * @date 2022/11/6 19:04
 */
@RabbitMqHandler(routeName = SystemConstant.XYKD_ROUTENAME, routeKey = "channelcore.queue.repayengine.repayResult", describe = "【消息】入账结果消息")
public class XykdRepayResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayApplyResultMsg, RabbitMqProcessResponse> {
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private IRepayBasicService repayBasicService;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private RepayengineDelegator repayengineDelegator;
    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private XykdNotifyService notifyService;
    @Autowired
    private IRepayNoticeService repayNoticeService;

    @Override
    public void verifyParameter(RepayApplyResultMsg request) throws BizException {
        repayNoticeService.rebackNotice(request);
        if (CollectionUtils.isEmpty(request.getRepayDetailList())) {
            logger.warn("不存在还款入账明细列表，无需处理....");
            throw new BizException("不存在还款入账明细列表，无需处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(RepayApplyResultMsg request) throws ServiceException {
        logger.info("小赢接收入账结果结果消息 : {}", JSON.toJSON(request));
        //仅仅获取还款入账明细列表
        String channel = HttpReqContextLocal.getChannel();
        List<String> orderNos = request.getStageOrderNoList();
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);

//        Map<String, String> params = new HashMap<>();
//        params.put("bizSerial", request.getBizSerial());
//        RepayApplyResultResp repayApplyResultResp = repayengineDelegator.queryApplyResult(params);

        if (CollectionUtils.isNotEmpty(orderNos)) {
            for (String orderNo : orderNos) {
                LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(orderNo, channel);
                if (lendOrder == null) {
                    logger.warn("{}非本渠道入账订单，忽略", orderNo);
                    continue;
                }
                OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());

                //还款结果通知
                repayResultNotify(lendOrder, orderInfoResp, request, channelConfig);

                //结清更新为结清状态
                if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())
                        && !LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
                    lendBasicService.payOffByOrderNo(lendOrder.getOrderNo(), request.getFinishedTime());
                }
            }
        }

        return (RabbitMqProcessResponse) convertToDto(null);
    }

    private void repayResultNotify(LendOrder lendOrder, OrderInfoResp orderInfoResp, RepayApplyResultMsg request,
                                   ChannelConfig channelConfig) {
        List<PlanRepayDetail> planRepayDetails = CollectionUtils.isNotEmpty(request.getRepayDetailList()) ?
                request.getRepayDetailList().stream()
                        .filter(e -> lendOrder.getOrderNo().equals(e.getOrderNo()))
                        .collect(Collectors.toList()) : Lists.newArrayList();
        if (CollectionUtils.isEmpty(planRepayDetails)) {
            return;
        }

        List<PlanRepayDetail> successPlanRepayDetails = planRepayDetails.stream()
                .filter(e -> DeductStatus.DEDUCT_SUCCESS.equals(e.getDeductStatus()) || DeductStatus.RECORD_SUCCESS.equals(e.getDeductStatus()))
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(successPlanRepayDetails)) {
            return;
        }
        List<String> stagePlanNoList = planRepayDetails.stream().map(PlanRepayDetail::getStagePlanNo).collect(Collectors.toList());

        int repayAmount = orderInfoResp.getPlans()
                .stream()
                .filter(e -> stagePlanNoList.contains(e.getStagePlanNo()))
                .mapToInt(OrderPlanResp::getAmount)
                .sum();
        int successAmount = successPlanRepayDetails.stream().mapToInt(PlanRepayDetail::getRepayAmount).sum();

        List<Integer> stageNoList = orderInfoResp.getPlans().stream()
                .filter(e -> stagePlanNoList.contains(e.getStagePlanNo()))
                .map(OrderPlanResp::getStageNo)
                .collect(Collectors.toList());

        RepayOrder repayOrder = repayBasicService.queryByInnerSerial(request.getBizSerial());

        String status = repayAmount > successAmount ? RepayStatus.PART_PAID.name() : RepayStatus.SUCCESS.name();
        XykdRepayResultNotify xykdRepayResultNotify = XykdRepayResultNotify.builder()
                .xyUserId(lendOrder.getCuid())
                .loanOrderId(lendOrder.getSerial())
                .repaySource(Objects.nonNull(repayOrder) ? 1 : 2)
                .repayOrderId(Objects.nonNull(repayOrder) ? repayOrder.getSerial() : null)
                .repayNo(Objects.nonNull(repayOrder) ? repayOrder.getSerial() : request.getBizSerial())
                .status(status)
                .msg(RepayStatus.SUCCESS.name().equals(status) ? "success" : request.getMessage())
                .repayAmount(successAmount)
                .repayPeriods(StringUtils.join(stageNoList, ","))
                .build();
        notifyService.notify(lendOrder.getChannel(), channelConfig.getChannelBaseConfig().getEgressAlias(), "repayResultNotify",
                channelConfig.getRepayConfig().getRepayResultNotify(), channelConfig.getChannelBaseConfig().getAppId(),
                xykdRepayResultNotify);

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

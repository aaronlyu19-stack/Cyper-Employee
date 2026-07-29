package cn.caijiajia.channelcore.difference.yqg.processor.rabbitmq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.yqg.constants.repay.RepayOrderStatus;
import cn.caijiajia.channelcore.difference.yqg.constants.repay.RepayType;
import cn.caijiajia.channelcore.difference.yqg.entity.repay.YqgRepayResultResponse;
import cn.caijiajia.channelcore.difference.yqg.service.YqgNotifyService;
import cn.caijiajia.channelcore.difference.yqg.service.lend.YqgLendResultService;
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
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayNoticeService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.PriceFormatUtils;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.msg.PayResultItem;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author wuxiaoxing
 * @date 2022/11/6 19:04
 */
@RabbitMqHandler(routeName = SystemConstant.YQG_ROUTENAME, routeKey = "channelcore.queue.repayengine.repayResult", describe = "【消息】入账结果消息")
public class YqgRepayResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayApplyResultMsg, RabbitMqProcessResponse> {
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private IRepayBasicService repayBasicService;
    @Autowired
    private YqgLendResultService yqgLendResultService;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private RepayengineDelegator repayengineDelegator;
    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private YqgNotifyService yqgNotifyService;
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
        logger.info("洋钱罐接收入账结果结果消息 : {}", JSON.toJSON(request));
        //仅仅获取还款入账明细列表
        String channel = HttpReqContextLocal.getChannel();
        List<String> orderNos = request.getStageOrderNoList();
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);

        RepayOrder repayOrder = repayBasicService.queryByInnerSerial(request.getBizSerial());
        if (Objects.nonNull(repayOrder)) {
            logger.warn("{}线上主动还款，忽略", repayOrder.getSerial());
            return (RabbitMqProcessResponse) convertToDto(null);
        }

        Map<String, String> params = new HashMap<>();
        params.put("bizSerial", request.getBizSerial());
        RepayApplyResultResp repayApplyResultResp = repayengineDelegator.queryApplyResult(params);

        if (CollectionUtils.isNotEmpty(orderNos)) {
            for (String orderNo : orderNos) {
                LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(orderNo, channel);
                if (lendOrder == null) {
                    logger.warn("{}非本渠道入账订单，忽略", orderNo);
                    continue;
                }
                OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());

                //还款结果通知
                repayResultNotify(lendOrder, orderInfoResp, request, repayApplyResultResp, channelConfig);

                //结清更新为结清状态
                if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())
                        && !LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
                    lendBasicService.payOffByOrderNo(lendOrder.getOrderNo(), request.getFinishedTime());
                    // 订单状态通知
                    lendOrder = lendBasicService.queryBySerialAndChannel(lendOrder.getSerial(), lendOrder.getChannel());
                    yqgLendResultService.convertLoanStatusNotify(lendOrder, channelConfig);
                }

                // 还款计划通知
                yqgLendResultService.convertRepayPlanNotify(orderInfoResp, lendOrder, channelConfig);
            }
        }

        return (RabbitMqProcessResponse) convertToDto(null);
    }

    private void repayResultNotify(LendOrder lendOrder, OrderInfoResp orderInfoResp, RepayApplyResultMsg request,
                                   RepayApplyResultResp repayApplyResultResp, ChannelConfig channelConfig) {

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

        List<PayResultItem> payResultItemList = request.getPayResultItemList();

        YqgRepayResultResponse yqgRepayResultResponse = YqgRepayResultResponse.builder()
                .orderNo(lendOrder.getSerial())
                .agencyRepayNo(request.getBizSerial())
                .bankCard(CollectionUtils.isNotEmpty(payResultItemList) ? payResultItemList.get(0).getPayInstrumentNo() : null)
                .build();

        List<YqgRepayResultResponse.RepayDetail> repayDetails = Lists.newArrayList();
        Integer amount = 0;
        Integer principal = 0;
        Integer interest = 0;
        Integer serviceFee = 0;
        Integer overdueInterest = 0;
        Integer otherFee = 0;
        for (PlanRepayDetail stagePlanVo : successPlanRepayDetails) {
            OrderPlanResp planInfo = orderInfoResp.getPlans().stream()
                    .filter(e -> e.getStagePlanNo().equals(stagePlanVo.getStagePlanNo()))
                    .findFirst().orElse(null);
            assert planInfo != null;
            repayDetails.add(YqgRepayResultResponse.RepayDetail.builder()
                    .periodNo(planInfo.getStageNo())
                    .type(planInfo.getAmount().equals(stagePlanVo.getRepayAmount()) ? 1 : 2)
                    .amount(stagePlanVo.getRepayAmount())
                    .principal(stagePlanVo.getPrinciple())
                    .interest(stagePlanVo.getFee())
                    .overdueInterest(stagePlanVo.getInterest())
                    .serviceFee(stagePlanVo.getWarrantyFee())
                    .otherFee(stagePlanVo.getLateFee() + stagePlanVo.getEarlySettleFee())
                    .tag(0)
                    .reduceFee(0)
                    .remark(String.format("含本金%s元，利息%s元，服务费%s元，罚息%s元，其他费用%s元",
                            PriceFormatUtils.getStringFormatValue(stagePlanVo.getPrinciple(), true),
                            PriceFormatUtils.getStringFormatValue(stagePlanVo.getFee(), true),
                            PriceFormatUtils.getStringFormatValue(stagePlanVo.getWarrantyFee(), true),
                            PriceFormatUtils.getStringFormatValue(stagePlanVo.getInterest(), true),
                            PriceFormatUtils.getStringFormatValue(stagePlanVo.getLateFee() + stagePlanVo.getEarlySettleFee(), true)))
                    .build());

            amount += stagePlanVo.getRepayAmount();
            principal += stagePlanVo.getPrinciple();
            interest += stagePlanVo.getFee();
            serviceFee += stagePlanVo.getWarrantyFee();
            overdueInterest += stagePlanVo.getInterest();
            otherFee += stagePlanVo.getLateFee() + stagePlanVo.getEarlySettleFee();

        }

        yqgRepayResultResponse.setAmount(amount);
        yqgRepayResultResponse.setPrincipal(principal);
        yqgRepayResultResponse.setInterest(interest);
        yqgRepayResultResponse.setServiceFee(serviceFee);
        yqgRepayResultResponse.setOverdueInterest(overdueInterest);
        yqgRepayResultResponse.setOtherFee(otherFee);
        yqgRepayResultResponse.setSuccessTime(repayApplyResultResp.getUpdateAt().getTime());
        yqgRepayResultResponse.setReduceFee(0);
        yqgRepayResultResponse.setTag(0);
        convertStatusAndType(yqgRepayResultResponse, orderInfoResp, successPlanRepayDetails, request);
        yqgRepayResultResponse.setRemark(String.format("含本金%s元，利息%s元，服务费%s元，罚息%s元，其他费用%s元",
                PriceFormatUtils.getStringFormatValue(yqgRepayResultResponse.getPrincipal(), true),
                PriceFormatUtils.getStringFormatValue(yqgRepayResultResponse.getInterest(), true),
                PriceFormatUtils.getStringFormatValue(yqgRepayResultResponse.getServiceFee(), true),
                PriceFormatUtils.getStringFormatValue(yqgRepayResultResponse.getOverdueInterest(), true),
                PriceFormatUtils.getStringFormatValue(yqgRepayResultResponse.getOtherFee(), true)));
        yqgRepayResultResponse.setRepayDetails(repayDetails);
        yqgNotifyService.notify(channelConfig.getChannelBaseConfig().getEgressAlias(), channelConfig.getRepayConfig().getRepayResultNotify(),
                channelConfig.getChannelBaseConfig().getAppId(), JSON.toJSONString(yqgRepayResultResponse));
    }

    public void convertStatusAndType(YqgRepayResultResponse yqgRepayResultResponse, OrderInfoResp orderInfoResp,
                                     List<PlanRepayDetail> successPlanRepayDetails, RepayApplyResultMsg request) {
        List<String> successStagePlanNoList = successPlanRepayDetails.stream().map(PlanRepayDetail::getStagePlanNo).collect(Collectors.toList());
        int totalAmtDue = orderInfoResp.getPlans().stream()
                .filter(e -> successStagePlanNoList.contains(e.getStagePlanNo()))
                .mapToInt(OrderPlanResp::getAmount).sum();
        if (totalAmtDue > yqgRepayResultResponse.getAmount()) {
            yqgRepayResultResponse.setStatus(RepayOrderStatus.PART_SUCCESS.getCode());
            yqgRepayResultResponse.setRemark(RepayOrderStatus.PART_SUCCESS.getDesc());
        } else {
            yqgRepayResultResponse.setStatus(RepayOrderStatus.SUCCESS.getCode());
            yqgRepayResultResponse.setRemark(RepayOrderStatus.SUCCESS.getDesc());
        }

        if (RepayWay.AUTO_DEDUCT.equals(request.getRepayWay())) {
            yqgRepayResultResponse.setType(RepayType.DEDUCT.getCode());
        } else if (RepayWay.AO_OFFLINE.equals(request.getRepayWay()) ||
                RepayWay.MANUAL_DEDUCT.equals(request.getRepayWay()) ||
                RepayWay.MANUAL_REPAY.equals(request.getRepayWay())) {
            yqgRepayResultResponse.setType(RepayType.OFFLINE.getCode());
        } else {
            OrderPlanResp planInfo = orderInfoResp.getPlans().stream()
                    .filter(e -> Objects.equals(e.getStageNo(), orderInfoResp.getTotalStage()))
                    .findFirst().orElse(null);
            if (successPlanRepayDetails.size() == 1) {
                yqgRepayResultResponse.setType(RepayType.SINGLE.getCode());
            } else {
                if (StageOrderStatus.PAY_OFF.name().equals(orderInfoResp.getLendStatus())
                        && Objects.nonNull(planInfo)
                        && Objects.nonNull(planInfo.getRepaymentDate())
                        && Objects.nonNull(planInfo.getRepaidAt())
                        && planInfo.getRepaidAt().before(planInfo.getRepaymentDate())) {
                    yqgRepayResultResponse.setType(RepayType.EARLY.getCode());
                } else {
                    yqgRepayResultResponse.setType(RepayType.MULTIPLE.getCode());
                }
            }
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

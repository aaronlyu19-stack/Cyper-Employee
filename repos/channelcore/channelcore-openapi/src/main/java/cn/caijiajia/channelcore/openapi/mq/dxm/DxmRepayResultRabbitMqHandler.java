package cn.caijiajia.channelcore.openapi.mq.dxm;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRepayQueryResponse;
import cn.caijiajia.channelcore.openapi.service.dxm.DxmRepayService;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayNoticeService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.paymentengine.common.response.CardBinResp;
import cn.caijiajia.paymentengine.feignclient.CardBinFeignClient;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.msg.PayResultItem;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author wuxiaoxing
 * @date 2022/11/6 19:04
 */
@RabbitMqHandler(routeName = SystemConstant.DXM_ROUTENAME, routeKey = "channelcore.queue.repayengine.repayResult", describe = "【消息】入账结果消息")
public class DxmRepayResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayApplyResultMsg, RabbitMqProcessResponse> {
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private IRepayBasicService repayBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private ICardBasicService cardBasicService;
    @Autowired
    private DxmRepayService dxmRepayService;
    @Autowired
    private IRepayNoticeService repayNoticeService;
    @Autowired
    private CardBinFeignClient cardBinFeignClient;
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
        logger.info("度小满接收入账结果结果消息 : {}", JSON.toJSON(request));
        //仅仅获取还款入账明细列表
        String channel = HttpReqContextLocal.getChannel();
        List<String> orderNos = request.getStageOrderNoList();

        RepayOrder repayOrder = repayBasicService.queryByInnerSerial(request.getBizSerial());
        if (Objects.nonNull(repayOrder)) {
            logger.warn("{} 线上主动还款，忽略", repayOrder.getSerial());
            return (RabbitMqProcessResponse) convertToDto(null);
        }

        if (CollectionUtils.isNotEmpty(orderNos)) {
            for (String orderNo : orderNos) {
                LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(orderNo, channel);
                if (lendOrder == null) {
                    logger.warn("{}非本渠道入账订单，忽略", orderNo);
                    continue;
                }
                OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());

                //还款结果通知
                repayResultNotify(lendOrder, request);

                //结清更新为结清状态
                if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())
                        && !LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
                    lendBasicService.payOffByOrderNo(lendOrder.getOrderNo(), request.getFinishedTime());
                }
            }
        }

        return (RabbitMqProcessResponse) convertToDto(null);
    }

    private void repayResultNotify(LendOrder lendOrder, RepayApplyResultMsg request) {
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

        int successAmount = successPlanRepayDetails.stream().mapToInt(PlanRepayDetail::getRepayAmount).sum();
        int successPrincipal = successPlanRepayDetails.stream().mapToInt(PlanRepayDetail::getPrinciple).sum();

        DxmRepayQueryResponse dxmRepayQueryResponse = DxmRepayQueryResponse.builder()
                .repayOrderId(null)
                .instLoanId(lendOrder.getSerial())
                .customerId(Long.valueOf(lendOrder.getCuid()))
                .instRepayOrderId(request.getBizSerial())
                .repaymentAmount((long) successAmount)
                .repaymentPrincipalAmount((long) successPrincipal)
                .repaymentWay(convertRepaymentWay(request))
                .status(1)
                .repaymentRealTime(DateUtil.convert2Str(request.getFinishedTime(), DateUtil.STANDARD_DATE_TIME_FORMAT))
                .repayDate(DateUtil.convert2Str(request.getFinishedTime(), DateUtil.STANDARD_DATE_FORMAT))
                .build();
        List<PayResultItem> payResultItemList = request.getPayResultItemList();
        if (CollectionUtils.isNotEmpty(payResultItemList)) {
            PayResultItem payResultItem = payResultItemList.get(0);
            if (PayType.DEBIT_CARD.equals(payResultItem.getPayType())) {
                CardBinResp cardBin = cardBinFeignClient.getCardBin(payResultItem.getPayInstrumentNo(), CardType.DEBIT.name(), false);
                if (Objects.nonNull(cardBin) && Objects.nonNull(cardBin.getBankShortName())) {
                    dxmRepayQueryResponse.setBankcardInfo(DxmRepayQueryResponse.BankcardInfo.builder()
                            .bankcard(payResultItem.getPayInstrumentNo())
                            .bankName(cardBin.getBankShortName())
                            .build());
                }
            }
        }
        dxmRepayService.repayResultNotify(lendOrder.getChannel(), dxmRepayQueryResponse);
    }

    private Integer convertRepaymentWay(RepayApplyResultMsg request) {
        if (request.getRepayWay() == RepayWay.AUTO_DEDUCT) {
            return 2;
        }
        return 3;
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

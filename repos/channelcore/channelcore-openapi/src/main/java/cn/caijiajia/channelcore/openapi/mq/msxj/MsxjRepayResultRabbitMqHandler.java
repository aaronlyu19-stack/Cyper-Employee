package cn.caijiajia.channelcore.openapi.mq.msxj;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.openapi.entity.msxj.MsxjRepayAccountResponse;
import cn.caijiajia.channelcore.openapi.service.msxj.MsxjRepayAccountService;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayNoticeService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.msg.PayResultItem;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.config.constants.RouteKey.REPAY_ACCOUNT_NOTIFY;

/**
 * 入账结果消息
 *
 * @author wuxiaoxing
 * @date 2022/11/6 19:04
 */
@RabbitMqHandler(routeName = SystemConstant.MSXJ_ROUTENAME, routeKey = "channelcore.queue.repayengine.repayResult", describe = "【消息】入账结果消息")
public class MsxjRepayResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayApplyResultMsg, RabbitMqProcessResponse> {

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
    private MsxjRepayAccountService msxjRepayAccountService;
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
        logger.info("{}接收入账结果结果消息 : {}",SystemConstant.MSXJ_ROUTENAME,JSON.toJSON(request));
        // 根据业务序列号查询还款订单
        RepayOrder repayOrder = repayBasicService.queryByInnerSerial(request.getBizSerial());
        // 如果找到相关还款订单，并且是线上主动还款，则忽略处理
        if (Objects.nonNull(repayOrder)) {
            logger.warn("{} 线上主动还款，忽略", repayOrder.getSerial());
            return (RabbitMqProcessResponse) convertToDto(null);
        }
        // 获取渠道配置信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.MSXJ_ROUTENAME);

        // 遍历还款订单号列表
        for (String stageOrderNo : request.getStageOrderNoList()) {
            // 根据订单号和渠道名称查询贷款订单
            LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(stageOrderNo, SystemConstant.MSXJ_ROUTENAME);
            // 如果贷款订单不存在，则继续处理下一个订单号
            if (Objects.isNull(lendOrder)) {
                continue;
            }
            // 筛选出还款成功的详细信息列表
            List<PlanRepayDetail> successRepayDetailList = request.getRepayDetailList().stream()
                    .filter(repayDetail -> stageOrderNo.equals(repayDetail.getOrderNo()) &&
                            (DeductStatus.DEDUCT_SUCCESS.equals(repayDetail.getDeductStatus()) || DeductStatus.RECORD_SUCCESS.equals(repayDetail.getDeductStatus())))
                    .collect(Collectors.toList());
            // 如果没有还款成功的详细信息，则继续处理下一个订单号
            if (CollectionUtils.isEmpty(successRepayDetailList)) {
                continue;
            }
            // 发送还款入账通知
            repayAccountNotify(lendOrder, request, successRepayDetailList, channelConfig);

        }

        // 返回空的处理结果
        return convertToDto(null);
    }

    private void repayAccountNotify(LendOrder lendOrder, RepayApplyResultMsg request, List<PlanRepayDetail> successRepayDetailList,
                                   ChannelConfig channelConfig) {
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());

        //结清更新为结清状态
        if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())
                && !LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
            lendBasicService.payOffByOrderNo(lendOrder.getOrderNo(), request.getFinishedTime());
        }

        Map<String, Integer> stageNoMap = Maps.newHashMap();
        for (OrderPlanResp plan : orderInfoResp.getPlans()) {
            stageNoMap.put(plan.getStagePlanNo(), plan.getStageNo());
        }

        RepayQueryResponse repayQueryResponse = new RepayQueryResponse();
        repayQueryResponse.setThirdOrderNo(lendOrder.getSerial());
        repayQueryResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        repayQueryResponse.setRemark(request.getMessage());
        repayQueryResponse.setResultTime(request.getFinishedTime().getTime());
        repayQueryResponse.setUserId(lendOrder.getCuid());

        Integer successAmount = 0;
        Integer principal = 0;
        Integer fee = 0;
        Integer warrantyFee = 0;
        Integer interest = 0;
        Integer lateFee = 0;
        Integer prepaymentFee = 0;
        List<RepayQueryResponse.RepayDetail> repayDetailList = Lists.newArrayList();
        for (PlanRepayDetail planRepayDetail : successRepayDetailList) {
            repayDetailList.add(RepayQueryResponse.RepayDetail.builder()
                    .stage(stageNoMap.get(planRepayDetail.getStagePlanNo()))
                    .repayAmount(planRepayDetail.getRepayAmount())
                    .principle(planRepayDetail.getPrinciple())
                    .fee(planRepayDetail.getFee())
                    .lateFee(planRepayDetail.getLateFee())
                    .interest(planRepayDetail.getInterest())
                    .warrantyFee(planRepayDetail.getWarrantyFee())
                    .earlySettleFee(planRepayDetail.getEarlySettleFee())
                    .build());
            successAmount += planRepayDetail.getRepayAmount();
            principal += planRepayDetail.getPrinciple();
            fee += planRepayDetail.getFee();
            interest += planRepayDetail.getInterest();
            warrantyFee += planRepayDetail.getWarrantyFee();
            lateFee += planRepayDetail.getLateFee();
            prepaymentFee += planRepayDetail.getEarlySettleFee();

        }
        repayQueryResponse.setPrincipal(principal);
        repayQueryResponse.setInterest(interest);
        repayQueryResponse.setFee(fee);
        repayQueryResponse.setLateFee(lateFee);
        repayQueryResponse.setWarrantyFee(warrantyFee);
        repayQueryResponse.setPrepaymentFee(prepaymentFee);
        repayQueryResponse.setSuccessAmount(successAmount);
        repayQueryResponse.setFailAmount(0);
        repayQueryResponse.setRepayDetailList(repayDetailList);
        repayQueryResponse.setRepayWay(request.getRepayWay());
        repayQueryResponse.setInnerSerial(request.getBizSerial());
        repayQueryResponse.setOrderInfoResp(orderInfoResp);

        repayQueryResponse.setCreateTime(successRepayDetailList.get(0).getDeductStartedAt().getTime());

        String repayResultNotify = channelConfig.getRepayConfig().getRepayResultNotify();
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

        String repayType = "002";
        if(StageOrderStatus.PAY_OFF.name().equals(orderInfoResp.getLendStatus())){
            OrderPlanResp planResp = orderInfoResp.getPlans().stream()
                    .filter(orderPlanResp -> orderPlanResp.getStageNo() == orderInfoResp.getTotalStage()).findFirst().orElse(null);
            if(Objects.nonNull(planResp) &&
                    StagePlanStatus.PAY_OFF.name().equals(planResp.getLendStatus()) &&
                    planResp.getRepaidAt().after(planResp.getRepaymentDate())){
                repayType = "003";
             }
        }

        String cardNo = null;
        String cardType = null;

        for (PayResultItem payResultItem : request.getPayResultItemList()) {
            cardNo = payResultItem.getPayInstrumentNo();
            if(PayType.DEBIT_CARD.equals(payResultItem.getPayType())){
                cardType = "001";
                break;
            }
            if(PayType.WECHAT_PAY.equals(payResultItem.getPayType())){
                cardType = "003";
            }
            if(PayType.ALIPAY_API.equals(payResultItem.getPayType())){
                cardType = "002";
            }
        }

        MsxjRepayAccountResponse repayAccountResponse = msxjRepayAccountService.repayAccount(repayQueryResponse, repayType, cardNo, cardType);
        // 发起还款入账通知
        configNotifyService.egressPost(lendOrder.getChannel(), egressAlias, REPAY_ACCOUNT_NOTIFY, repayResultNotify,
                JSON.toJSONString(repayAccountResponse), Maps.newHashMap(), null, true);
    }

    /**
     * 将请求转换为待处理的RabbitMQ响应对象。
     *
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

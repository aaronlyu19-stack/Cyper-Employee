package cn.caijiajia.channelcore.difference.ppd.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.entity.mqdto.PPdActiveRepayNotifyBo;
import cn.caijiajia.channelcore.difference.ppd.service.PpdRepayNotifyService;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LoanAccrualRabbitMqRequest;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.enums.LimitChangeEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import groovy.transform.builder.Builder;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.*;

@RabbitMqHandler(routeName = PPdSystemConstant.RouteName_Code, routeKey = "channelcore.queue.order.repayResult", describe = "【消息】拍拍贷入账结果消息")
public class PPdRepayengineResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayApplyResultMsg, RabbitMqProcessResponse> {
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private ChannelcoreProductImpl channelcoreProductImpl;
    @Autowired
    private IRepayBasicService repayBasicService;
    @Autowired
    private PpdRepayNotifyService ppdRepayNotifyService;
    @Override
    public void verifyParameter(RepayApplyResultMsg request) throws BizException {
        if (CollectionUtils.isEmpty(request.getRepayDetailList())) {
            logger.warn("不存在还款入账明细列表，无需处理....");
            throw new BizException("不存在还款入账明细列表，无需处理....");
        }
    }
    @Override
    public RabbitMqProcessResponse handle(RepayApplyResultMsg request) throws ServiceException {
        logger.info("拍拍贷接收入账结果结果消息 : " + JSON.toJSONString(request));
        List<PlanRepayDetail> repayDetailList = request.getRepayDetailList();
        if (CollectionUtils.isEmpty(repayDetailList)) {
            return RabbitMqProcessResponse.builder().build();
        }
        RepayOrder repayOrder = repayBasicService.queryByInnerSerial(request.getBizSerial());

        Map<String, HashSet<TradeMsgData>> orders = new HashMap<String, HashSet<TradeMsgData>>();
        for (PlanRepayDetail repayDetail : repayDetailList) {
            String orderNo = repayDetail.getOrderNo();
            LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(orderNo, HttpReqContextLocal.getChannel());
            if (null == lendOrder) {
                logger.warn("警告! order_no:{}不存在" ,orderNo );
                continue;
            }
            ///// 订单结清状态变更
            OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(orderNo).build());
            if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())) {
                lendBasicService.payOffByOrderNo(orderNo, request.getFinishedTime());
            }
            //{"CH2020***":[10,20,20]}
            List<OrderPlanResp> plans = orderInfoResp.getPlans();
            OrderPlanResp plan = plans.stream().filter(planTemp -> repayDetail.getStagePlanNo().equals(planTemp.getStagePlanNo())).findFirst().get();
            if (orders.get(repayDetail.getOrderNo()) == null) {
                HashSet<TradeMsgData> tradeMsg = new HashSet<TradeMsgData>();
                TradeMsgData data = new TradeMsgData();
                data.setStage(plan.getStageNo());
                data.setRepaymentDate(plan.getRepaymentDate());
                data.setStageOrderNo(repayDetail.getOrderNo());
                tradeMsg.add(data);
                orders.put(repayDetail.getOrderNo(), tradeMsg);
            } else {
                HashSet<TradeMsgData> tradeMsg = orders.get(repayDetail.getOrderNo());
                TradeMsgData data = new TradeMsgData();
                data.setStage(plan.getStageNo());
                data.setRepaymentDate(plan.getRepaymentDate());
                data.setStageOrderNo(repayDetail.getOrderNo());
                tradeMsg.add(data);
                orders.put(repayDetail.getOrderNo(), tradeMsg);
            }

        }
        //如果是主动还款则不推送
        if (RepayWay.MANUAL_REPAY == request.getRepayWay() && Objects.nonNull(repayOrder)) {
            return (RabbitMqProcessResponse) convertToDto(null);
        }

        Iterator<Map.Entry<String, HashSet<TradeMsgData>>> iterator= orders.entrySet().iterator();
        while (iterator.hasNext()){
            Map.Entry<String, HashSet<TradeMsgData>> entry = iterator.next();
            String orderNo=entry.getKey();

            LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(orderNo, HttpReqContextLocal.getChannel());
            if(lendOrder==null){
                logger.warn("{}非本渠道入账订单，忽略",orderNo);
                continue;
            }

            ppdRepayNotifyService.deductRepayResultNotify(lendOrder,request);
            // 还款成功后 推送 单计提通知 [还款成功、借款成功、逾期]
            LoanAccrualRabbitMqRequest req = new LoanAccrualRabbitMqRequest();
            req.setChannel(lendOrder.getChannel());
            req.setOrderNos(Arrays.asList(orderNo));
            req.setLimitChangeType(LimitChangeEnum.UP);
            req.setUid(lendOrder.getUid());
            channelcoreProductImpl.sendRouterEventExceedMsg(lendOrder.getChannel(), "channelcore.queue.loanCalc", req);
        }
        return (RabbitMqProcessResponse) convertToDto(null);
    }

    @Builder
    @Getter
    @Setter
    private static class TradeMsgData {
        /**
         * 期数
         **/
        private Integer stage;
        /**
         * 借据号
         **/
        private String stageOrderNo;
        /**
         * 还款日期
         **/
        private Date repaymentDate;

        @Override
        public int hashCode() {
            return Objects.hash(stageOrderNo, stage);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o){
                return true;
            }
            if (o == null){
                return false;
            }
            if( this.getClass()!=o.getClass()){
                return false;
            }
            TradeMsgData that = (TradeMsgData) o;
            return Objects.equals(stage, that.stage) &&
                    Objects.equals(stageOrderNo, that.stageOrderNo) &&
                    Objects.equals(repaymentDate, that.repaymentDate);
        }
    }

    private PPdActiveRepayNotifyBo convertDtoActiveRepay(List<OrderPlanResp> stagesPlan) {
        PPdActiveRepayNotifyBo activeRepayNotify = PPdActiveRepayNotifyBo.builder().build();
        stagesPlan.forEach(plan -> {
            activeRepayNotify.setAmount((null == activeRepayNotify.getAmount()) ? plan.getAmount() :
                    (activeRepayNotify.getAmount() + plan.getAmount()));
            activeRepayNotify.setPrincipleAmount((null == activeRepayNotify.getPrincipleAmount()) ? plan.getPrincipal() :
                    (activeRepayNotify.getPrincipleAmount() + plan.getPrincipal()));
            activeRepayNotify.setInterestFee((null == activeRepayNotify.getInterestFee()) ? plan.getFee() :
                    (activeRepayNotify.getInterestFee() + plan.getFee()));
            //// 总逾期
            if (null == activeRepayNotify.getOverdueFee()) {
                activeRepayNotify.setOverdueFee(plan.getLateFee() + plan.getInterest());
            } else {
                activeRepayNotify.setOverdueFee(plan.getLateFee() + plan.getInterest()
                        + activeRepayNotify.getOverdueFee());
            }
            /// 其它费用
            if (null == activeRepayNotify.getOtherFee()) {
                activeRepayNotify.setOtherFee(plan.getPrepaymentFee() + plan.getWarrantyFee());
            } else {
                activeRepayNotify.setOtherFee(plan.getPrepaymentFee() + plan.getWarrantyFee()
                        + activeRepayNotify.getOtherFee());
            }
        });
        activeRepayNotify.setOverdueList(Maps.newHashMap());
        activeRepayNotify.setRemark(String.format("本金:%s元，利息%s元", formatAmount(activeRepayNotify.getPrincipleAmount()),
                formatAmount(activeRepayNotify.getInterestFee())));
        return activeRepayNotify;
    }

    private String formatAmount(Integer intValue) {
        double doubleValue = BigDecimal.valueOf(intValue).divide(BigDecimal.valueOf(100))
                .doubleValue();
        DecimalFormat percentFormat = new DecimalFormat("0.00");

        return percentFormat.format(doubleValue);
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

package cn.caijiajia.channelcore.difference.didi.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.RepayQueryHandlerService;
import cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant;
import cn.caijiajia.channelcore.difference.didi.entity.mqdto.DidiNotiOutDTO;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.repay.AmountInfo;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.repay.DidiRepayResultNotifyBo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.repayengine.common.vo.StagePlanVo;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 还款结果推送处理器
 */
@RabbitMqHandler(routeName = DidiSystemConstant.RouteName_Code, routeKey = "channelcore.queue.repayResult", describe = "【消息】滴滴还款结果消息")
public class DidiRepayResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayResultRabbitMqRequest, RabbitMqProcessResponse> {

    @Resource
    private IUserService userService;
    @Resource
    private IRepayBasicService repayBasicService;
    @Resource
    private CommonService commonService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private ChannelcoreProductImpl channelcoreProductImpl;
    @Resource
    private ICardBasicService cardBasicService;
    @Resource
    private RepayQueryHandlerService repayQueryHandlerService;


    @Override
    public void verifyParameter(RepayResultRabbitMqRequest request) throws BizException {
        RepayResultRabbitMqRequest req = (RepayResultRabbitMqRequest) request;
        UserInfo userInfo = userService.queryByUid(req.getUid());
        if (userInfo == null) {
            logger.warn("非api渠道用户，拒绝处理....");
            throw new BizException("非api渠道用户，拒绝处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(RepayResultRabbitMqRequest request) {
        logger.info("滴滴接收还款结果消息 : {}", JSON.toJSON(request));

        //由于轮询结果时已经更新了还款订单状态，所以不需要执行公共更新操作了
        //这条消息并没有解析到channel
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(request.getRepaymentId(), request.getChannel());
        LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(repayOrder.getOrderNo(), repayOrder.getChannel());
        DidiRepayResultNotifyBo didiRepayResultNotifyBo = DidiRepayResultNotifyBo.builder().build();
        didiRepayResultNotifyBo.setRepayOrderId(repayOrder.getSerial());
        didiRepayResultNotifyBo.setLoanOrderId(lendOrder.getSerial());
        didiRepayResultNotifyBo.setPayType(1);
        didiRepayResultNotifyBo.setPayChannel(1);
        UserInfo userInfo = userService.queryByUid(repayOrder.getUid());
        didiRepayResultNotifyBo.setPayChannelAccountId(userInfo.getDefaultRepayCard());
        didiRepayResultNotifyBo.setLoanNumbers(repayOrder.getStages().replace("[", "").replace("]", ""));
        didiRepayResultNotifyBo.setRepayTime(DateUtil.convertStandardString(repayOrder.getCreatedAt()));
        didiRepayResultNotifyBo.setCutPeriodFlag(0);
        RepayQueryResponse repayQueryResponse = repayQueryHandlerService.handle(RepayQueryRequest.builder().userId(repayOrder.getCuid()).repaymentId(repayOrder.getSerial()).build());
        if (RepayOrderStatusEnum.PROCESSING.name().equals(repayOrder.getStatus())) {
            didiRepayResultNotifyBo.setStatus(2);
        } else if (RepayOrderStatusEnum.REPAY_SUCCESS.name().equals(repayOrder.getStatus())) {
            didiRepayResultNotifyBo.setStatus(1);
            didiRepayResultNotifyBo.setTranDate(DateUtil.formatDate(repayOrder.getUpdatedAt(), DateUtil.STANDARD_DATE_FORMAT));
            didiRepayResultNotifyBo.setTranSerNum(repayOrder.getInnerSerial());
            List<DidiRepayResultNotifyBo.RepayDetail> repayDetails = new ArrayList<>();
            didiRepayResultNotifyBo.setRepayDetails(repayDetails);
            //获取还款计划
            List<Integer> stages = request.getPeriodNos();
            OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());
            List<OrderPlanResp> planRespList = orderInfoResp.getPlans()
                    .stream()
                    .filter(plan -> stages.contains(plan.getStageNo())).collect(Collectors.toList());
            AmountInfo totalAmountInfo = new AmountInfo();
            logger.info("本次还款包含的分期为：{}", JSON.toJSON(planRespList));
            for (OrderPlanResp plan : planRespList) {
                DidiRepayResultNotifyBo.RepayDetail detail = new DidiRepayResultNotifyBo.RepayDetail();
                //金额以入账金额为准
                StagePlanVo repayDetail=request.getRepayApplyResultResp().getRepayDetailList().stream().filter(repayDetailTemp->plan.getStagePlanNo().equals(repayDetailTemp.getStagePlanNo())).findFirst().get();
                detail.setLoanNumber(plan.getStageNo());
                detail.setRepayAmountInfo(
                        AmountInfo.builder()
                                .totalAmount(repayDetail.getRepayAmount())
                                .principal(repayDetail.getPrinciple())
                                .interest(repayDetail.getFee())
                                .principalPenalty(repayDetail.getLateFee() + repayDetail.getInterest())
                                .guaranteeFee(repayDetail.getWarrantyFee())
                                .advanceClearFee(repayDetail.getEarlySettleFee())
                                .build()

                );
                totalAmountInfo.setTotalAmount(totalAmountInfo.getTotalAmount() + repayDetail.getRepayAmount());
                totalAmountInfo.setPrincipal(totalAmountInfo.getPrincipal() + repayDetail.getPrinciple());
                totalAmountInfo.setInterest(totalAmountInfo.getInterest() + repayDetail.getFee());
                totalAmountInfo.setPrincipalPenalty(totalAmountInfo.getPrincipalPenalty() + repayDetail.getLateFee() + repayDetail.getInterest());
                totalAmountInfo.setGuaranteeFee(totalAmountInfo.getGuaranteeFee() + repayDetail.getWarrantyFee());
                totalAmountInfo.setAdvanceClearFee(totalAmountInfo.getAdvanceClearFee() + repayDetail.getEarlySettleFee());
                detail.setPayPenalty(Long.valueOf(repayDetail.getLateFee() + repayDetail.getInterest()));
                detail.setPaidOff("PAY_OFF".equals(plan.getLendStatus()) ? 2 : 1);
                repayDetails.add(detail);
            }
            didiRepayResultNotifyBo.setTotalRepayAmountInfo(totalAmountInfo);
        } else {
            didiRepayResultNotifyBo.setStatus(0);
            didiRepayResultNotifyBo.setMessage(repayQueryResponse.getReasonMsg());
            didiRepayResultNotifyBo.setCode("ZRR10");
        }

        //推送还款结果
        String channel = repayOrder.getChannel();
        DidiNotiOutDTO notifOut = commonService.egressPost(channel, "repayResultNotify", didiRepayResultNotifyBo, DidiNotiOutDTO.class);
        if (notifOut == null || 10000 != notifOut.getErrorCode()) {
            throw new ServiceException(new RuntimeException(notifOut.getErrorMsg()));
        }
        return convertToDto(null);
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public RabbitMqProcessResponse convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }


}

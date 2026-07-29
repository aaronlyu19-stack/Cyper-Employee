package cn.caijiajia.channelcore.difference.liantong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.entity.mqdto.LiantongNotifOutDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.mqdto.LiantongRepayResultNotifyBo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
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
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@RabbitMqHandler(routeName = LiantongSystemConstant.RouteName_Code, routeKey = "channelcore.queue.order.repayResult", describe = "【消息】联通入账结果消息")
public class LiantongRepayengineResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayApplyResultMsg, RabbitMqProcessResponse> {
    static final Joiner joiner = Joiner.on(",");
    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private CommonService commonService;
    @Resource
    private ICardBasicService cardBasicService;
    @Autowired
    private IRepayBasicService repayBasicService;

    @Override
    public void verifyParameter(RepayApplyResultMsg request) throws BizException {
        if (CollectionUtils.isEmpty(request.getRepayDetailList())) {
            logger.warn("不存在还款入账明细列表，无需处理....");
            throw new BizException("不存在还款入账明细列表，无需处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(RepayApplyResultMsg request) throws ServiceException {
        logger.info("联通接收入账结果结果消息 : {}", JSON.toJSON(request));
        //仅仅获取还款入账明细列表
        String channel = HttpReqContextLocal.getChannel();
        List<PlanRepayDetail> repayDetailList = request.getRepayDetailList();
        Set<String> orderNoMap = new HashSet();
        if (CollectionUtils.isNotEmpty(repayDetailList)) {
            RepayOrder repayOrder = repayBasicService.queryByInnerSerial(request.getBizSerial());

            for (PlanRepayDetail repayDetail : repayDetailList) {
                orderNoMap.add(repayDetail.getOrderNo());
            }
            Iterator<String> iterator = orderNoMap.iterator();
            while (iterator.hasNext()) {
                String orderNo = iterator.next();
                //如果是主动还款则不推送,仅仅更新订单为结清状态
                if (RepayWay.MANUAL_REPAY == request.getRepayWay() && Objects.nonNull(repayOrder)) {
                    continue;
                }
                LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(orderNo, channel);
                if (lendOrder == null) {
                    logger.warn("{}非本渠道入账订单，忽略", orderNo);
                    continue;
                }
                //根据订单号获取还款计划信息
                OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(orderNo).build());
                String uid = orderInfoResp.getUid();
                UserInfo userInfo = userService.queryByUid(uid);
                //将cuid放入threadLocal方便加密层取值
                HttpReqContextLocal.get().getArguments().put("cuid", userInfo.getCuid());
                if (orderInfoResp != null) {
                    //结清更新为结清状态
                    if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())) {
                        lendBasicService.payOffByOrderNo(orderNo, request.getFinishedTime());
                    }
                    LiantongRepayResultNotifyBo requestBody = this.convertRepayResultResponse(lendOrder, request);

                    //推送还款结果
                    LiantongNotifOutDTO notifOut = commonService.egressPost(channel, "repayPlanNotify", requestBody, LiantongNotifOutDTO.class);
                    if (notifOut == null || !"0000".equals(notifOut.getCode())) {
                        throw new ServiceException(new RuntimeException(notifOut.getMsg()));
                    }
                }

            }

        }
        return (RabbitMqProcessResponse) convertToDto(null);

    }

    private LiantongRepayResultNotifyBo convertRepayResultResponse(LendOrder lendOrder, RepayApplyResultMsg request) {
        LiantongRepayResultNotifyBo liantongRepayResultResponse = LiantongRepayResultNotifyBo.builder().build();
        liantongRepayResultResponse.setHzfRepayNo(MD5Util.md5Hex(request.getBizSerial()));
        liantongRepayResultResponse.setStatus("S");
        liantongRepayResultResponse.setRepayTime(DateUtil.convert2Str(request.getRepayDetailList().get(0).getDeductStartedAt(), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE));
        liantongRepayResultResponse.setRepayMode("0");
        liantongRepayResultResponse.setSumAmount(request.getSuccessAmount());
        //获取还款计划
        List<String> stages = request.getRepayDetailList().stream().map(PlanRepayDetail::getStagePlanNo).collect(Collectors.toList());
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());
        List<OrderPlanResp> planRespList = orderInfoResp.getPlans()
                .stream()
                .filter(plan -> stages.contains(plan.getStagePlanNo())).collect(Collectors.toList());
        logger.info("本次还款包含的分期为：{}", JSON.toJSON(planRespList));

        List<LiantongRepayResultNotifyBo.RepayInfo> repayInfoList = new ArrayList<>();
        LiantongRepayResultNotifyBo.RepayInfo repayInfo = LiantongRepayResultNotifyBo.RepayInfo.builder().build();
        repayInfo.setLoanNo(lendOrder.getSerial());
        repayInfoList.add(repayInfo);
        liantongRepayResultResponse.setRepayInfoList(repayInfoList);
        List<LiantongRepayResultNotifyBo.Info> info = new ArrayList<>();
        repayInfo.setInfo(info);
        if (CollectionUtils.isNotEmpty(planRespList)) {
            for (OrderPlanResp planResponse : planRespList) {
                LiantongRepayResultNotifyBo.Info stageInfo = LiantongRepayResultNotifyBo.Info.builder().build();
                stageInfo.setInstallmentNo(String.valueOf(planResponse.getStageNo()));
                stageInfo.setAmount(planResponse.getAmount());
                info.add(stageInfo);
            }
        }
        return liantongRepayResultResponse;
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

package cn.caijiajia.channelcore.difference.zhongan.processor.rabbitmq;

import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.entity.mqdto.ZhonganNotifOutDTO;
import cn.caijiajia.channelcore.difference.zhongan.entity.mqdto.ZhonganRepayResultNotifyBo;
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
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@RabbitMqHandler(routeName = ZhonganSystemConstant.RouteName_Code, routeKey = "channelcore.queue.order.repayResult", describe = "【消息】众安入账结果消息")
public class ZhonganRepayengineResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayApplyResultMsg, RabbitMqProcessResponse> {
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
        logger.info("众安接收入账结果结果消息 : {}", JSON.toJSON(request));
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
                    ZhonganRepayResultNotifyBo requestBody = this.convertRepayResultResponse(lendOrder, request);

                    //推送还款结果
                    commonService.egressPost(channel, "repayPlanNotify", requestBody, ZhonganNotifOutDTO.class);
                }

            }

        }
        return (RabbitMqProcessResponse) convertToDto(null);

    }

    private ZhonganRepayResultNotifyBo convertRepayResultResponse(LendOrder lendOrder, RepayApplyResultMsg request) {
        ZhonganRepayResultNotifyBo zhonganRepayResultResponse = ZhonganRepayResultNotifyBo.builder().build();
        zhonganRepayResultResponse.setProductCode("HB");
        zhonganRepayResultResponse.setThirdUserNo(lendOrder.getCuid());
        zhonganRepayResultResponse.setRepayApplyNo(request.getBizSerial());
        zhonganRepayResultResponse.setLoanApplyNo(lendOrder.getSerial());
        zhonganRepayResultResponse.setRepayMode("0");
        zhonganRepayResultResponse.setRepayType(request.getPayResultItemList().size() > 1 ? "3" : "1");
        zhonganRepayResultResponse.setStatus("3");
        zhonganRepayResultResponse.setRepayCompletedTime(DateUtil.convert2Str(request.getFinishedTime(), DateUtil.STANDARD_DATE_TIME_FORMAT));

        zhonganRepayResultResponse.setDeductAmount(request.getSuccessAmount());

        //批扣要推送银行信息
        ZhonganRepayResultNotifyBo.RepayBankInfo repayBankInfo = new ZhonganRepayResultNotifyBo.RepayBankInfo();
        try {
            CardWrapper cardWrapper = cardBasicService.getCardByCardNo(ZhonganSystemConstant.RouteName_Code,request.getPayResultItemList().get(0).getPayInstrumentNo());
            CardVo card = cardWrapper.getCard();
            repayBankInfo.setCardNo(card.getCardNo());
            repayBankInfo.setPhoneNo(card.getMobile());
            repayBankInfo.setCardName(card.getUname());
            repayBankInfo.setBankName(card.getBankName());
            repayBankInfo.setBankCode(card.getFundttBankCode());
        } catch (Exception e) {
            logger.warn("众安批扣推送获取银行卡信息异常：", e);
        }

        zhonganRepayResultResponse.setRepayBankInfo(repayBankInfo);

        List<ZhonganRepayResultNotifyBo.RepayResultRespInfo> repayResultInfo = new ArrayList<>();
        zhonganRepayResultResponse.setRepayResultRespInfo(repayResultInfo);
        //无论还款是否成功都要返回还款明细
        //获取还款计划
        List<String> stages = request.getStagePlanNoList();
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());
        List<OrderPlanResp> planRespList = orderInfoResp.getPlans()
                .stream()
                .filter(plan -> stages.contains(plan.getStagePlanNo())).collect(Collectors.toList());
        logger.info("本次还款包含的分期为：{}", JSON.toJSON(planRespList));
        int repayAmount = 0;
        for (OrderPlanResp planResponse : planRespList) {
            ZhonganRepayResultNotifyBo.RepayResultRespInfo zhonganRepayResultInfo = ZhonganRepayResultNotifyBo.RepayResultRespInfo.builder().build();

            zhonganRepayResultInfo.setRepayPlanId(String.valueOf(planResponse.getStageNo()));
            zhonganRepayResultInfo.setLoanDate(DateUtil.convert2Str(orderInfoResp.getLendTime(), DateUtil.STANDARD_DATE_TIME_FORMAT));
            zhonganRepayResultInfo.setAgreedRepayDate(DateUtil.convert2Str(planResponse.getRepaymentDate(), DateUtil.STANDARD_DATE_TIME_FORMAT));
            zhonganRepayResultInfo.setLatestRepayDate(DateUtil.convert2Str(planResponse.getRepaymentDate(), DateUtil.STANDARD_DATE_TIME_FORMAT));
            zhonganRepayResultInfo.setInstallmentNo(planResponse.getStageNo());
            zhonganRepayResultInfo.setTotalInstallmentNo(orderInfoResp.getTotalStage());
            if (!"M0".equals(planResponse.getExceedStatus())) {
                zhonganRepayResultResponse.setRepayType("4");
            }
            repayAmount += planResponse.getLeftAmount();
            zhonganRepayResultInfo.setPrincipal(planResponse.getPrincipal());
            zhonganRepayResultInfo.setInterest(planResponse.getFee());
            zhonganRepayResultInfo.setCharge(planResponse.getWarrantyFee());
            zhonganRepayResultInfo.setPenalty(planResponse.getInterest() + planResponse.getLateFee());
            zhonganRepayResultInfo.setBreachEarlySettle(planResponse.getPrepaymentFee());

            zhonganRepayResultInfo.setRepaidPrincipal(planResponse.getPrincipal() - planResponse.getLeftPrincipal());
            zhonganRepayResultInfo.setRepaidInterest(planResponse.getFee() - planResponse.getLeftFee());
            zhonganRepayResultInfo.setRepaidCharge(planResponse.getWarrantyFee() - planResponse.getLeftWarrantyFee());
            zhonganRepayResultInfo.setRepaidPenalty(planResponse.getLateFee() + planResponse.getInterest() - planResponse.getLeftLateFee() - planResponse.getLeftInterest());
            zhonganRepayResultInfo.setRepaidBreachEarlySettle(planResponse.getPrepaymentFee() - planResponse.getLeftPrepaymentFee());
            zhonganRepayResultInfo.setIsOverDue("M0".equals(planResponse.getExceedStatus()) ? "2" : "1");
            repayResultInfo.add(zhonganRepayResultInfo);
        }
        //批扣前的应还=批扣后的剩余应还+批扣成功金额
        repayAmount = repayAmount + request.getSuccessAmount();
        zhonganRepayResultResponse.setRepayAmount(repayAmount);
        //部分扣款返回7
        if (request.getSuccessAmount() < repayAmount) {
            zhonganRepayResultResponse.setIsPartDeduct(2);
            zhonganRepayResultResponse.setRepayType("7");
        } else {
            zhonganRepayResultResponse.setIsPartDeduct(1);
        }
        return zhonganRepayResultResponse;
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

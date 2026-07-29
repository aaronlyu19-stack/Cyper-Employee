package cn.caijiajia.channelcore.difference.vivo.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.entity.mqdto.VivoNotifOutDTO;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoRequestBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoRepayQueryResponse;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoRepaySubmitRequest;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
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
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 还款结果推送处理器
 */
@RabbitMqHandler(routeName = VivoSystemConstant.RouteName_Code, routeKey = "channelcore.queue.repayResult", describe = "【消息】VIVO还款结果消息")
public class VivoRepayResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayResultRabbitMqRequest, RabbitMqProcessResponse> {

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
        logger.info("VIVO接收还款结果消息 : {}" ,JSON.toJSONString(request));

        //由于轮询结果时已经更新了还款订单状态，所以不需要执行公共更新操作了
        //这条消息并没有解析到channel
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(request.getRepaymentId(), request.getChannel());

        VivoRepayQueryResponse vivoRepayQueryResponse = this.convertRepayQueryResponse(repayOrder);

        VivoRequestBody requestBody = VivoRequestBody.builder().build();
        requestBody.setData(vivoRepayQueryResponse);

        //推送还款结果
        String channel = repayOrder.getChannel();
        VivoNotifOutDTO notifOut = commonService.egressPost(channel, "repayResultNotify", requestBody, VivoNotifOutDTO.class);
        if (notifOut.getBizContent() == null || !notifOut.getBizContent().equals("Y")) {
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

    public VivoRepayQueryResponse convertRepayQueryResponse(RepayOrder repayOrder) {
        VivoRepayQueryResponse vivoResponse = new VivoRepayQueryResponse();
        vivoResponse.setOpenId(repayOrder.getCuid());
        vivoResponse.setPartnerBusinessTime(DateUtil.convert2Str(repayOrder.getUpdatedAt(), DateUtil.SIMPLE_DATE_TIME_FORMAT));
        VivoRepayQueryResponse.RepaymentResult repaymentResult = new VivoRepayQueryResponse.RepaymentResult();
        vivoResponse.setRepaymentResult(repaymentResult);
        repaymentResult.setPartnerRepayRefNo(repayOrder.getInnerSerial());
        repaymentResult.setRepayRefNo(repayOrder.getSerial());
        repaymentResult.setPartnerBusinessTime(DateUtil.convert2Str(repayOrder.getCreatedAt(), DateUtil.SIMPLE_DATE_TIME_FORMAT));
        repaymentResult.setRepaymentType("00");
        repaymentResult.setTransStatus(convertTransStatus(repayOrder.getStatus()));
        repaymentResult.setResultDetail("99");
        repaymentResult.setFailReason(StringUtils.substring(repayOrder.getMessage(),0,128));
        //获取默认卡片
        UserInfo userInfo = userService.queryByCuidAndChannel(repayOrder.getCuid(), HttpReqContextLocal.getChannel());
        BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNo(repayOrder.getCuid(), HttpReqContextLocal.getChannel(), userInfo.getDefaultRepayCard());
        LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(repayOrder.getOrderNo(), repayOrder.getChannel());
        repaymentResult.setBankCardId(bindCard.getBankCardNo());
        List<VivoRepayQueryResponse.RepaymentResultDetail> repaymentLogResult = new ArrayList<>();
        repaymentResult.setRepaymentLogResult(repaymentLogResult);
        if (RepayOrderStatusEnum.REPAY_SUCCESS.name().equals(repayOrder.getStatus())) {

            //获取还款计划
            JSONArray stages = JSONArray.parseArray(repayOrder.getStages());
            OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(repayOrder.getOrderNo()).build());
            HttpReqContextLocal.get().getArguments().put("serviceDataOrderPlan", orderInfoResp);
            List<OrderPlanResp> planRespList = orderInfoResp.getPlans()
                    .stream()
                    .filter(plan -> stages.contains(plan.getStageNo())).collect(Collectors.toList());
            logger.info("本次还款包含的分期为：{}", JSON.toJSONString(planRespList));
            int amount = 0;
            int principal = 0;
            int fee = 0;
            int warrantyFee = 0;
            int interest = 0;
            int lateFee = 0;
            int prepaymentFee = 0;
            //遍历还款的具体期数，累加计算本次还款的金额数据
            if (CollectionUtils.isNotEmpty(planRespList)) {
                for (OrderPlanResp plan : planRespList) {
                    amount += plan.getAmount();
                    principal += plan.getPrincipal();
                    fee += plan.getFee();
                    warrantyFee += plan.getWarrantyFee();
                    interest += plan.getInterest();
                    lateFee += plan.getLateFee();
                    prepaymentFee += plan.getPrepaymentFee();
                }
            }


            repaymentResult.setActualPayTotalAmt(amount);
            repaymentResult.setActualPayPrincipalAmt(principal);
            repaymentResult.setActualPayInteAmt(fee);
            repaymentResult.setActualPayFineAmt(interest + lateFee);
            repaymentResult.setActualPayPrepay(prepaymentFee);
            repaymentResult.setActualPayOtherAmt(warrantyFee);
            VivoRepaySubmitRequest vivoRepaySubmitRequest = JSON.parseObject(repayOrder.getExtInfo(), VivoRepaySubmitRequest.class);
            //查询和回调还款结果中的明细repaymentLogResult如果是结清需要合并
            //提取非提前结清订单列表
            List<OrderPlanResp> notPreyPayList = planRespList
                    .stream()
                    .filter(plan -> !(plan.getRepaidAt() != null && plan.getRepaidAt().before(plan.getRepaymentDate())))
                    .collect(Collectors.toList());
            for (OrderPlanResp orderPlanResp : notPreyPayList) {
                VivoRepayQueryResponse.RepaymentResultDetail repaymentResultDetail = new VivoRepayQueryResponse.RepaymentResultDetail();
                repaymentResultDetail.setTransRefNo(lendOrder.getSerial());
                repaymentResultDetail.setInstallCnt(orderPlanResp.getStageNo());
                OrderPlanResp lastPlan = orderInfoResp.getPlans().get(orderInfoResp.getPlans().size() - 1);
                repaymentResultDetail.setOrderStatus(lastPlan.getRepaidAt() != null && lastPlan.getRepaidAt().before(lastPlan.getRepaymentDate()) ? "06" : convertOrderStatus(orderInfoResp.getLendStatus()));
                repaymentResultDetail.setPlanStatus(repaymentResultDetail.convertPlanStatus(orderPlanResp));
                repaymentResultDetail.setTransCode(vivoRepaySubmitRequest != null ? vivoRepaySubmitRequest.getTransCode() : "00");
                repaymentResultDetail.setActualPayAmt(orderPlanResp.getAmount() - orderPlanResp.getLeftAmount());
                repaymentResultDetail.setActualPayPrincipalAmt(orderPlanResp.getPrincipal() - orderPlanResp.getLeftPrincipal());
                repaymentResultDetail.setActualPayInteAmt(orderPlanResp.getFee() - orderPlanResp.getLeftFee());
                repaymentResultDetail.setActualPayFineAmt(orderPlanResp.getLateFee() + orderPlanResp.getInterest() - orderPlanResp.getLeftLateFee() - orderPlanResp.getLeftInterest());
                repaymentResultDetail.setActualPayPrepayFee(orderPlanResp.getPrepaymentFee() - orderPlanResp.getLeftPrepaymentFee());
                repaymentResultDetail.setActualPayOtherAmt(orderPlanResp.getWarrantyFee() - orderPlanResp.getLeftWarrantyFee());
                repaymentLogResult.add(repaymentResultDetail);
            }

            //提取提前结清订单列表
            List<OrderPlanResp> preyPayList = planRespList
                    .stream()
                    .filter(plan -> plan.getRepaidAt() != null && plan.getRepaidAt().before(plan.getRepaymentDate()))
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(preyPayList)) {
                VivoRepayQueryResponse.RepaymentResultDetail repaymentResultDetail = new VivoRepayQueryResponse.RepaymentResultDetail();
                for (OrderPlanResp orderPlanResp : preyPayList) {
                    repaymentResultDetail.setTransRefNo(lendOrder.getSerial());
                    repaymentResultDetail.setInstallCnt(preyPayList.get(0).getStageNo());
                    OrderPlanResp lastPlan = orderInfoResp.getPlans().get(orderInfoResp.getPlans().size() - 1);
                    repaymentResultDetail.setOrderStatus(lastPlan.getRepaidAt() != null && lastPlan.getRepaidAt().before(lastPlan.getRepaymentDate()) ? "06" : convertOrderStatus(orderInfoResp.getLendStatus()));
                    repaymentResultDetail.setPlanStatus(repaymentResultDetail.convertPlanStatus(orderPlanResp));
                    repaymentResultDetail.setTransCode(vivoRepaySubmitRequest != null ? vivoRepaySubmitRequest.getTransCode() : "00");
                    repaymentResultDetail.setActualPayAmt(repaymentResultDetail.getActualPayAmt() + orderPlanResp.getAmount() - orderPlanResp.getLeftAmount());
                    repaymentResultDetail.setActualPayPrincipalAmt(repaymentResultDetail.getActualPayPrincipalAmt() + orderPlanResp.getPrincipal() - orderPlanResp.getLeftPrincipal());
                    repaymentResultDetail.setActualPayInteAmt(repaymentResultDetail.getActualPayInteAmt() + orderPlanResp.getFee() - orderPlanResp.getLeftFee());
                    repaymentResultDetail.setActualPayFineAmt(repaymentResultDetail.getActualPayFineAmt() + orderPlanResp.getLateFee() + orderPlanResp.getInterest() - orderPlanResp.getLeftLateFee() - orderPlanResp.getLeftInterest());
                    repaymentResultDetail.setActualPayPrepayFee(repaymentResultDetail.getActualPayPrepayFee() + orderPlanResp.getPrepaymentFee() - orderPlanResp.getLeftPrepaymentFee());
                    repaymentResultDetail.setActualPayOtherAmt(repaymentResultDetail.getActualPayOtherAmt() + orderPlanResp.getWarrantyFee() - orderPlanResp.getLeftWarrantyFee());
                }
                    repaymentLogResult.add(repaymentResultDetail);


            }
        }

        return vivoResponse;
    }

    private String convertTransStatus(String result) {
        switch (result) {
            case "REPAY_SUCCESS":
                return "00";
            case "PROCESSING":
                return "01";
            case "CREATED":
            case "SUBMIT_FAIL":
            case "REPAY_FAIL":
                return "02";
            default:
                return "02";
        }
    }

    private String convertOrderStatus(String lendStatus) {
        switch (lendStatus) {
            case "LENDING":
            case "THIRD_PAYING":
                return "03";
            case "PAY_OFF":
                return "05";
            case "EXCEED":
            case "WRITING_OFF":
            case "WRITE_OFF":
            case "SOLD":
                return "04";
            default:
                return null;
        }
    }

    private String convertPlanStatus(String lendStatus, String exceedStatus) {
        switch (lendStatus) {
            case "LENDING":
            case "THIRD_PAYING":
                if ("M0".equals(exceedStatus)) {
                    return "00";
                } else {
                    return "05";
                }
            case "PAY_OFF":
                return "03";
            case "WRITING_OFF":
            case "WRITE_OFF":
            case "SOLD":
                return "05";
            default:
                return null;
        }
    }

}

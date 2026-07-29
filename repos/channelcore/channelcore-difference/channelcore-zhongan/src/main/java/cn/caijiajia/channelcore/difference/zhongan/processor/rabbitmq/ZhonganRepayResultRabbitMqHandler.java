package cn.caijiajia.channelcore.difference.zhongan.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.entity.mqdto.ZhonganNotifOutDTO;
import cn.caijiajia.channelcore.difference.zhongan.entity.mqdto.ZhonganRepayResultNotifyBo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.exception.BizException;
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
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 还款结果推送处理器
 */
@RabbitMqHandler(routeName = ZhonganSystemConstant.RouteName_Code, routeKey = "channelcore.queue.repayResult", describe = "【消息】众安还款结果消息")
public class ZhonganRepayResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayResultRabbitMqRequest, RabbitMqProcessResponse> {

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
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;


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
        logger.info("众安接收还款结果消息 : {}", JSON.toJSON(request));

        //由于轮询结果时已经更新了还款订单状态，所以不需要执行公共更新操作了
        //这条消息并没有解析到channel
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(request.getRepaymentId(), request.getChannel());
        LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(repayOrder.getOrderNo(), repayOrder.getChannel());
        HttpReqContextLocal.get().getArguments().put("cuid", lendOrder.getCuid());
        ZhonganRepayResultNotifyBo requestBody = this.convertRepayResultResponse(lendOrder, repayOrder, request);

        //推送还款结果
        commonService.egressPost(request.getChannel(), "repayResultNotify", requestBody, ZhonganNotifOutDTO.class);
        return convertToDto(null);
    }

    private ZhonganRepayResultNotifyBo convertRepayResultResponse(LendOrder lendOrder, RepayOrder repayOrder, RepayResultRabbitMqRequest request) {
        ZhonganRepayResultNotifyBo zhonganRepayResultResponse = ZhonganRepayResultNotifyBo.builder().build();
        zhonganRepayResultResponse.setProductCode("HB");
        zhonganRepayResultResponse.setThirdUserNo(repayOrder.getCuid());
        zhonganRepayResultResponse.setRepayApplyNo(repayOrder.getSerial());
        zhonganRepayResultResponse.setLoanApplyNo(lendOrder.getSerial());
        zhonganRepayResultResponse.setRepayMode("1");
        List<Integer> repayStagesList = JSON.parseArray(repayOrder.getStages()
                , Integer.class);
        zhonganRepayResultResponse.setRepayType(repayStagesList.size() > 1 ? "3" : "1");
        zhonganRepayResultResponse.setIsPartDeduct(1);
        zhonganRepayResultResponse.setStatus("REPAY_SUCCESS".equals(repayOrder.getStatus()) ? "3" : "2");
        zhonganRepayResultResponse.setRepayCompletedTime(DateUtil.convert2Str(request.getRepayApplyResultResp().getUpdateAt(), DateUtil.STANDARD_DATE_TIME_FORMAT));
        RepayApplyResultResp repayApplyResultResp = JSONObject.parseObject(repayOrder.getResultInfo(), RepayApplyResultResp.class);
        if (repayApplyResultResp != null) {
            zhonganRepayResultResponse.setDeductAmount(repayApplyResultResp.getSuccessAmount());

        }

        List<ZhonganRepayResultNotifyBo.RepayResultRespInfo> repayResultInfo = new ArrayList<>();
        zhonganRepayResultResponse.setRepayResultRespInfo(repayResultInfo);
        //无论还款是否成功都要返回还款明细
        //获取还款计划
        List<Integer> stages = request.getPeriodNos();
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());
        List<OrderPlanResp> planRespList = orderInfoResp.getPlans()
                .stream()
                .filter(plan -> stages.contains(plan.getStageNo())).collect(Collectors.toList());
        logger.info("本次还款包含的分期为：{}", JSON.toJSON(planRespList));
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
        zhonganRepayResultResponse.setRepayAmount(request.getAmount());

        return zhonganRepayResultResponse;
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

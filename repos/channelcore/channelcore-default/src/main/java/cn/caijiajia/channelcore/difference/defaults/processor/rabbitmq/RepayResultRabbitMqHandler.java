package cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayResultPush;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import org.apache.commons.collections.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 还款结果推送处理器
 */
@RabbitMqHandler(routeKey = "channelcore.queue.repayResult", describe = "【消息】还款结果消息")
public class RepayResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayResultRabbitMqRequest, RabbitMqProcessResponse> {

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
    	String logJsonStr = JSON.toJSONString(request);
        logger.info("接收还款结果消息 : {} " , logJsonStr);

        //由于轮询结果时已经更新了还款订单状态，所以不需要执行公共更新操作了
        //这条消息并没有解析到channel
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(request.getRepaymentId(), request.getChannel());
        //直接调用还款结果查询接口返回消息体
        RepayResultPush repayResultPush = getPlanInfo(repayOrder.getSerial(), repayOrder.getCuid());
        //推送还款结果
        String channel = repayOrder.getChannel();
        commonService.egressPost(channel, "repayResultNotify", repayResultPush, null);
        return (RabbitMqProcessResponse) convertToDto(null);
    }

    private RepayResultPush getPlanInfo(String repaymentId, String userId) {

        String channel = HttpReqContextLocal.getChannel();
        UserInfo userInfo = userService.queryByCuidAndChannel(userId, channel);
        if (userInfo == null) {
            throw new BizException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(repaymentId, channel);
        if (repayOrder == null) {
            throw new BizException(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getMsg());
        }

        LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(repayOrder.getOrderNo(), channel);
        if (lendOrder == null) {
            throw new BizException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        RepayResultPush response = RepayResultPush.builder()
                .userId(userId)
                .thirdOrderNo(lendOrder.getSerial())
                .repaymentId(repaymentId)
                .periodNos(repayOrder.getStages())
                .build();

        if (RepayOrderStatusEnum.PROCESSING.name().equals(repayOrder.getStatus())) {
            response.setResult(RespChannelCoreCode.STATUS_P.getCode());
        } else if (RepayOrderStatusEnum.SUBMIT_FAIL.name().equals(repayOrder.getStatus()) || RepayOrderStatusEnum.REPAY_FAIL.name().equals(repayOrder.getStatus())) {
            response.setResult(RespChannelCoreCode.STATUS_F.getCode());
            response.setReasonCode(ChannelBusinessErrorEnum.REPAY_FAIL.getCode());
            response.setReasonMsg(ChannelBusinessErrorEnum.REPAY_FAIL.getMsg());
        } else if (RepayOrderStatusEnum.CREATED.name().equals(repayOrder.getStatus())) {
            response.setResult(RespChannelCoreCode.STATUS_U.getCode());
        } else {
            response.setResult(RespChannelCoreCode.STATUS_S.getCode());
            response.setResultTime(repayOrder.getUpdatedAt().getTime());
            //获取还款计划
            JSONArray stages = JSONArray.parseArray(repayOrder.getStages());
            OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(repayOrder.getOrderNo()).build());
            List<OrderPlanResp> planRespList = orderInfoResp.getPlans()
                    .stream()
                    .filter(plan -> stages.contains(plan.getStageNo())).collect(Collectors.toList());
            logger.info("本次还款包含的分期为：{}", JSON.toJSON(planRespList));

            //遍历还款的具体期数，累加计算本次还款的金额数据
            if (CollectionUtils.isNotEmpty(planRespList)) {
                int amount = 0;
                int principal = 0;
                int fee = 0;
                int warrantyFee = 0;
                int interest = 0;
                int lateFee = 0;
                int prepaymentFee = 0;
                for (OrderPlanResp plan : planRespList) {
                    amount += plan.getAmount();
                    principal += plan.getPrincipal();
                    fee += plan.getFee();
                    warrantyFee += plan.getWarrantyFee();
                    interest += plan.getInterest();
                    lateFee += plan.getLateFee();
                    prepaymentFee += plan.getPrepaymentFee();
                }
                response.setAmount(amount);
                response.setPrincipal(principal);
                response.setFee(fee);
                response.setWarrantyFee(warrantyFee);
                response.setInterest(interest);
                response.setLateFee(lateFee);
                response.setPrepaymentFee(prepaymentFee);
                HttpReqContextLocal.get().getArguments().put("serviceDataPlan", planRespList);
            }
        }
        return response;
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }

}

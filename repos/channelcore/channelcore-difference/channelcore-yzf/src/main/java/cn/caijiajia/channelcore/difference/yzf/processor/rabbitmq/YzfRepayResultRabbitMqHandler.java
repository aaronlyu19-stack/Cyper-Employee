package cn.caijiajia.channelcore.difference.yzf.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.difference.yzf.entity.mqdto.YzfRepayResultPushBo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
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
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 还款结果推送处理器
 */
@RabbitMqHandler(routeName = YzfSystemConstant.RouteName_Code,routeKey = "channelcore.queue.repayResult", describe = "【消息】翼支付还款结果消息")
public class YzfRepayResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayResultRabbitMqRequest, RabbitMqProcessResponse> {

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
        logger.info("翼支付接收还款结果消息 : " + JSON.toJSON(request));

        //由于轮询结果时已经更新了还款订单状态，所以不需要执行公共更新操作了
        //这条消息并没有解析到channel
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(request.getRepaymentId(), request.getChannel());
        //直接调用还款结果查询接口返回消息体
        YzfRepayResultPushBo repayResultPush = getPlanInfo(repayOrder.getSerial(), repayOrder.getCuid(), request);
        //推送还款结果
        String channel = repayOrder.getChannel();
        commonService.egressPost(channel, "repayResultNotify", repayResultPush, null);
        return (RabbitMqProcessResponse) convertToDto(null);
    }

    private YzfRepayResultPushBo getPlanInfo(String repaymentId, String userId, RepayResultRabbitMqRequest request) {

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

        YzfRepayResultPushBo response = YzfRepayResultPushBo.builder()
                .repayNo(repaymentId)
                .build();
        response.setRepayTime(DateUtil.convert2Str(repayOrder.getCreatedAt(), DateUtil.STANDARD_DATE_TIME_FORMAT));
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
            for (OrderPlanResp plan : planRespList) {
                amount += plan.getAmount();
            }
            response.setTotalAmount(amount);
            response.setActualAmount(0);
            response.setCouponAmount(0);
        }

        if (RepayOrderStatusEnum.PROCESSING.name().equals(repayOrder.getStatus())) {
            response.setRepayStatus("APPLYING");
        } else if (RepayOrderStatusEnum.SUBMIT_FAIL.name().equals(repayOrder.getStatus()) || RepayOrderStatusEnum.REPAY_FAIL.name().equals(repayOrder.getStatus())) {
            response.setRepayStatus("FAIL");
            response.setFailReason(repayOrder.getMessage());
            response.setFailCode(ChannelBusinessErrorEnum.REPAY_FAIL.getCode());
        } else if (RepayOrderStatusEnum.CREATED.name().equals(repayOrder.getStatus())) {
            response.setRepayStatus("APPLYING");
        } else {
            response.setRepayStatus("SUCCESS");
            response.setTotalAmount(request.getAmount());
            response.setActualAmount(request.getActualAmount());
//              翼支付本渠道的还款不在需要调用额度变更通知
//            LoanAccrualRabbitMqRequest req = new LoanAccrualRabbitMqRequest();
//            req.setChannel(lendOrder.getChannel());
//            req.setLimitChangeType(LimitChangeEnum.DOWN);
//            req.setUid(lendOrder.getUid());
//            logger.info("发送额度变更消息：{}", JSON.toJSONString(req));
//            channelcoreProductImpl.sendRouterEventExceedMsg(lendOrder.getChannel(), "channelcore.queue.loanCalc", req);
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

package cn.caijiajia.channelcore.openapi.mq.ksqb;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.MigrateUser;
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
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.openapi.service.ksqb.KsqbRepayPlanService;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayNoticeService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.user.UserQueryService;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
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

import static cn.caijiajia.channelcore.config.constants.RouteKey.REPAY_RESULT_NOTIFY;

/**
 * 快手钱包入账结果消息
 *
 * @author wuxiaoxing
 * @date 2022/11/6 19:04
 */
@RabbitMqHandler(routeName = SystemConstant.KSQB_ROUTENAME, routeKey = "channelcore.queue.repayengine.repayResult", describe = "【消息】快手钱包入账结果消息")
public class KsqbRepayResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayApplyResultMsg, RabbitMqProcessResponse> {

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
    private KsqbRepayPlanService ksqbRepayPlanService;
    @Autowired
    private IRepayNoticeService repayNoticeService;
    @Autowired
    private UserQueryService userQueryService;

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
        return handleByChannel(request,SystemConstant.KSQB_ROUTENAME);
    }

    /**
     * 处理还款申请结果消息
     *
     * @param request 偿还申请结果消息，包含还款的详细信息
     * @param channel 渠道名称，用于区分不同的还款渠道
     * @return 处理结果，返回一个RabbitMqProcessResponse对象
     */
    public RabbitMqProcessResponse handleByChannel(RepayApplyResultMsg request,String channel){
        // 记录接收到的还款申请结果消息
        logger.info("快手钱包接收入账结果结果消息 : {}", JSON.toJSON(request));
        String uid = request.getUid();
        MigrateUser migrateUser = userQueryService.queryMigratedUser(channel, uid);
        if (migrateUser != null) {
            logger.info("快手钱包接收入账结果结果消息，用户已经迁移，不做处理 : {}", JSON.toJSON(request));
            return (RabbitMqProcessResponse) convertToDto(null);
        }
        // 根据业务序列号查询还款订单
        RepayOrder repayOrder = repayBasicService.queryByInnerSerial(request.getBizSerial());
        // 如果找到相关还款订单，并且是线上主动还款，则忽略处理
        if (Objects.nonNull(repayOrder)) {
            logger.warn("{} 线上主动还款，忽略", repayOrder.getSerial());
            return (RabbitMqProcessResponse) convertToDto(null);
        }
        // 获取渠道配置信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);

        // 遍历还款订单号列表
        for (String stageOrderNo : request.getStageOrderNoList()) {
            // 根据订单号和渠道名称查询贷款订单
            LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(stageOrderNo,channel);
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
            // 发送还款结果通知
            repayResultNotify(lendOrder, request, successRepayDetailList, channelConfig);
            // 发送还款计划通知
            ksqbRepayPlanService.repayPlanNotify(lendOrder, channelConfig);
        }

        // 返回空的处理结果
        return (RabbitMqProcessResponse) convertToDto(null);
    }

    private void repayResultNotify(LendOrder lendOrder, RepayApplyResultMsg request, List<PlanRepayDetail> successRepayDetailList,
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
        }

        repayQueryResponse.setRepayDetailList(repayDetailList);
        repayQueryResponse.setRepayWay(request.getRepayWay());
        repayQueryResponse.setInnerSerial(request.getBizSerial());

        String repayResultNotify = channelConfig.getRepayConfig().getRepayResultNotify();
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();
        configNotifyService.egressPost(lendOrder.getChannel(), egressAlias, REPAY_RESULT_NOTIFY, repayResultNotify,
                JSON.toJSONString(repayQueryResponse), Maps.newHashMap(), null, true);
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

package cn.caijiajia.channelcore.openapi.mq.nwd;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdRepaySource;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdRepayType;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdRepayQueryResponse;
import cn.caijiajia.channelcore.openapi.service.lxj.RepayPlanNotifyService;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayNoticeService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.config.constants.RouteKey.REPAY_RESULT_NOTIFY;

/**
 * 你我贷入账结果消息
 */
@RabbitMqHandler(routeName = SystemConstant.NWD_ROUTENAME, routeKey = "channelcore.queue.repayengine.repayResult", describe = "【消息】入账结果消息")
public class NwdRepayResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayApplyResultMsg, RabbitMqProcessResponse> {
    @Autowired
    private IRepayBasicService repayBasicService;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private ConfigNotifyService configNotifyService;
    @Autowired
    private IRepayNoticeService repayNoticeService;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;

    @Autowired
    private RepayPlanNotifyService repayPlanNotifyService;

    @Override
    public void verifyParameter(RepayApplyResultMsg request) throws BizException {
        repayNoticeService.rebackNotice(request);
        // 检查还款明细列表是否为空
        if (CollectionUtils.isEmpty(request.getRepayDetailList())) {
            // 如果为空，则记录警告信息并抛出业务异常
            logger.warn("不存在还款入账明细列表，无需处理....");
            throw new BizException("不存在还款入账明细列表，无需处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(RepayApplyResultMsg request) throws ServiceException {
        // 记录接收到的还款申请结果消息
        logger.info("{}接收入账结果结果消息 : {}", SystemConstant.NWD_ROUTENAME, JSON.toJSON(request));
        // 根据业务序列号查询还款订单
        RepayOrder repayOrder = repayBasicService.queryByInnerSerial(request.getBizSerial());
        // 如果找到相关还款订单，并且是线上主动还款，则忽略处理
        if (Objects.nonNull(repayOrder)) {
            logger.warn("{} 线上主动还款，忽略", repayOrder.getSerial());
            return (RabbitMqProcessResponse) convertToDto(null);
        }

        // 获取渠道配置信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.NWD_ROUTENAME);

        // 遍历还款订单号列表
        for (String stageOrderNo : request.getStageOrderNoList()) {
            // 根据订单号和渠道名称查询贷款订单
            LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(stageOrderNo, SystemConstant.NWD_ROUTENAME);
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
        }

        // 返回空的处理结果
        return (RabbitMqProcessResponse) convertToDto(null);
    }


    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }

    /**
     * 还款结果通知
     *
     * @param lendOrder              借款订单信息
     * @param request                还款申请结果消息
     * @param successRepayDetailList 成功还款的明细列表
     * @param channelConfig          渠道配置信息
     */
    private void repayResultNotify(LendOrder lendOrder, RepayApplyResultMsg request, List<PlanRepayDetail> successRepayDetailList, ChannelConfig channelConfig) {
        // 获取还款计划信息
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());

        //结清更新为结清状态
        if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())
                && !LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
            lendBasicService.payOffByOrderNo(lendOrder.getOrderNo(), request.getFinishedTime());
        }

        // 构建分期号映射表
        Map<String, Integer> stageNoMap = Maps.newHashMap();
        for (OrderPlanResp plan : orderInfoResp.getPlans()) {
            stageNoMap.put(plan.getStagePlanNo(), plan.getStageNo());
        }

        // 初始化还款查询响应对象
        RepayQueryResponse repayQueryResponse = new RepayQueryResponse();
        repayQueryResponse.setThirdOrderNo(lendOrder.getSerial());
        repayQueryResponse.setStatus(RepayOrderStatusEnum.REPAY_SUCCESS.name());
        repayQueryResponse.setRemark(request.getMessage());
        repayQueryResponse.setResultTime(request.getFinishedTime().getTime());
        repayQueryResponse.setRepayWay(request.getRepayWay());
        repayQueryResponse.setOrderInfoResp(orderInfoResp);
        repayQueryResponse.setThirdOrderNo(lendOrder.getSerial());
        List<Integer> stageNos = Lists.newArrayList();

        // 构建还款明细列表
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
                    .resultTime(request.getFinishedTime().getTime())
                    .build());
            stageNos.add(stageNoMap.get(planRepayDetail.getStagePlanNo()));
        }
        int successAmount = successRepayDetailList.stream().mapToInt(PlanRepayDetail::getRepayAmount).sum();
        repayQueryResponse.setRepayDetailList(repayDetailList);
        repayQueryResponse.setInnerSerial(request.getBizSerial());
        repayQueryResponse.setPeriodNos(StringUtils.join(stageNos, ","));
        repayQueryResponse.setSuccessAmount(successAmount);
        repayQueryResponse.setAmount(successAmount);

        NwdRepayQueryResponse nwdRepayQueryResponse = new NwdRepayQueryResponse();
        BeanUtils.copyProperties(repayQueryResponse,nwdRepayQueryResponse);
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(lendOrder.getCuid(),lendOrder.getChannel());
        nwdRepayQueryResponse.setApplyNo(userApply.getSerial());
        nwdRepayQueryResponse.setPaySource(NwdRepaySource.CHANNEL.getCode());
        nwdRepayQueryResponse.setRepaymentId(repayQueryResponse.getInnerSerial());
        //线下还款 repayType 非结清传1   结清传2
        nwdRepayQueryResponse.setRepayType(NwdRepayType.SINGLE.getCode());
        if(LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
            nwdRepayQueryResponse.setRepayType(NwdRepayType.PAYOFF.getCode());
        }
        // 获取还款结果通知的配置
        String repayResultNotify = channelConfig.getRepayConfig().getRepayResultNotify();
        // 获取渠道别名
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();
        // 发起还款结果的通知
        configNotifyService.egressPost(lendOrder.getChannel(), egressAlias, REPAY_RESULT_NOTIFY, repayResultNotify,
                JSON.toJSONString(nwdRepayQueryResponse), Maps.newHashMap(), null, true);
        // 发送还款计划通知
        repayPlanNotifyService.repayPlanNotify(lendOrder.getOrderNo(), channelConfig);
    }
}

package cn.caijiajia.channelcore.difference.aqy.processor.rabbitmq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.aqy.entity.notify.AqyRepayResultNotify;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.repay.RepayInfo;
import cn.caijiajia.channelcore.difference.aqy.service.repay.AqyRepayPlanService;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.repayengine.RepayengineDelegator;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayNoticeService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.vo.StagePlanItemVo;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author wuxiaoxing
 * @date 2022/11/6 19:04
 */
@RabbitMqHandler(routeName = SystemConstant.AQY_ROUTENAME, routeKey = "channelcore.queue.repayengine.repayResult", describe = "【消息】入账结果消息")
public class AqyRepayengineRepayResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayApplyResultMsg, RabbitMqProcessResponse> {
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private AqyRepayPlanService aqyRepayPlanService;
    @Autowired
    private IRepayBasicService repayBasicService;
    @Autowired
    private RepayengineDelegator repayengineDelegator;
    @Resource
    private CommonService commonService;
    @Autowired
    private IRepayNoticeService repayNoticeService;

    @Override
    public void verifyParameter(RepayApplyResultMsg request) throws BizException {
        repayNoticeService.rebackNotice(request);
        if (CollectionUtils.isEmpty(request.getRepayDetailList())) {
            logger.warn("不存在还款入账明细列表，无需处理....");
            throw new BizException("不存在还款入账明细列表，无需处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(RepayApplyResultMsg request) throws ServiceException {
        logger.info("爱奇艺接收入账结果结果消息 : {}", JSON.toJSON(request));

        Map<String, String> params = new HashMap<>();
        params.put("bizSerial", request.getBizSerial());
        RepayApplyResultResp repayApplyResultResp = repayengineDelegator.queryApplyResult(params);
        if (CollectionUtils.isEmpty(repayApplyResultResp.getStagePlanItemList()) && CollectionUtils.isNotEmpty(request.getRepayEnhanceDetailList())) {
            List<StagePlanItemVo> stagePlanItemList = Lists.newArrayList();
            request.getRepayEnhanceDetailList().forEach(e -> {
                StagePlanItemVo stagePlanItemVo = StagePlanItemVo.builder()
                        .amount(e.getRepaymentAmount())
                        .stagePlanNo(e.getStagePlanNo())
                        .stageOrderNo(e.getOrderNo())
                        .build();
                stagePlanItemList.add(stagePlanItemVo);
            });
            repayApplyResultResp.setStagePlanItemList(stagePlanItemList);
        }

        if (CollectionUtils.isEmpty(repayApplyResultResp.getStagePlanItemList())) {
            logger.warn("{} {}无还款明细，忽略", SystemConstant.AQY_ROUTENAME, request.getBizSerial());
            return (RabbitMqProcessResponse) convertToDto(null);
        }

        RepayOrder repayOrder = repayBasicService.queryByInnerSerial(request.getBizSerial());
        if (Objects.nonNull(repayOrder)) {
            logger.warn("{} {}线上主动还款，忽略", SystemConstant.AQY_ROUTENAME, request.getBizSerial());
            return (RabbitMqProcessResponse) convertToDto(null);
        }

        //仅仅获取还款入账明细列表
        String channel = HttpReqContextLocal.getChannel();
        List<String> orderNos = request.getStageOrderNoList();
        if (CollectionUtils.isNotEmpty(orderNos)) {
            for (String orderNo : orderNos) {
                LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(orderNo, channel);
                if (lendOrder == null) {
                    logger.warn("{}非本渠道入账订单，忽略", orderNo);
                    continue;
                }
                //根据订单号获取还款计划信息
                OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(orderNo).build());
                if (orderInfoResp != null) {
                    //结清更新为结清状态
                    if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name()) &&
                            !LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
                        lendBasicService.payOffByOrderNo(orderNo, request.getFinishedTime());
                        // 推送订单状态
                        aqyRepayPlanService.convertLoanStatusNotify(lendOrder);
                    }
                    //还款结果通知
                    repayResultNotify(lendOrder, orderInfoResp, request, repayApplyResultResp);
                }
            }
        }
        return (RabbitMqProcessResponse) convertToDto(null);
    }

    private void repayResultNotify(LendOrder lendOrder, OrderInfoResp orderInfoResp, RepayApplyResultMsg request, RepayApplyResultResp repayApplyResultResp) {

        AqyRepayResultNotify aqyRepayResultNotify = AqyRepayResultNotify.builder()
                .userId(lendOrder.getCuid())
                .repaySerial(request.getBizSerial())
                .reasonMsg(request.getMessage())
                .repayTime(request.getFinishedTime().getTime())
                .repayType(convertRepayType( orderInfoResp, request))
                .repayFrom(RepayWay.MANUAL_REPAY.equals(request.getRepayWay()) ? RepayWay.AO_OFFLINE.name() : request.getRepayWay().name())
                .thirdOrderNo(lendOrder.getSerial())
                .build();
        RepayInfo repayInfo = aqyRepayPlanService.buildRepayInfo(repayApplyResultResp, orderInfoResp);
        if (Objects.nonNull(repayInfo)) {
            aqyRepayResultNotify.setRepayInfo(repayInfo);
            aqyRepayResultNotify.setResult(RespChannelCoreCode.STATUS_S.getCode());
        } else {
            aqyRepayResultNotify.setResult(RespChannelCoreCode.STATUS_F.getCode());
        }

        commonService.egressPost(SystemConstant.AQY_ROUTENAME, "repayAuditNotify", aqyRepayResultNotify, null, null);

    }

    private Integer convertRepayType(OrderInfoResp orderInfoResp, RepayApplyResultMsg request) {
        OrderPlanResp orderPlanResp = orderInfoResp.getPlans().stream()
                .sorted(Comparator.comparing(OrderPlanResp::getStagePlanNo).reversed())
                .collect(Collectors.toList()).get(0);
        PlanRepayDetail planRepayDetail = request.getRepayDetailList().stream()
                .filter(e -> e.getStagePlanNo().equals(orderPlanResp.getStagePlanNo()))
                .findFirst().orElse(null);
        if (Objects.nonNull(planRepayDetail) &&
                "PAY_OFF".equals(orderPlanResp.getLendStatus()) &&
                orderPlanResp.getRepaymentDate().after(request.getFinishedTime())) {
            return 2;
        }
        return 1;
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

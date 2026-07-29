package cn.caijiajia.channelcore.difference.fql.processor.rabbitmq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.fql.constants.repay.PayStateEnum;
import cn.caijiajia.channelcore.difference.fql.constants.repay.PayTypeEnum;
import cn.caijiajia.channelcore.difference.fql.entity.notify.FqlRepayResultNotify;
import cn.caijiajia.channelcore.difference.fql.service.credit.FqlQuotaCallBackService;
import cn.caijiajia.channelcore.difference.fql.service.notify.NotifyService;
import cn.caijiajia.channelcore.difference.fql.service.repay.FqlRepayResultService;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayNoticeService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.utils.DateUtil.STANDARD_DATE_TIME_FORMAT;

/**
 * @author wuxiaoxing
 * @date 2022/11/6 19:04
 */
@RabbitMqHandler(routeName = SystemConstant.FQL_ROUTENAME, routeKey = "channelcore.queue.repayengine.repayResult", describe = "【消息】入账结果消息")
public class FqlRepayResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayApplyResultMsg, RabbitMqProcessResponse> {
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private IRepayBasicService repayBasicService;
    @Autowired
    private NotifyService notifyService;

    @Autowired
    private FqlRepayResultService fqlRepayResultService;

    @Autowired
    private FqlQuotaCallBackService fqlQuotaCallBackService;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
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
        logger.info("分期乐接收入账结果结果消息 : {}", JSON.toJSON(request));

        //仅仅获取还款入账明细列表
        String channel = HttpReqContextLocal.getChannel();
        List<String> orderNos = request.getStageOrderNoList();

        List<LendOrder> lendOrderList = Lists.newArrayList();

        if (CollectionUtils.isNotEmpty(orderNos)) {
            for (String orderNo : orderNos) {
                LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(orderNo, channel);
                if (lendOrder == null) {
                    logger.warn("{}非本渠道入账订单，忽略", orderNo);
                    continue;
                }
                RepayOrder repayOrder = repayBasicService.queryByInnerSerial(request.getBizSerial());
                if (Objects.nonNull(repayOrder)) {
                    fqlRepayResultService.repayResultNotify(repayOrder);
                } else {
                    lendOrderList.add(lendOrder);
                }
            }
        }
        if (CollectionUtils.isNotEmpty(lendOrderList)) {
            repayResultNotify(lendOrderList, request);
        }
        return (RabbitMqProcessResponse) convertToDto(null);
    }

    private void repayResultNotify(List<LendOrder> lendOrderList, RepayApplyResultMsg request) {
        for (LendOrder lendOrder : lendOrderList) {
            //根据订单号获取还款计划信息
            OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());
            if (Objects.isNull(orderInfoResp)) {
                return;
            }
            //结清更新为结清状态
            if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name()) &&
                    !LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
                lendBasicService.payOffByOrderNo(lendOrder.getOrderNo(), request.getFinishedTime());
            }
        }
        if (CollectionUtils.isEmpty(request.getRepayDetailList())) {
            return;
        }
        List<PlanRepayDetail> successPlanRepayDetails = request.getRepayDetailList().stream()
                .filter(e -> DeductStatus.DEDUCT_SUCCESS.equals(e.getDeductStatus()) || DeductStatus.RECORD_SUCCESS.equals(e.getDeductStatus()))
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(successPlanRepayDetails)) {
            return;
        }
        FqlRepayResultNotify fqlRepayResultNotify = FqlRepayResultNotify.builder()
                .openId(lendOrderList.get(0).getCuid())
                .partnerTransId(request.getBizSerial())
                .payType(convertPayType(request.getRepayWay()))
                .payState(PayStateEnum.SUCCESS.getCode())
                .payStateDesc(successPlanRepayDetails.stream().map(PlanRepayDetail::getDeductDesc).reduce(Joiner.on(",")::join).orElse(PayStateEnum.SUCCESS.getMsg()))
                .repayDate(DateUtil.convert2Str(request.getFinishedTime(), STANDARD_DATE_TIME_FORMAT))
                .repayDetailList(successPlanRepayDetails.stream()
                        .map(e -> FqlRepayResultNotify.Item.builder().partnerRepayId(e.getStagePlanNo()).build()).collect(Collectors.toList()))
                .amount(NumberUtil.fen2YuanDouble(successPlanRepayDetails.stream().mapToInt(PlanRepayDetail::getRepayAmount).sum()))
                .build();
        notifyService.repayResultNotify(fqlRepayResultNotify);

        // 账单信息回调
        for (LendOrder lendOrder : lendOrderList) {
            notifyService.loanNotify(lendOrder, fqlRepayResultNotify.getRepayDetailList().stream().map(FqlRepayResultNotify.Item::getPartnerRepayId).collect(Collectors.toList()));

            //交易订单状态回调
            LendOrder lendOrder1 = lendBasicService.queryByOrderNoAndChannel(lendOrder.getOrderNo(), lendOrder.getChannel());
            if(LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder1.getLoanStatus())){
                notifyService.lendNotify(lendOrder1);
            }
        }
        UserApply ua = userApplyWrapMapper.getUserApplyPassByCuidNoStatus(lendOrderList.get(0).getCuid(), lendOrderList.get(0).getChannel());
        fqlQuotaCallBackService.creditQuotaPush(ua.getCuid(), ua.getLawid(),"还款");
    }

    public Integer convertPayType(RepayWay repayWay) {
        switch (repayWay) {
            case AO_OFFLINE:
            case MANUAL_REPAY:
                return PayTypeEnum.OFFLINE.getCode();
            default:
                return PayTypeEnum.DEDUCT.getCode();
        }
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

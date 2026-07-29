package cn.caijiajia.channelcore.difference.fql.service.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.fql.constants.repay.PayStateEnum;
import cn.caijiajia.channelcore.difference.fql.constants.repay.PayTypeEnum;
import cn.caijiajia.channelcore.difference.fql.entity.notify.FqlRepayResultNotify;
import cn.caijiajia.channelcore.difference.fql.service.credit.FqlQuotaCallBackService;
import cn.caijiajia.channelcore.difference.fql.service.notify.NotifyService;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.IRepayResultService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.utils.DateUtil.STANDARD_DATE_TIME_FORMAT;

/**
 * @author wuxiaoxing
 * @date 2022/11/6 17:11
 */
@Slf4j
@Service
public class FqlRepayResultService implements IRepayResultService {
    @Resource
    private IRepayBasicService repayBasicService;
    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private BizFlowExeService bizFlowExeService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private NotifyService notifyService;
    @Autowired
    private FqlQuotaCallBackService fqlQuotaCallBackService;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private DistributedLock distributedLock;

    @Override
    public String getCreditChannel() {
        return SystemConstant.FQL_ROUTENAME;
    }

    private static final List<String> FINAL_REPAY_ORDER_STATUS = Lists.newArrayList(RepayOrderStatusEnum.REPAY_SUCCESS.name(),
            RepayOrderStatusEnum.REPAY_FAIL.name(),RepayOrderStatusEnum.SUBMIT_FAIL.name());

    @Override
    public void repayResultNotify(RepayOrder repayOrder) {
        String key = "CC:FQL:repayResultNotify:" + repayOrder.getSerial() + repayOrder.getChannel();
        try {
            distributedLock.lock(key);
            LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(repayOrder.getOrderNo(), repayOrder.getChannel());
            //根据订单号获取还款计划信息
            OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(repayOrder.getOrderNo()).build());
            if (Objects.isNull(orderInfoResp)) {
                return;
            }
            //结清更新为结清状态
            if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())
                    && !LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
                lendBasicService.payOffByOrderNo(repayOrder.getOrderNo(), repayOrder.getUpdatedAt());
            }
            List<RepayOrder> repayOrderList = repayBasicService.queryListBySerialAndChannel(repayOrder.getSerial(), repayOrder.getChannel());
            repayResultNotify(repayOrderList);
        }catch (Exception e) {
            log.error("处理发生错误:repayResultNotify:" + key, e);
            throw e;
        } finally {
            distributedLock.unlock(key);
        }

    }

    @Override
    public void getAndDealLendResult(ResultHandleJobParams params) {
        if (CollectionUtils.isNotEmpty(params.getOrderNos())) {
            List<RepayOrder> repayOrderList = repayBasicService.queryRepayOrdersByOrderNos(params.getOrderNos());
            if (CollectionUtils.isNotEmpty(repayOrderList)) {
                for (RepayOrder repayOrder : repayOrderList) {
                    dealResult(repayOrder);
                }
            }
        } else {
            queryAndDeal(params, 0L, params.getStartTime(), params.getEndTime());
        }
    }

    private void queryAndDeal(ResultHandleJobParams params, Long startId, Date startTime, Date endTime) {
        List<RepayOrder> repayOrderList = repayBasicService.queryRepayOrders(params.getChannel(),
                RepayOrderStatusEnum.valueOf(params.getStatus()).name(), startTime, endTime, startId, params.getLimits());
        if (CollectionUtils.isNotEmpty(repayOrderList)) {
            for (RepayOrder repayOrder : repayOrderList) {
                dealResult(repayOrder);
            }
            queryAndDeal(params, repayOrderList.get(repayOrderList.size() - 1).getId(), startTime, endTime);
        }
    }

    private void dealResult(RepayOrder repayOrder) {
        try {
            Map<String, Object> facts = Maps.newHashMap();
            facts.put(BizFact.ASYN_HANDLE.getCode(), "Y");
            facts.put(BizFact.PROCESS_HANDLE_SOURCE.getCode(), "JOB");
            bizFlowExeService.callBackBizFlow(repayOrder.getInnerSerial(), facts);
        } catch (Exception e) {
            log.warn("RepayResultHandleJob erro {}", e.getMessage());
        }
    }

    private void repayResultNotify(List<RepayOrder> repayOrderList) {
        List<RepayOrder> noFinal = repayOrderList.stream().filter(e -> !FINAL_REPAY_ORDER_STATUS.contains(e.getStatus())).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(noFinal)){
            return;
        }
        UserInfo userInfo = userService.queryByCuidAndChannel(repayOrderList.get(0).getCuid(), repayOrderList.get(0).getChannel());
        if (userInfo == null) {
            throw new BizException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }

        List<LendOrder> lendOrderList = Lists.newArrayList();
        List<FqlRepayResultNotify.Item> repayDetailList = Lists.newArrayList();
        List<PayStateEnum> payStateList = Lists.newArrayList();
        List<String> messageList = Lists.newArrayList();
        Integer successAmount = 0;
        Integer amount = 0;
        for (RepayOrder repayOrder : repayOrderList) {
            LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(repayOrder.getOrderNo(), repayOrder.getChannel());
            if (lendOrder == null) {
                throw new BizException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                        ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
            }
            lendOrderList.add(lendOrder);
            List<Integer> stageNoList = JSON.parseArray(repayOrder.getStages(), Integer.class);
            OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(repayOrder.getOrderNo()).build());

            List<OrderPlanResp> orderPlanRespList = orderInfoResp.getPlans().stream()
                    .filter(e -> stageNoList.contains(e.getStageNo()))
                    .collect(Collectors.toList());

            List<FqlRepayResultNotify.Item> itemList = orderPlanRespList.stream().map(e -> FqlRepayResultNotify.Item.builder().partnerRepayId(e.getStagePlanNo()).build()).collect(Collectors.toList());

            PayStateEnum payState = convertState(repayOrder);

            if (RepayOrderStatusEnum.REPAY_FAIL.name().equals(repayOrder.getStatus()) || RepayOrderStatusEnum.REPAY_SUCCESS.name().equals(repayOrder.getStatus())) {
                RepayApplyResultResp repayApplyResultResp = JSON.parseObject(repayOrder.getResultInfo(), RepayApplyResultResp.class);
                if (RepayStatus.isPartSuccess(repayApplyResultResp.getStatus())) {
                    payState = PayStateEnum.SUCCESS;
                }
                successAmount += repayApplyResultResp.getSuccessAmount();
                amount += repayApplyResultResp.getRepayAmount();
            }else {
                amount += orderPlanRespList.stream().mapToInt(OrderPlanResp::getAmount).sum();
            }
            repayDetailList.addAll(itemList);
            payStateList.add(payState);
            if(PayStateEnum.FAIL.equals(payState)){
                messageList.add(repayOrder.getMessage());
            }
        }
        FqlRepayResultNotify fqlRepayResultNotify = FqlRepayResultNotify.builder()
                .openId(repayOrderList.get(0).getCuid())
                .fqlTransId(repayOrderList.get(0).getSerial())
                .partnerTransId("H"+repayOrderList.get(0).getSerial())
                .payType(PayTypeEnum.MANUAL.getCode())
                .payState(payStateList.contains(PayStateEnum.SUCCESS)?PayStateEnum.SUCCESS.getCode():PayStateEnum.FAIL.getCode())
                .amount(NumberUtil.fen2YuanDouble(successAmount>0?successAmount:amount))
                .payStateDesc(CollectionUtils.isNotEmpty(messageList)?StringUtils.join(messageList,","):PayStateEnum.SUCCESS.getMsg())
                .repayDate(DateUtil.convert2Str(repayOrderList.get(0).getCreatedAt(), STANDARD_DATE_TIME_FORMAT))
                .repayDetailList(repayDetailList)
                .build();

        //推送还款结果
        notifyService.repayResultNotify(fqlRepayResultNotify);

        // 账单信息回调
        if (PayStateEnum.SUCCESS.getCode().equals(fqlRepayResultNotify.getPayState())) {
            for (LendOrder lendOrder : lendOrderList) {
                notifyService.loanNotify(lendOrder, fqlRepayResultNotify.getRepayDetailList().stream().map(FqlRepayResultNotify.Item::getPartnerRepayId).collect(Collectors.toList()));
            }
        }

        //交易订单状态回调
        for (LendOrder lendOrder : lendOrderList) {
            if(LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())){
                notifyService.lendNotify(lendOrder);
            }
        }

        UserApply ua = userApplyWrapMapper.getUserApplyPassByCuidNoStatus(repayOrderList.get(0).getCuid(), repayOrderList.get(0).getChannel());
        fqlQuotaCallBackService.creditQuotaPush(ua.getCuid(), ua.getLawid(),"还款");
    }

    private PayStateEnum convertState(RepayOrder repayOrder) {
        RepayOrderStatusEnum repayOrderStatusEnum = RepayOrderStatusEnum.valueOf(repayOrder.getStatus());
        switch (repayOrderStatusEnum) {
            case REPAY_SUCCESS:
                return PayStateEnum.SUCCESS;
            case SUBMIT_FAIL:
            case REPAY_FAIL:
                return PayStateEnum.FAIL;
            default:
                return PayStateEnum.PAYING;
        }

    }

}

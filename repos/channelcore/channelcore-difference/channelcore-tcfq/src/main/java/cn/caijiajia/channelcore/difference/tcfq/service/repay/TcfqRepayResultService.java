package cn.caijiajia.channelcore.difference.tcfq.service.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.tcfq.constants.ActiveCode;
import cn.caijiajia.channelcore.difference.tcfq.constants.repay.RepayNotifyStatusEnum;
import cn.caijiajia.channelcore.difference.tcfq.entity.notify.TcfqRepayResultNotify;
import cn.caijiajia.channelcore.difference.tcfq.service.web.TcfqNotifyService;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.enums.*;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.IRepayResultService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2022/11/6 17:11
 */
@Slf4j
@Service
public class TcfqRepayResultService implements IRepayResultService {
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
    private TcfqRepayPlanService tcfqRepayPlanService;
    @Autowired
    private TcfqNotifyService tcfqNotifyService;

    @Override
    public String getCreditChannel() {
        return SystemConstant.TCFQ_ROUTENAME;
    }

    @Override
    public void repayResultNotify(RepayOrder repayOrder) {
        //推送还款结果
        String channel = repayOrder.getChannel();
        TcfqRepayResultNotify tcfqRepayResultNotify = this.getRepayResultNotify(repayOrder);
        tcfqNotifyService.notify("repayResultNotify", tcfqRepayResultNotify, null, ActiveCode.REPAY_NOTIFY.getCode());
        //根据订单号获取还款计划信息
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(repayOrder.getOrderNo()).build());
        if (orderInfoResp != null) {
            LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(repayOrder.getOrderNo(), channel);
            //结清更新为结清状态
            if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())
                    && !LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
                lendBasicService.payOffByOrderNo(repayOrder.getOrderNo(), repayOrder.getUpdatedAt());
                // 推送订单状态
                tcfqRepayPlanService.convertLoanStatusNotify(lendOrder);
            }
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

    private TcfqRepayResultNotify getRepayResultNotify(RepayOrder repayOrder) {
        if (repayOrder == null) {
            throw new BizException(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getMsg());
        }
        UserInfo userInfo = userService.queryByCuidAndChannel(repayOrder.getCuid(), repayOrder.getChannel());
        if (userInfo == null) {
            throw new BizException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }
        LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(repayOrder.getOrderNo(), repayOrder.getChannel());
        if (lendOrder == null) {
            throw new BizException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        return TcfqRepayResultNotify.builder()
                .customerId(lendOrder.getCuid())
                .repayReqNo(repayOrder.getSerial())
                .repayStatus(convertResult(repayOrder))
                .repayDate(repayOrder.getUpdatedAt())
                .repayType(repayOrder.getRepayType())
                .creditUseReqNo(lendOrder.getSerial())
                .resultDesc(repayOrder.getMessage())
                .build();
    }

    private String convertResult(RepayOrder repayOrder) {
        RepayOrderStatusEnum repayOrderStatusEnum = RepayOrderStatusEnum.valueOf(repayOrder.getStatus());
        switch (repayOrderStatusEnum) {
            case REPAY_SUCCESS:
                return RepayNotifyStatusEnum.APPROVAL_SUCCESS.name();
            case CREATED:
            case PROCESSING:
                return RepayNotifyStatusEnum.APPROVING.name();
            default:
                return RepayNotifyStatusEnum.APPROVAL_FAIL.name();
        }

    }

}

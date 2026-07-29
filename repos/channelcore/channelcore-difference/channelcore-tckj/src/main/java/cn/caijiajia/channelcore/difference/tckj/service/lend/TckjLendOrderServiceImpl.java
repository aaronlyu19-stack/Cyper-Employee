package cn.caijiajia.channelcore.difference.tckj.service.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.tckj.service.repay.TckjRepayPlanService;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.difference.lend.ILendOrderService;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * <pre>
 * 借款订单服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/10
 */
@Slf4j
@Service
public class TckjLendOrderServiceImpl implements ILendOrderService {

    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private TckjRepayPlanService tckjRepayPlanService;

    @Override
    public String channel() {
        return SystemChannel.TCKJ.getChannel();
    }

    @Override
    public void notifyExceed(LendOrder lendOrder) {
        final String orderNo = lendOrder.getOrderNo();
        //根据订单号获取还款计划信息
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(orderNo).build());
        if (orderInfoResp != null && orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.EXCEED.name())) {
            log.info("orderNo {} receive order Exceed msg", orderNo);
            // 推送逾期状态
            tckjRepayPlanService.convertLoanExceedNotify(lendOrder);
            // 推送还款计划
            tckjRepayPlanService.convertRepayPlanAndNotify(lendOrder, orderInfoResp);
        }
    }

    @Override
    public void notifyPayOff(LendOrder lendOrder) {
        final String orderNo = lendOrder.getOrderNo();
        //根据订单号获取还款计划信息
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(orderNo).build());
        if (orderInfoResp != null && orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())) {
            log.info("orderNo {} receive order payoff msg", orderNo);
            // 推送逾期状态
            tckjRepayPlanService.convertLoanStatusNotify(lendOrder);
            // 推送还款计划
            tckjRepayPlanService.convertRepayPlanAndNotify(lendOrder, orderInfoResp);
        }

    }
}

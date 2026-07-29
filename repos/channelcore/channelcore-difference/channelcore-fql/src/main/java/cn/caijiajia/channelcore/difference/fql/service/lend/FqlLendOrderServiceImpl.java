package cn.caijiajia.channelcore.difference.fql.service.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.fql.service.notify.NotifyService;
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
 * @author wuxiaoxing
 * @date 2023/2/14 17:10
 */
@Slf4j
@Service
public class FqlLendOrderServiceImpl implements ILendOrderService {
    @Resource
    private IRepayPlanService repayPlanService;

    @Autowired
    private NotifyService notifyService;

    @Override
    public String channel() {
        return SystemChannel.FQL.getChannel();
    }

    @Override
    public void notifyExceed(LendOrder lendOrder) {
        final String orderNo = lendOrder.getOrderNo();
        //根据订单号获取还款计划信息
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(orderNo).build());
        if (orderInfoResp != null && orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.EXCEED.name())) {
            log.info("orderNo {} receive order Exceed msg", orderNo);
            notifyService.loanNotify(lendOrder,null);
        }
    }

    @Override
    public void notifyPayOff(LendOrder lendOrder) {
        return;
    }

}

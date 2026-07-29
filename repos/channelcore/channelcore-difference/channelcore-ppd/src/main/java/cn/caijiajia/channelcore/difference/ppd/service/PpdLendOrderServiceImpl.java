package cn.caijiajia.channelcore.difference.ppd.service;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.difference.lend.ILendOrderService;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


import static cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant.RouteName_Code;

/**
 * <pre>
 * PPD订单回调相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/4/12
 */
@Slf4j
@Service
public class PpdLendOrderServiceImpl implements ILendOrderService {

    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private PpdRepayPlanService ppdRepayPlanService;

    @Override
    public String channel() {
        return RouteName_Code;
    }

    @Override
    public void notifyExceed(LendOrder lendOrder) {

    }

    @Override
    public void notifyPayOff(LendOrder lendOrder) {
        final String orderNo = lendOrder.getOrderNo();
        //根据订单号获取还款计划信息
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(orderNo).build());
        if (orderInfoResp != null && orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())) {
            log.info("orderNo {} receive order payoff msg", orderNo);
            /// 推送还款计划列表
            ppdRepayPlanService.notifyRepayPlan(lendOrder, orderInfoResp);
        }
    }


}

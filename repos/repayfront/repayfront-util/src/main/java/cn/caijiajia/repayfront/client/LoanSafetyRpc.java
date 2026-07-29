package cn.caijiajia.repayfront.client;

import cn.caijiajia.loan.common.bo.BillDetailBo;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.bill.BillQueryReq;
import cn.caijiajia.loan.common.resp.bill.BillQueryResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanBillFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import cn.caijiajia.repayfront.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.assertj.core.util.Sets;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/**
 * @author liMingLiang
 * @date 2020/3/3
 */
@Slf4j
@Component
public class LoanSafetyRpc {

    private static final Logger LOGGER = Logger.of(log);

    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;

    @Autowired
    private LoanBillFeignClientProxy loanBillFeignClientProxy;

    public OrdersInfo getOrderInfoWithoutPlan(String uid, String stageOrderNo) {
        StageOrdersResp resp = loanFeignClientProxy.getOrdersInfo(uid, null, Lists.newArrayList(stageOrderNo), null, false, null);
        return checkAndGetOrderInfo(stageOrderNo, resp);
    }

    public OrdersInfo getOrderInfoWithPlan(String uid, String stageOrderNo) {
        StageOrdersResp resp = loanFeignClientProxy.getOrdersInfo(uid, null, Lists.newArrayList(stageOrderNo), null, true, null);
        OrdersInfo ordersInfo = checkAndGetOrderInfo(stageOrderNo, resp);
        checkPlanInfo(ordersInfo);
        return ordersInfo;
    }

    public List<OrdersInfo> getOrderInfoListWithPlan(String uid, List<String> stageOrderNoList) {
        StageOrdersResp resp = loanFeignClientProxy.getOrdersInfo(uid, null, stageOrderNoList, null, true, null);
        return checkAndGetOrderInfoList(stageOrderNoList, resp);
    }

    private List<OrdersInfo> checkAndGetOrderInfoList(List<String> stageOrderNoList, StageOrdersResp resp) {
        Set<String> stageOrderNoSet = Sets.newHashSet(stageOrderNoList);
        if (resp == null || CollectionUtils.isEmpty(resp.getOrdersInfoList())) {
            throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.REPAY_AUDIT_ORDER_NO_NOT_FOUND, JSON.toJSONString(stageOrderNoList));
        }
        for (OrdersInfo ordersInfo : resp.getOrdersInfoList()) {
            stageOrderNoSet.remove(ordersInfo.getOrderNo());
        }
        if (!stageOrderNoSet.isEmpty()) {
            LOGGER.warn(null, LogPayLoad.of("根据指定的订单号列表未查询到所有的订单信息，请检查逻辑的正确性", stageOrderNoList));
        }
        return resp.getOrdersInfoList();
    }

    private void checkPlanInfo(OrdersInfo ordersInfo) {
        List<OrdersInfo.PlanInfo> planInfoList = ordersInfo.getPlanInfoList();
        if (CollectionUtils.isEmpty(planInfoList)) {
            throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.REPAY_AUDIT_ORDER_NO_NOT_FOUND, JSON.toJSONString(ordersInfo));
        }
    }

    private OrdersInfo checkAndGetOrderInfo(String stageOrderNo, StageOrdersResp resp) {
        if (resp == null || CollectionUtils.isEmpty(resp.getOrdersInfoList())) {
            throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.REPAY_AUDIT_ORDER_NO_NOT_FOUND, stageOrderNo);
        }
        if (resp.getOrdersInfoList().size() != 1) {
            LOGGER.warn(null, LogPayLoad.of("根据一个订单号查询到了多个订单信息，请检查逻辑的正确性", stageOrderNo));
        }
        return resp.getOrdersInfoList().get(0);
    }

    public BillDetailBo getBillInfo(String uid, String billCycleNo) {
        BillQueryReq.QueryBillCycleRage cycleRage = new BillQueryReq.QueryBillCycleRage();
        cycleRage.setStartBillCycle(billCycleNo);
        cycleRage.setEndingBillCycle(billCycleNo);
        BillQueryReq req = new BillQueryReq();
        req.setUid(uid);
        req.setQueryBillCycleRage(cycleRage);
        BillQueryResp resp = loanBillFeignClientProxy.billQuery(req);
        if (resp == null || CollectionUtils.isEmpty(resp.getBills())) {
            throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.REPAY_AUDIT_BILL_CYCLE_NO_NOT_FOUND, billCycleNo);
        }
        if (resp.getBills().size() != 1) {
            LOGGER.warn(null, LogPayLoad.of("根据一个账期号查询到了多个账单信息，请检查逻辑的正确性", billCycleNo));
        }
        return resp.getBills().get(0);
    }
}

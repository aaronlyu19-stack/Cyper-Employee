package cn.caijiajia.repayengine.service.test.mock.loan;

import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanRepayFeignClientProxy;
import cn.caijiajia.repayengine.service.impl.repay.bill.bo.StagePlanStatus;
import cn.caijiajia.repayengine.service.test.creator.LoanIncomeCreator;
import cn.caijiajia.repayengine.service.test.utils.DataStoreUtil;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.mockito.Mockito;
import org.modelmapper.ModelMapper;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/7/3
 */
public class LoanClientMock {

    public static void stab(LoanFeignClientProxy loanFeignClientProxy) {
        Mockito.when(loanFeignClientProxy.getOrdersInfo(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenAnswer(mock -> {
            String uid = mock.getArgument(0);
            List<String> orderList = mock.getArgument(2);
            List<OrdersInfo> ordersInfoList = null;

            if (StringUtils.isNotBlank(uid)) {
                ordersInfoList = DataStoreUtil.getOrdersInfoByUid(uid);
            }

            if (CollectionUtils.isNotEmpty(orderList)) {
                ordersInfoList = DataStoreUtil.getOrdersInfoListByStageOrderNos(orderList);
            }
            if (CollectionUtils.isEmpty(ordersInfoList)) {
                return null;
            }
            return StageOrdersResp.builder()
                    .ordersInfoList(ordersInfoList)
                    .build();
        });

        Mockito.when(loanFeignClientProxy.lockPlans(Mockito.any())).thenAnswer(mock -> null);
        Mockito.when(loanFeignClientProxy.income(Mockito.any())).thenAnswer(mock -> null);
        Mockito.when(loanFeignClientProxy.accountAdjust(Mockito.any())).thenAnswer(mock -> null);
    }

    public static void stab(LoanOrderFeignClientProxy loanOrderFeignClientProxy, ModelMapper modelMapper) {
        Mockito.when(loanOrderFeignClientProxy.getPlanInfo(Mockito.any())).thenAnswer(mock -> Lists.newArrayList());

        Mockito.when(loanOrderFeignClientProxy.getRepayInfoStagePlan(Mockito.any())).thenAnswer(mock -> {
            String stagePlanNo = mock.getArgument(0);
            Pair<OrdersInfo, OrdersInfo.PlanInfo> pair = DataStoreUtil.getPlanInfoPairByStagePlanNo(stagePlanNo);
            OrdersInfo ordersInfo = pair.getLeft();
            StagePlanResp resp = modelMapper.map(pair.getRight(), StagePlanResp.class);
            resp.setStatus(StagePlanStatus.LENDING.name());
            resp.setBank(ordersInfo.getBank());
            resp.setBusinessType(ordersInfo.getBusinessType());
            resp.setUid(ordersInfo.getUid());
            resp.setOrderNo(ordersInfo.getOrderNo());
            return resp;
        });
    }

    public static void stab(LoanRepayFeignClientProxy loanRepayFeignClientProxy) {
        Mockito.when(loanRepayFeignClientProxy.repayIncome(Mockito.any()))
                .thenAnswer(mock -> LoanIncomeCreator.createRepayIncomeResp(mock.getArgument(0)));
    }

}

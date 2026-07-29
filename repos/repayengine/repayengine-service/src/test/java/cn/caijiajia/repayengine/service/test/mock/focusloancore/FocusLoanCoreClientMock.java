package cn.caijiajia.repayengine.service.test.mock.focusloancore;

import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.repayengine.client.feign.FocusLoanCoreClient;
import cn.caijiajia.repayengine.service.test.creator.BankStageOrderCreator;
import cn.caijiajia.repayengine.service.test.utils.DataStoreUtil;
import org.assertj.core.util.Lists;
import org.mockito.Mockito;

import java.util.List;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2021/3/22 10:55
 **/
public class FocusLoanCoreClientMock {


    public static void stab(FocusLoanCoreClient focusLoanCoreClient) {
        Mockito.when(focusLoanCoreClient.getStageOrder(Mockito.anyString(), Mockito.anyString())).thenAnswer(mock -> {
            String stageOrderNo = mock.getArgument(1);
            OrdersInfo ordersInfo = DataStoreUtil.getOrdersInfoByStageOrderNo(stageOrderNo);
            return BankStageOrderCreator.createBankStageOrderBo(ordersInfo);
        });

        Mockito.when(focusLoanCoreClient.getStageOrderList(Mockito.anyList(), Mockito.anyList())).thenAnswer(mock -> {
            List<String> stageOrderNoList = mock.getArgument(0);
            List<String> stagePlanNoList = mock.getArgument(1);

            List<OrdersInfo> ordersInfoList = DataStoreUtil.getOrdersInfoListByStageOrderNos(stageOrderNoList);
            List<BankStageOrderBo> bankStageOrderBoList = Lists.newArrayList();
            ordersInfoList.stream().forEach(ordersInfo -> {
                bankStageOrderBoList.add(BankStageOrderCreator.createBankStageOrderBo(ordersInfo, stagePlanNoList));
            });
            return bankStageOrderBoList;
        });

    }
}

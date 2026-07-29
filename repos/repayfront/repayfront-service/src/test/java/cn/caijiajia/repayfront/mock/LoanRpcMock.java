package cn.caijiajia.repayfront.mock;

import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.repayfront.client.LoanSafetyRpc;
import org.apache.commons.compress.utils.Lists;
import org.mockito.Mockito;

import java.util.List;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/4/26 09:02
 **/
public class LoanRpcMock {
    public static void stab(LoanSafetyRpc loanSafetyRpc) {
        Mockito.when(loanSafetyRpc.getOrderInfoListWithPlan(Mockito.any(), Mockito.any())).thenAnswer(mock -> {
            List<OrdersInfo> ordersInfoList = Lists.newArrayList();
            return ordersInfoList;
        });
    }
}

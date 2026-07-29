package cn.caijiajia.repayengine.service.test.mock.loancore;

import cn.caijiajia.repayengine.service.test.creator.*;
import cn.sunline.feignclient.*;
import org.mockito.Mockito;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2021/3/16 15:07
 **/
public class LoanCoreClientMock {

    public static void stab(OrderClient orderClient) {
        Mockito.when(orderClient.tnqOrder(Mockito.any())).thenAnswer(mock -> TNQOrderFeignCreator.creator(mock.getArgument(0)));
    }

    public static void stab(StmtQueryClient stmtQueryClient) {
        Mockito.when(stmtQueryClient.tntStmtQueryGroup(Mockito.any())).thenAnswer(mock -> TNTStmtQueryFeignCreator.creator(mock.getArgument(0)));
    }

    public static void stab(ContractClient contractClient) {
        Mockito.when(contractClient.tnqContract(Mockito.any())).thenAnswer(mock -> TNQContractFeignCreator.creator(mock.getArgument(0)));
    }

    public static void stab(TfmRepayPlansClient tfmRepayPlansClient) {
        Mockito.when(tfmRepayPlansClient.tfmRepayPlans(Mockito.any())).thenAnswer(mock -> TFMRepayPlansFeignCreator.creator(mock.getArgument(0)));
    }

    public static void stab(RepayClient repayClient) {
        Mockito.when(repayClient.tfcRepay(Mockito.any())).thenAnswer(mock -> RepayIncomeFeignCreator.creator(mock.getArgument(0)));
    }

    public static void stab(TfmCancleRepayPlansClient tfmCancleRepayPlansClient) {
        Mockito.when(tfmCancleRepayPlansClient.tfmCancelRepayPlans(Mockito.any())).thenAnswer(mock -> TFMCancelRepayPlansFeignCreator.creator(mock.getArgument(0)));
    }

    public static void stab(RefundClient refundClient) {
        Mockito.when(refundClient.tfbRefundNotice(Mockito.any())).thenAnswer(mock -> TFBRefundNoticeFeignCreator.creator(mock.getArgument(0)));
    }

}

package cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconOperationContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.syncplan.ClearingSyncPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ClearingRepayReconAgentTest extends BaseMockTest {

    @InjectMocks
    private ClearingRepayReconAgent repayReconAgent;
    @Mock
    private ClearingCheckHelper clearingCheckHelper;
    @Mock
    protected DistributedLock distributedLock;
    @Mock
    private RepayPlanService repayPlanService;
    @Mock
    private ClearingSyncPlanService clearingSyncPlanService;
    @Mock
    private ClearingRepayReconProcessorSelector clearingRepayReconProcessorSelector;

    @Before
    public void init() {
        when(clearingCheckHelper.supportBank(any())).thenReturn(true);

    }

    @Test
    public void testHandle() {
        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        stageOrder.setStageOrderNo("CH111111");
        stageOrder.setFund(BankEnum.FENQILEFUND.name());
        when(stageOrderService.getStageOrderLoanReceiptNo(any())).thenReturn(null);
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        List<JSONObject> repayReconInfos = new ArrayList<>();
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        String jsonStr = "{\"repayMode\":\"1\",\"transId\":\"CH2021092310000822-2\",\"actualRepaidFee\":0,\"actualRepaidPrincipal\":66880,\"actualRepaidPenalty\":0,\"stageOrder\":\"CH202109231000082\",\"actualRepaidInterest\":0,\"repayNo\":\"aire2021092300000000000000001173\",\"principal\":66880.00,\"reconType\":\"REPAY\",\"stage\":\"2\",\"transAmt\":66880.00,\"transDate\":\"20210922\",\"originData\":\"{\\\"accountDate\\\":\\\"20210922\\\",\\\"autoRepayInd\\\":\\\"0\\\",\\\"feeRepay\\\":\\\"0.00\\\",\\\"interestRepay\\\":\\\"0.00\\\",\\\"outerLoanId\\\":\\\"CH202109231000082\\\",\\\"outerTransactionId\\\":\\\"aire2021092300000000000000001173\\\",\\\"paymentChannel\\\":\\\"1\\\",\\\"penaltyRepay\\\":\\\"0.00\\\",\\\"principalRepay\\\":\\\"668.80\\\",\\\"scheduleNo\\\":\\\"2\\\",\\\"status\\\":\\\"1\\\",\\\"totalAmt\\\":\\\"668.80\\\",\\\"transactionDate\\\":\\\"20210922\\\",\\\"unionOrderId\\\":\\\"20210922095794380202713655051\\\"}\",\"transStatus\":\"SUCCESS\"}";
        repayReconInfos.add(JSONObject.parseObject(jsonStr));

        RepayPlanItemBo currPlanBo = new RepayPlanItemBo();
        currPlanBo.setStageNo(1);
        currPlanBo.setVersion(1);
        currPlanBo.setFundStatus(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());
        currPlanBo.setUnpaidTotalAmount(0);
        when(repayPlanService.listRepayPlan(any())).thenReturn(null).thenReturn(Arrays.asList(currPlanBo));

        doNothing().when(clearingSyncPlanService).syncPlan(any());
        doNothing().when(clearingRepayReconProcessorSelector).selectAndProcess(any(),any());

        when(distributedLock.lock(any())).thenReturn(null);
        doNothing().when(distributedLock).unlock(any());
        repayReconAgent.handle(repayReconInfos, ClearingRepayReconOperationContext.builder().build());

    }

}
package cn.caijiajia.fundcore.service.fundcore.clearing;

import cn.caijiajia.bankgateway.common.req.SparklingRepayPlanSyncReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.ClearingQueryAssetPlanContext;
import cn.caijiajia.fundcore.bo.clearing.SparklingRepayPlanDto;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.queryplan.ClearingFetchRepayPlanFactory;
import cn.caijiajia.fundcore.service.fundcore.clearing.queryplan.ClearingFetchRepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.sparkling.ISparklingRepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.sparkling.SparklingRepayPlanFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class ClearingCommonServiceTest extends BaseMockTest {

    @InjectMocks
    ClearingCommonService service;
    @Mock
    protected ClearingFetchRepayPlanFactory fetchRepayPlanFactory;
    @Mock
    private SparklingRepayPlanFactory sparklingRepayPlanFactory;

    @Test
    public void listAssetPlan() {
        when(fetchRepayPlanFactory.getHandler(any(),anyString())).thenReturn(new ClearingFetchRepayPlanService() {

            @Override
            public RepayPlanStoreResult queryAssetRepayPlan(ClearingQueryAssetPlanContext context) {
                RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
                List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
                RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
                repayPlan.setStageNo(1);
                repayPlan.setCurrentStatus(BankPlanStatusEnum.LENDING);
                assetPlans.add(repayPlan);
                repayPlanStoreResult.setPlans(assetPlans);
                return repayPlanStoreResult;
            }

            @Override
            public List<String> supportBanks() {
                return Arrays.asList(BankEnum.FENQILEFUND.name());
            }
        });
        ClearingQueryAssetPlanContext build = ClearingQueryAssetPlanContext.builder().bank(DbKeyThreadlocalStore.getBankThreadLocal()).build();
        StageOrder stageOrder = new StageOrder();
        stageOrder.setAssetId("SRCBANK");
        build.setStageOrder(stageOrder);

        service.listAssetPlan(build);
    }

    @Test
    public void syncSparklingRepayPlan() {

        when(sparklingRepayPlanFactory.getService(anyString())).thenReturn(new ISparklingRepayPlanService() {
            @Override
            public ClearType getType() {
                return null;
            }

            @Override
            public void saveRepayPlan(SparklingRepayPlanDto dto) {

            }
        });

        SparklingRepayPlanSyncReq req = new SparklingRepayPlanSyncReq();
        req.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        SparklingRepayPlanSyncReq.RepayPlanAmountItemBo sparklingRepayPlanAmountItemBo = new SparklingRepayPlanSyncReq.RepayPlanAmountItemBo();
        req.setAmountItemBos(Arrays.asList(sparklingRepayPlanAmountItemBo));
        req.setClearType(ClearType.REPAY.name());
        service.syncSparklingRepayPlan(req);
    }
}
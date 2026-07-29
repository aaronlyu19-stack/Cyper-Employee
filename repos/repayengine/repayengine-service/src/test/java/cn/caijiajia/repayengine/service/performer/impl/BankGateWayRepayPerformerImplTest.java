package cn.caijiajia.repayengine.service.performer.impl;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;


/**
 * @description:
 * @author: wuqingwu
 * @create: 2024/03/05 17:32
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class BankGateWayRepayPerformerImplTest {

    @InjectMocks
    private BankGateWayRepayPerformerImpl bankGateWayRepayPerformer;
    @Mock
    private LoanCoreQueryService loanCoreQueryService;

    @Test
    public void doMultiRepay(){
        //百信DCP，资金支持多订单一笔扣款，进行doMultiRepay方法单测
        BaseDeductBill deductBill = BaseDeductBill.builder().build();
        StagePlanRepayComponent stagePlanRepayComponent = StagePlanRepayComponent.builder().stageOrderNo("CH202208251170117")
                .stagePlanNo("CH2022082511701171209")
                .stageNo(10)
                .build();
        RepaymentBillHandleForDcp repaymentBillHandleForDcp = RepaymentBillHandleForDcp.builder().repayTrialPlanListComponent(
                RepayTrialPlanListComponent.builder()
                        .assetBank(BankEnum.AIBANKDCP)
                        .assetId("AIBANKDCP")
                        .repayAmount(100)
                        .stagePlanRepayComponentList(Lists.newArrayList(stagePlanRepayComponent))
                        .build()
        ).build();

        StageOrderWrapper orderWrapper = StageOrderWrapper.builder().stageOrderNo("CH202208251170117").build();
        Mockito.when(loanCoreQueryService.listRepayStageOrderWrapper(Mockito.any(),Mockito.any(),Mockito.any(),
                Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(Lists.newArrayList(orderWrapper));

        bankGateWayRepayPerformer.doMultiRepay(deductBill,repaymentBillHandleForDcp);
    }
}

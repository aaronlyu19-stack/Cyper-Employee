package cn.caijiajia.repayengine.service.clearing.impl;

import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.client.feign.FundWallClient;
import cn.caijiajia.repayengine.client.wrapper.AmcCompanyWrapper;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.service.clearing.repository.IClearingBillRepository;
import cn.caijiajia.repayengine.service.repaytrial.dto.RepayTrialV3Resp;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.billextend.*;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

/**
 * @description: 单测
 * @author: wuqingwu
 * @create: 2024/09/03 17:38
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class ClearingServiceImplTest {

    @InjectMocks
    private ClearingServiceImpl clearingService;
    @Mock
    private IClearingBillRepository clearingBillRepository;
    @Mock
    private BankGateWayClient bankGateWayClient;
    @Mock
    private FundWallClient fundWallClient;

    @Test
    public void jTest(){

        Mockito.when(clearingBillRepository.selectList(Mockito.any())).thenReturn(Lists.newArrayList());
        clearingService.selectByRepaymentBill("repaymentBillNo_1111");
        clearingService.selectByRepaymentBillList(Lists.newArrayList("repaymentBillNo_1111"));
    }

    /**
     * 清分试算获取金额
     */
    @Test
    public void calcShareAmount(){
        //客账试算单构建
        RepayTrialV3Resp.StagePlanRepayComponent stagePlanRepayComponent = RepayTrialV3Resp.StagePlanRepayComponent.builder().stageOrderNo("CH20250000000001").stageNo(1).planRepayAmount(100).build();
        RepayTrialV3Resp.StageOrderRepayComponent stageOrderRepayComponent = RepayTrialV3Resp.StageOrderRepayComponent.builder().stagePlanRepayComponentList(Lists.newArrayList(stagePlanRepayComponent)).build();
        RepayTrialResultComponent trialResultComponent = RepayTrialResultComponent.builder().stageOrderRepayComponentList(Lists.newArrayList(stageOrderRepayComponent)).build();

        //资方试算返回构建
        CommonRepayTrialResp.BalanceItemPlan balanceItemPlan = CommonRepayTrialResp.BalanceItemPlan.builder().stage(1).currentItems(Lists.newArrayList()).build();
        Mockito.when(bankGateWayClient.commonTrial(Mockito.any())).thenReturn(CommonRepayTrialResp.builder()
                .balanceItemList(Lists.newArrayList(balanceItemPlan))
                .repayAmount(1).build());

        //清分请求
        boolean result = clearingService.calcShareAmount(RepayTrialBill.builder()
                        .trialResultComponent(trialResultComponent)
                        .trialResultAmount(100L).build(),
                DeductBill.builder().assetBank(BankEnum.XIANBANK)
                        .deductAmount(100)
                        .build());
        Assert.assertTrue(result);
    }

    @Test
    public void testCalcPartnerShareAmount() {
        // Setup
        DeductBillExtInfo extInfo = DeductBillExtInfo.builder()
                .multiShare(true)
                .build();

        DeductBill deductBill = DeductBill.builder()
                .uid("uid")
                .repayApplyNo("repayApplyNo")
                .repaymentBillNo("repaymentBillNo")
                .deductBillNo("deductBillNo")
                .payChannel(PayChannel.PARTNER)
                .payType(PayType.DEBIT_CARD)
                .deductAmount(10000)
                .assetBank(BankEnum.BOSC)
                .extInfo(extInfo)
                .build();

        RepayTrialResultComponent trialResultComponent = RepayTrialResultComponent.builder()
                .stageOrderRepayComponentList(Lists.newArrayList(
                        RepayTrialV3Resp.StageOrderRepayComponent.builder()
                                .stageOrderNo("stageOrderNo")
                                .build()
                ))
                .build();

        RepayTrialBill repayTrialBill = RepayTrialBill.builder()
                .repayTrialBillNo("repayTrialBillNo")
                .uid("uid")
                .repayApplyNo("repayApplyNo")
                .repayContractNo("repayContractNo")
                .repaymentBillNo("repaymentBillNo")
                .repayWay(RepayWay.AUTO_DEDUCT)
                .repayCategory(RepayCategory.STAGE)
                .trialResultComponent(trialResultComponent)
                .trialResultAmount(10000L)
                .build();

        // Configure FundWallClient.getAmcCompanyInfo(...)
        AmcCompanyWrapper amcCompanyWrapper = AmcCompanyWrapper.builder()
                .amcCode("amcCode")
                .amcCompany("amcCompany")
                .unifiedSocialCreditCode("unifiedSocialCreditCode")
                .profitSharingRatio1(new BigDecimal("0.10"))
                .profitSharingRatio2(new BigDecimal("0.30"))
                .splitProfitsType("THIRD_PARTY")
                .build();
        when(fundWallClient.getAmcCompanyInfo(Mockito.anyString())).thenReturn(amcCompanyWrapper);

        // Run the test
        boolean result = clearingService.calcPartnerShareAmount(deductBill, repayTrialBill);

        // Verify the results
        assertTrue(result);
    }
}

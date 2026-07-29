package cn.caijiajia.channelcore.components.servcice.lend;

import cn.caijiajia.channelcore.components.domain.lend.LendPlanInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.StageOrderBO;
import cn.caijiajia.channelcore.components.integration.tradeengine.TradeEngineProxy;
import cn.caijiajia.channelcore.components.service.lend.LendConverter;
import cn.caijiajia.loancore.common.resp.SubLoanItem;
import cn.caijiajia.loancore.common.resp.SubTermItem;
import cn.caijiajia.loancore.common.resp.TermItem;
import cn.caijiajia.loancore.common.type.LoanTypeEnum;
import cn.caijiajia.tradengine.apply.feignclient.TradengineApplyFeignClient;
import cn.caijiajia.tradengine.lend.common.resp.LendItemResp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;

public class TradeEngineProxyTest {
    @InjectMocks
    private TradeEngineProxy tradeEngineProxy;
    @InjectMocks
    private LendConverter lendConverter;
    @Mock
    private TradengineApplyFeignClient tradengineApplyFeignClient;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        tradeEngineProxy.setLendConverter(lendConverter);
    }

    @Test
    public void testPlan() {
        LendItemResp itemResp = createTestLendItemResp();
        when(tradengineApplyFeignClient.getPlanList(any(), anyString())).thenReturn(itemResp);
        LendPlanInfoBo planInfoBo = new LendPlanInfoBo();
        planInfoBo.setUid("u1");
        StageOrderBO stageOrderBO = tradeEngineProxy.queryLendPlan(planInfoBo);
        assertNotNull(stageOrderBO);
    }

    @Test
    public void testWithSub() {
        LendItemResp itemResp = createTestLendItemResp();
        when(tradengineApplyFeignClient.getPlanList(any(), anyString())).thenReturn(itemResp);
        LendPlanInfoBo planInfoBo = new LendPlanInfoBo();
        planInfoBo.setUid("u1");
        StageOrderBO stageOrderBO = tradeEngineProxy.queryLendPlan(planInfoBo);
        assertNotNull(stageOrderBO);
    }

    @Test
    public void testSub() {
        LendItemResp testLendItemResp = createTestLendItemResp();
        testLendItemResp.setSubLoanList(Arrays.asList(newSubLoanItem()));
        when(tradengineApplyFeignClient.getPlanList(any(), anyString())).thenReturn(testLendItemResp);
        LendPlanInfoBo planInfoBo = new LendPlanInfoBo();
        planInfoBo.setUid("u1");
        StageOrderBO stageOrderBO = tradeEngineProxy.queryLendPlan(planInfoBo);
        assertNotNull(stageOrderBO);
    }

    private static SubLoanItem newSubLoanItem() {
        SubLoanItem item = new SubLoanItem();
        item.setSubAssetId("assetId");
        item.setLoanPrin(1000);
        item.setLoanType(LoanTypeEnum.JOINT_LOAN_SUB);
        item.setSubBillNo("subBillNo");
        item.setSubTermList(Arrays.asList(subTermItem(1)));
        return item;
    }

    public static LendItemResp createTestLendItemResp() {
        LendItemResp resp = new LendItemResp();
        resp.setUid("U123456");
        resp.setBillNo("BILL789012");
        resp.setProductCd("PROD123");
        resp.setBank("BANK_ABC");
        resp.setAssetId("ASSET_001");
        resp.setBusinessType("LOAN");
        resp.setLoanTerm(12);
        resp.setLoanPrin(100000);
        resp.setXfrOutPrin(90000);
        resp.setRepayMethod("AP");
        resp.setWithdrawAmt(100000);
        resp.setWithdrawDate(new Date());
        resp.setApplyTime(new Date());
        resp.setLoanStatus("N");
        resp.setDepositBal(5000);
        resp.setSettleReduceAmount(1000);
        resp.setScheduledAmount(110000);
        resp.setScheduledPrincipal(100000);
        resp.setScheduledInterest(10000);
        resp.setScheduledGuaranteeFee(500);
        resp.setScheduledPen(0);
        resp.setScheduledLateFee(0);
        resp.setScheduledPreFee(200);
        resp.setScheduledCompFee(0);
        resp.setAdjustAmount(0);
        resp.setAdjustPrincipal(0);
        resp.setAdjustInterest(0);
        resp.setAdjustGuaranteeFee(0);
        resp.setAdjustPen(0);
        resp.setAdjustLateFee(0);
        resp.setAdjustPreFee(0);
        resp.setAdjustCompFee(0);
        resp.setCouponAmount(1000);
        resp.setCouponPrincipal(800);
        resp.setCouponInterest(200);
        resp.setCouponGuaranteeFee(0);
        resp.setRebateAmount(500);
        resp.setRebatePrincipal(400);
        resp.setRebateInterest(100);
        resp.setRebateGuaranteeFee(0);
        resp.setRebatePreFee(0);
        resp.setRebatedAmount(500);
        resp.setRebatedPrincipal(400);
        resp.setRebatedInterest(100);
        resp.setRebatedGuaranteeFee(0);
        resp.setRebatedPreFee(0);
        resp.setReturnAmt(0);
        resp.setPaidAmount(95000);
        resp.setPaidPrincipal(90000);
        resp.setPaidInterest(5000);
        resp.setPaidGuaranteeFee(0);
        resp.setPaidPen(0);
        resp.setPaidLateFee(0);
        resp.setPaidPreFee(0);
        resp.setPaidCompFee(0);
        resp.setUnpaidAmount(5000);
        resp.setUnpaidPrincipal(10000);
        resp.setUnpaidInterest(0);
        resp.setUnpaidGuaranteeFee(0);
        resp.setUnpaidPen(0);
        resp.setUnpaidLateFee(0);
        resp.setUnpaidPreFee(0);
        resp.setUnpaidCompFee(0);
        resp.setExceedStatus("M0");
        resp.setCutOverdueStage("STAGE_1");
        resp.setOverdueDays(0);
        resp.setPaidOutDate(null);
        resp.setRiskIntRate(new BigDecimal("6.5"));
        resp.setInterestRate(new BigDecimal("6.0"));
        resp.setPenRate(new BigDecimal("0.05"));
        resp.setSchRefundAmt(0);
        resp.setTotRefundAmt(0);
        resp.setTotCompensateRefund(0);
        resp.setRefund(false);
        resp.setCouponId("COUPON_001");
        resp.setChannel("CHANNEL_WEB");
        resp.setExtOrderType("EXT_LOAN");
        resp.setProcessTagType("PROCESS_TAG");
        resp.setProcessTagTime(new Date());
        resp.setHandleTagType("HANDLE_TAG");
        resp.setHandleTagTime(new Date());
        resp.setHandleSoldTo("SELLER_X");
        resp.setFullRefundInd("N");
        resp.setTotalRefundableAmt(0);
        resp.setRepayRefundableAmt(0);
        resp.setRebateRefundableAmt(0);
        resp.setGuaranteeCompany("Guarantee Co., Ltd.");
        resp.setIsLending("Y");

        // 构造 termList 测试数据（假设 TermItem 有基本字段）
        List<TermItem> termList = Arrays.asList(
                createTestTermItem(1),
                createTestTermItem(2),
                createTestTermItem(3)
        );
        resp.setTermList(termList);

        return resp;
    }

    private static TermItem createTestTermItem(int termNo) {
        TermItem item = new TermItem();

        item.setTermId("TERM_001");
        item.setTermStatus("NORMAL");
        item.setTermNo(termNo);
        item.setStmtNo("STMT_001");
        item.setRepaymentDate(java.sql.Date.valueOf("2023-10-01"));
        item.setGraceDate(java.sql.Date.valueOf("2023-10-08"));
        item.setPaidOutTime(java.sql.Date.valueOf("2023-10-01"));
        item.setPaidOutTime(new Date(System.currentTimeMillis()));
        item.setExceedStatus("M0");
        item.setOverdueDays(0);
        item.setProcessTagType("PROCESS_TAG_A");
        item.setProcessTagTime(java.sql.Date.valueOf("2023-09-25"));
        item.setHandleTagType("HANDLE_TAG_X");
        item.setHandleTagTime(java.sql.Date.valueOf("2023-09-26"));
        item.setHandleSoldTo("SELLER_001");
        item.setReturnDepositBal(100);
        item.setPayFlag("PAID");

        // 原始金额
        item.setOriginalTotalAmount(10000);
        item.setOriginalPrincipal(8000);
        item.setOriginalInterest(1500);
        item.setOriginalGuaranteeFee(300);
        item.setOriginalPen(100);
        item.setOriginalLateFee(100);

        // 应还金额
        item.setScheduledAmount(10000);
        item.setScheduledPrincipal(8000);
        item.setScheduledInterest(1500);
        item.setScheduledGuaranteeFee(300);
        item.setScheduledPen(100);
        item.setScheduledLateFee(100);

        // 优惠相关
        item.setCouponAmount(200);
        item.setCouponPrincipal(150);
        item.setCouponInterest(50);
        item.setCouponGuaranteeFee(0);

        // 调整金额
        item.setAdjustAmount(0);
        item.setAdjustPrincipal(0);
        item.setAdjustInterest(0);
        item.setAdjustGuaranteeFee(0);
        item.setAdjustPen(0);
        item.setAdjustLateFee(0);

        // 返现相关
        item.setRebateAmount(100);
        item.setRebatePrincipal(80);
        item.setRebateInterest(20);
        item.setRebateGuaranteeFee(0);
        item.setRebatePreFee(0);

        item.setRebatedAmount(100);
        item.setRebatedPrincipal(80);
        item.setRebatedInterest(20);
        item.setRebatedGuaranteeFee(0);
        item.setRebatedPreFee(0);

        // 已还/未还
        item.setPaidAmount(9900);
        item.setPaidPrincipal(7900);
        item.setPaidInterest(1500);
        item.setPaidGuaranteeFee(300);
        item.setPaidPen(100);
        item.setPaidLateFee(100);

        item.setUnpaidAmount(100);
        item.setUnpaidPrincipal(100);
        item.setUnpaidInterest(0);
        item.setUnpaidGuaranteeFee(0);
        item.setUnpaidPen(0);
        item.setUnpaidLateFee(0);

        return item;
    }

    private static SubTermItem subTermItem(int termNo) {
        SubTermItem item = new SubTermItem();

        item.setTermId("TERM_001");
        item.setTermStatus("NORMAL");
        item.setTermNo(1);
        item.setRepaymentDate(java.sql.Date.valueOf("2023-10-01"));
        item.setGraceDate(java.sql.Date.valueOf("2023-10-08"));
        item.setPaidOutTime(new Date(System.currentTimeMillis()));

        // 原始金额
        item.setOriginalTotalAmount(1);
        item.setOriginalPrincipal(2);
        item.setOriginalInterest(3);
        item.setOriginalGuaranteeFee(4);
        item.setOriginalPen(5);

        // 应还金额
        item.setScheduledAmount(1);
        item.setScheduledPrincipal(2);
        item.setScheduledInterest(3);
        item.setScheduledGuaranteeFee(4);
        item.setScheduledPen(5);
        item.setScheduledPreFee(6);

        // 优惠相关
        item.setCouponAmount(19);
        item.setCouponPrincipal(29);
        item.setCouponInterest(39);
        item.setCouponGuaranteeFee(49);

        // 调整金额
        item.setAdjustAmount(11);
        item.setAdjustPrincipal(22);
        item.setAdjustInterest(33);
        item.setAdjustGuaranteeFee(44);
        item.setAdjustPen(55);
        item.setAdjustPreFee(66);


        // 已还/未还
        item.setPaidAmount(1);
        item.setPaidPrincipal(2);
        item.setPaidInterest(3);
        item.setPaidGuaranteeFee(4);
        item.setPaidPen(5);
        item.setPaidPreFee(6);

        item.setUnpaidAmount(-1);
        item.setUnpaidPrincipal(-2);
        item.setUnpaidInterest(-3);
        item.setUnpaidGuaranteeFee(-4);
        item.setUnpaidPen(-5);
        item.setUnpaidPreFee(-6);
        return item;
    }

}

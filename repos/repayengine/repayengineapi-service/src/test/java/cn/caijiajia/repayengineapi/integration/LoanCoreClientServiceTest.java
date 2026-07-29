package cn.caijiajia.repayengineapi.integration;

import cn.caijiajia.loancore.common.resp.*;
import cn.caijiajia.loancoreapi.feignclient.xdloancore.DeductClient;
import cn.caijiajia.loancoreapi.feignclient.xdloancore.LoanClient;
import cn.caijiajia.loancoreapi.feignclient.xdloancore.RepayClient;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengineapi.bo.RepayApply;
import cn.caijiajia.repayengineapi.integration.bo.RepayIncomeInfo;
import cn.caijiajia.repayengineapi.integration.bo.RepayTrialReqBo;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;

/**
 * @description: 单测
 * @author: wuqingwu
 * @create: 2024/10/17 11:11
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class LoanCoreClientServiceTest {

    @InjectMocks
    private LoanCoreClientService loanCoreClientService;

    @Mock
    private RepayClient repayClient;
    @Mock
    private LoanClient loanClient;
    @Mock
    private DeductClient deductClient;


    /**
     * 锁单
     */
    @Test
    public void tryRepayPlans(){
        RepayApplyResp repayApplyResp = new RepayApplyResp();
        repayApplyResp.setRespCode("0");

        Mockito.when(repayClient.repayApply(Mockito.any())).thenReturn(repayApplyResp);
        loanCoreClientService.tryRepayPlans(RepayApply.builder().repayWay(RepayWay.MANUAL_REPAY).stagePlanItemList(Lists.newArrayList()).build());

    }

    /**
     * 入账
     */
    @Test
    public void repayIncome(){
        RepayIncomeResp repayApplyResp = new RepayIncomeResp();
        repayApplyResp.setRespCode("0");

        Mockito.when(repayClient.repayIncome(Mockito.any())).thenReturn(repayApplyResp);
        loanCoreClientService.repayIncome(RepayIncomeInfo.builder().deductBillList(Lists.newArrayList()).orderItemList(Lists.newArrayList()).build());

    }

    /**
     * 解锁
     */
    @Test
    public void cancelRepayPlans(){
        RepayClearResp repayApplyResp = new RepayClearResp();
        repayApplyResp.setRespCode("0");

        Mockito.when(repayClient.repayClear(Mockito.any())).thenReturn(repayApplyResp);
        loanCoreClientService.cancelRepayPlans("uid","repayApplyNo");
    }


    /**
     * 试算
     */
    @Test
    public void repayTrial(){
        RepayTrialResp resp = JSON.parseObject("{\"repayAmount\":16945,\"repayTrialLoanList\":[{\"billNo\":\"CH202410121000003\",\"repayAmount\":16945,\"repayCompFee\":0,\"repayGuaranteeFee\":0,\"repayInterest\":416,\"repayLateFee\":0,\"repayPen\":0,\"repayPreFee\":0,\"repayPrincipal\":16529,\"repayTrialTermList\":[{\"repayAmount\":16945,\"repayInterest\":416,\"repayPrincipal\":16529,\"repayScene\":\"OVERDUE_REPAY\",\"repaymentDate\":1661443200000,\"scheduledAmount\":16945,\"scheduledCompFee\":0,\"scheduledGuaranteeFee\":0,\"scheduledInterest\":416,\"scheduledLateFee\":0,\"scheduledPen\":0,\"scheduledPreFee\":0,\"scheduledPrincipal\":16529,\"termId\":\"CH2024101210000030301\",\"termNo\":1}],\"settleReductionAmount\":0,\"uid\":\"006a4f92-4622-42ba-b827-4b11e852a793\"}],\"respCode\":\"0\",\"respDesc\":\"SUCCESS\"}",RepayTrialResp.class);
        Mockito.when(repayClient.repayTrial(Mockito.any())).thenReturn(resp);
        loanCoreClientService.repayTrial(RepayTrialReqBo.builder().stagePlanItemList(Lists.newArrayList()).build());
    }

    /**
     * 查询订单
     */
    @Test
    public void getStageOrderInfo(){
        TnqLoanQueryResp resp = JSON.parseObject("{\"loanCount\":1,\"loanList\":[{\"adjustAmount\":0,\"adjustCompFee\":0,\"adjustGuaranteeFee\":0,\"adjustInterest\":0,\"adjustLateFee\":0,\"adjustPen\":0,\"adjustPreFee\":0,\"adjustPrincipal\":0,\"applyTime\":1728718659000,\"assetId\":\"FZXD_GM\",\"bank\":\"FOCUS_LOAN_V2\",\"bankCardId\":\"fdbfdcdc-aac2-49ac-8937-10b5f2de4d67\",\"billNo\":\"CH202410121000003\",\"channel\":\"SHHB\",\"couponAmount\":0,\"couponGuaranteeFee\":0,\"couponInterest\":0,\"couponPrincipal\":0,\"cutOverdueStage\":\"M0\",\"depositBal\":0,\"exBizOrderId\":\"0124137b-ef30-4e87-887c-6e3f46591b8d\",\"exceedStatus\":\"M0\",\"guaranteeCompany\":\"中禾信\",\"interestRate\":0.09990000,\"isLending\":\"Y\",\"loanPrin\":50000,\"loanStatus\":\"N\",\"loanTerm\":3,\"paidAmount\":0,\"paidCompFee\":0,\"paidGuaranteeFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPen\":0,\"paidPreFee\":0,\"paidPrincipal\":0,\"penRate\":0.00066600,\"productCd\":\"CASH\",\"rebateAmount\":0,\"rebateGuaranteeFee\":0,\"rebateInterest\":0,\"rebatePreFee\":0,\"rebatePrincipal\":0,\"rebateRefundableAmt\":0,\"rebatedAmount\":0,\"rebatedGuaranteeFee\":0,\"rebatedInterest\":0,\"rebatedPreFee\":0,\"rebatedPrincipal\":0,\"refund\":false,\"repayMethod\":\"AI\",\"repayRefundableAmt\":0,\"returnAmt\":0,\"riskIntRate\":0.09990000,\"scheduledAmount\":50835,\"scheduledCompFee\":0,\"scheduledGuaranteeFee\":0,\"scheduledInterest\":835,\"scheduledLateFee\":0,\"scheduledPen\":0,\"scheduledPreFee\":0,\"scheduledPrincipal\":50000,\"termList\":[{\"adjustAmount\":0,\"adjustCompFee\":0,\"adjustGuaranteeFee\":0,\"adjustInterest\":0,\"adjustLateFee\":0,\"adjustPen\":0,\"adjustPreFee\":0,\"adjustPrincipal\":0,\"couponAmount\":0,\"couponGuaranteeFee\":0,\"couponInterest\":0,\"couponPrincipal\":0,\"exceedStatus\":\"M0\",\"graceDate\":1661702400000,\"originalCompFee\":0,\"originalGuaranteeFee\":0,\"originalInterest\":416,\"originalLateFee\":0,\"originalPen\":0,\"originalPreFee\":0,\"originalPrincipal\":16529,\"originalTotalAmount\":16945,\"overdueDays\":0,\"paidAmount\":0,\"paidCompFee\":0,\"paidGuaranteeFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPen\":0,\"paidPreFee\":0,\"paidPrincipal\":0,\"payFlag\":\"N\",\"repaymentDate\":1661443200000,\"returnDepositBal\":0,\"scheduledAmount\":16945,\"scheduledCompFee\":0,\"scheduledGuaranteeFee\":0,\"scheduledInterest\":416,\"scheduledLateFee\":0,\"scheduledPen\":0,\"scheduledPreFee\":0,\"scheduledPrincipal\":16529,\"termId\":\"CH2024101210000030301\",\"termNo\":1,\"termStatus\":\"U\",\"unpaidAmount\":16945,\"unpaidCompFee\":0,\"unpaidGuaranteeFee\":0,\"unpaidInterest\":416,\"unpaidLateFee\":0,\"unpaidPen\":0,\"unpaidPreFee\":0,\"unpaidPrincipal\":16529}],\"totalRefundableAmt\":0,\"uid\":\"006a4f92-4622-42ba-b827-4b11e852a793\",\"unpaidAmount\":50835,\"unpaidCompFee\":0,\"unpaidGuaranteeFee\":0,\"unpaidInterest\":835,\"unpaidLateFee\":0,\"unpaidPen\":0,\"unpaidPreFee\":0,\"unpaidPrincipal\":50000,\"withdrawAmt\":50000,\"withdrawDate\":1658764800000,\"xfrOutPrin\":50000}],\"respCode\":\"0\",\"respDesc\":\"SUCCESS\"}",TnqLoanQueryResp.class);
        Mockito.when(loanClient.lentLoanQuery(Mockito.any())).thenReturn(resp);
        loanCoreClientService.getStageOrderInfo("uid", Maps.newHashMap(),null);
    }

    /**
     * 查询入账明细
     */
    @Test
    public void getIncomeDetail(){
        RepayIncomeQueryResp resp = JSON.parseObject("{\"respCode\":\"0\",\"respDesc\":\"SUCCESS\"}",RepayIncomeQueryResp.class);
        Map<String, List<RepayIncomeLoanDetail>> map =  Maps.newHashMap();
        map.put("deductBillNo",Lists.newArrayList());
        resp.setRepayIncomeLoanMap(map);
        Mockito.when(repayClient.repayIncomeQuery(Mockito.any())).thenReturn(resp);
        loanCoreClientService.getIncomeDetail("uid", "repayApplyNo");
    }

    /**
     * 查询订单
     */
    @Test
    public void deductIncome(){
        DeductResp resp = JSON.parseObject("{\"respCode\":\"0\",\"respDesc\":\"SUCCESS\"}",DeductResp.class);
        Mockito.when(deductClient.deductIncome(Mockito.any())).thenReturn(resp);
        loanCoreClientService.deductIncome("uid",Lists.newArrayList());
    }
}

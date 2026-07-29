package cn.caijiajia.loancore.component.service.query;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.req.TnqLoanQueryReq;
import cn.caijiajia.loancore.common.resp.LoanItem;
import cn.caijiajia.loancore.common.resp.TermItem;
import cn.caijiajia.loancore.common.resp.TnqLoanQueryResp;
import cn.caijiajia.loancore.common.resp.UserCancellationCheckResp;
import cn.caijiajia.loancore.component.service.TnqQueryService;
import cn.caijiajia.loancore.repository.dto.LoanQueryDTO;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.math.BigDecimal;

/**
 * TnqQueryServiceTest
 * @author wangzhicheng
 **/
public class TnqQueryServiceTest extends BaseTestWithoutSpring {

    @InjectMocks
    private TnqQueryService tnqQueryService;

    @Mock
    private LoanQueryService loanQueryService;

    @Test
    public void tnqLentLoanQueryTest(){
        TnqLoanQueryReq loanQueryReq = readFile("/loanQuery/loan_query_req.json", TnqLoanQueryReq.class);
        LoanQueryDTO loanQueryDTO = readFile("/loanQuery/loan_query_dto.json", LoanQueryDTO.class);
        Mockito.when(loanQueryService.findLentLoanInfo(Mockito.anyString(), Mockito.anyList(), Mockito.anyList(), Mockito.any())).thenReturn(loanQueryDTO);
        TnqLoanQueryResp tnqLoanQueryResp = tnqQueryService.tnqLentLoanQuery(loanQueryReq);
        // 验证返回结果
        Assert.assertNotNull(tnqLoanQueryResp);
        Assert.assertEquals(Long.valueOf(1), Long.valueOf(tnqLoanQueryResp.getLoanCount()));
        LoanItem loanItem = tnqLoanQueryResp.getLoanList().get(0);

        // 验证借据数据
        Assert.assertEquals("FGO202507031000012", loanItem.getBillNo());
        Assert.assertEquals("4855ed38-fa74-40f7-87f0-9b74ea8494fe", loanItem.getUid());
        Assert.assertEquals("dde729b0-a74c-45f6-9751-77132ff50e76", loanItem.getExBizOrderId());
        Assert.assertEquals("API_CREDIT_GUARANTEE", loanItem.getProductCd());
        Assert.assertEquals("JSBANK", loanItem.getBank());
        Assert.assertEquals("ZHX_JSBANK_ANTLM", loanItem.getAssetId());
        Assert.assertEquals("API_CREDIT_GUARANTEE", loanItem.getBusinessType());
        Assert.assertEquals("SHKJ", loanItem.getCollaborativeEntity());
        Assert.assertEquals(Integer.valueOf(3), loanItem.getLoanTerm());
        Assert.assertEquals(Integer.valueOf(60000), loanItem.getLoanPrin());
        Assert.assertEquals("AI", loanItem.getRepayMethod());
        Assert.assertEquals(1751472000000L, loanItem.getWithdrawDate().getTime());
        Assert.assertEquals("O", loanItem.getLoanStatus());

        // 验证订单应还金额
        Assert.assertEquals(Integer.valueOf(62574), loanItem.getScheduledAmount());
        Assert.assertEquals(Integer.valueOf(60000), loanItem.getScheduledPrincipal());
        Assert.assertEquals(Integer.valueOf(2574), loanItem.getScheduledInterest());
        Assert.assertEquals(Integer.valueOf(0), loanItem.getScheduledGuaranteeFee());
        Assert.assertEquals(Integer.valueOf(0), loanItem.getScheduledPen());
        Assert.assertEquals(Integer.valueOf(0), loanItem.getScheduledLateFee());
        Assert.assertEquals(Integer.valueOf(0), loanItem.getScheduledPreFee());

        // 验证订单返现金额
        Assert.assertEquals(Integer.valueOf(1000), loanItem.getRebateAmount());
        Assert.assertEquals(Integer.valueOf(100), loanItem.getRebatedAmount());

        Assert.assertEquals("M1", loanItem.getExceedStatus());
        Assert.assertEquals("M1", loanItem.getCutOverdueStage());
        Assert.assertEquals(Integer.valueOf(20), loanItem.getOverdueDays());
        Assert.assertEquals("N", loanItem.getJointLoan());
        Assert.assertEquals("RD_JSYH", loanItem.getChannel());
        Assert.assertEquals(new BigDecimal("0.23976"), loanItem.getInterestRate());
        Assert.assertEquals(new BigDecimal("0.000666"), loanItem.getPenRate());

        // 验证还款计划列表
        Assert.assertNotNull(loanItem.getTermList());
        Assert.assertEquals(3, loanItem.getTermList().size());

        // 验证第一条还款计划数据
        TermItem firstTerm = loanItem.getTermList().get(0);
        Assert.assertEquals(Integer.valueOf(1), firstTerm.getTermNo());
        Assert.assertEquals("S", firstTerm.getTermStatus());
        Assert.assertEquals(Integer.valueOf(19605), firstTerm.getOriginalPrincipal());
        Assert.assertEquals(Integer.valueOf(1359), firstTerm.getOriginalInterest());
        Assert.assertEquals(Integer.valueOf(20), firstTerm.getOverdueDays());
    }

    @Test
    public void loanSummaryForCancellationTest(){
        LoanQueryDTO loanQueryDTO = readFile("/loanQuery/loan_query_dto.json", LoanQueryDTO.class);
        Mockito.when(loanQueryService.findLentLoanInfo("4855ed38-fa74-40f7-87f0-9b74ea8494fe", null, null,  null)).thenReturn(loanQueryDTO);
        UserCancellationCheckResp loanSummary = tnqQueryService.loanSummaryForCancellation("4855ed38-fa74-40f7-87f0-9b74ea8494fe");
        Assert.assertNotNull(loanSummary);
        // 在贷订单明细校验
        Assert.assertEquals(1L, loanSummary.getActiveLoanDetails().size());
        UserCancellationCheckResp.ActiveLoanDetail activeLoanDetail = loanSummary.getActiveLoanDetails().get(0);
        Assert.assertEquals("FGO202507031000012", activeLoanDetail.getOrderNo());
        Assert.assertEquals("ZHX_JSBANK_ANTLM", activeLoanDetail.getAssetId());
        Assert.assertEquals(41610, activeLoanDetail.getUnpaidAmount());

        // 返现订单明细校验
        Assert.assertEquals(1L, loanSummary.getRebateOrders().size());
        UserCancellationCheckResp.RebateOrder rebateOrder = loanSummary.getRebateOrders().get(0);
        Assert.assertEquals("FGO202507031000012", rebateOrder.getOrderNo());
        Assert.assertEquals(900, rebateOrder.getLeftRebateAmt());
    }
}

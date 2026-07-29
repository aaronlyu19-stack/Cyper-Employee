package cn.caijiajia.zhx.loanquery;

import cn.caijiajia.DataFileUtil;
import cn.caijiajia.loancore.common.req.TnqLoanQueryReq;
import cn.caijiajia.loancore.common.resp.LoanItem;
import cn.caijiajia.loancore.common.resp.TermItem;
import cn.caijiajia.loancore.common.resp.TnqLoanQueryResp;
import cn.caijiajia.loancore.common.resp.UserCancellationCheckResp;
import cn.caijiajia.loancore.component.service.TnqQueryService;
import cn.caijiajia.loancore.dal.dao.ILoanDao;
import cn.caijiajia.loancore.dal.dao.ITermDao;
import cn.caijiajia.loancore.dal.dao.ITermExtDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.domain.TermExtDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.zhx.ZhxBaseTest;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;

/**
 * 借据查询单测接口
 * 1.放款成功借据查询
 * 2.用户注销贷款摘要查询
 *
 * @author wangzhicheng
 **/
public class TnqQueryTest extends ZhxBaseTest {

    @Autowired
    private TnqQueryService tnqQueryService;

    @Autowired
    private DaoFactory daoFactory;

    @Override
    protected void mock() {

    }

    @Test
    public void tnqLentQueryTest(){
        // 初始化数据
        TnqLoanQueryReq req = initAndMock();
        // 借据查询
        TnqLoanQueryResp tnqLoanQueryResp = tnqQueryService.tnqLentLoanQuery(req);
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
        Assert.assertEquals(new BigDecimal("0.23976000"), loanItem.getInterestRate());
        Assert.assertEquals(new BigDecimal("0.00066600"), loanItem.getPenRate());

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
        // 初始化数据
        TnqLoanQueryReq req = initAndMock();
        UserCancellationCheckResp loanSummary = tnqQueryService.loanSummaryForCancellation(req.getUid());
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

    private TnqLoanQueryReq initAndMock(){
        TnqLoanQueryReq req = DataFileUtil.readFile("loanQuery/loan_query_req.json", TnqLoanQueryReq.class);
        this.cleanLoanData(req.getUid());
        LoanDO loanDO = DataFileUtil.readFile("loanQuery/cls_loan.json", LoanDO.class);
        daoFactory.getDao(ILoanDao.class).save(loanDO);
        List<TermDO> termDOS = DataFileUtil.readFileList("loanQuery/cls_term.json", TermDO.class);
        daoFactory.getDao(ITermDao.class).saveAll(termDOS);
        List<TermExtDO> termExtDOs = DataFileUtil.readFileList("loanQuery/cls_term_ext.json", TermExtDO.class);
        daoFactory.getDao(ITermExtDao.class).save(termExtDOs.get(0));
        return req;
    }

}

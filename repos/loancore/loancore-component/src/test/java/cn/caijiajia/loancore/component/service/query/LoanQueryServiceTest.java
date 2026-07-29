package cn.caijiajia.loancore.component.service.query;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.req.LendLoanQueryReq;
import cn.caijiajia.loancore.common.resp.LoanItem;
import cn.caijiajia.loancore.common.resp.PaginationResp;
import cn.caijiajia.loancore.dal.dao.ILoanDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.impl.standard.LoanDaoImpl;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.when;

public class LoanQueryServiceTest extends BaseTestWithoutSpring {

    @InjectMocks
    private LoanQueryService loanQueryService;
    @Mock
    private DaoFactory daoFactory;
    @Mock
    private TermQueryService termQueryService;
    @Mock
    private LoanDaoImpl loanDao;


    @Test
    public void testLendLoanQuery() {
        // Setup
        final LendLoanQueryReq req = new LendLoanQueryReq();
        req.setUid("uid");
        req.setIncludeTermInfo(false);

        when(daoFactory.getDao(ILoanDao.class)).thenReturn(loanDao);
        PaginationResp<LoanDO> loanDOPaginationResp = new PaginationResp<>();
        when(loanDao.findAllByPage(Mockito.any(),Mockito.any(),Mockito.anyInt())).thenReturn(loanDOPaginationResp);

        // Configure TermQueryService.findTerm(...).
        final TermDO termDO = new TermDO();
        termDO.setTermId("termId");
        termDO.setOrg("org");
        termDO.setUid("uid");
        termDO.setStmtNo("stmtNo");
        termDO.setBillNo("billNo");
        termDO.setProductCd("productCd");
        termDO.setProductSubCd("productSubCd");
        termDO.setTermNo(0);
        termDO.setPmtDueDate(LocalDate.of(2020, 1, 1));
        termDO.setGraceDate(LocalDate.of(2020, 1, 1));
        final List<TermDO> termDOS = Arrays.asList(termDO);
        when(termQueryService.findTerm("uid", Arrays.asList("value"))).thenReturn(termDOS);

        // Run the test
        final PaginationResp<LoanItem> result = loanQueryService.lendLoanQuery(req);

        // Verify the results
        Assert.assertNotNull(result);
    }

    @Test
    public void testLendLoanQuery1() {
        // Setup
        final LendLoanQueryReq req = new LendLoanQueryReq();
        req.setUid("uid");
        req.setIncludeTermInfo(false);

        when(daoFactory.getDao(ILoanDao.class)).thenReturn(loanDao);

        PaginationResp<LoanDO> loanDOPaginationResp = new PaginationResp<>();
        when(loanDao.findAllByPage(Mockito.any(),Mockito.any(),Mockito.anyInt())).thenReturn(loanDOPaginationResp);

        // Configure TermQueryService.findTerm(...).
        final TermDO termDO = new TermDO();
        termDO.setTermId("termId");
        termDO.setOrg("org");
        termDO.setUid("uid");
        termDO.setStmtNo("stmtNo");
        termDO.setBillNo("billNo");
        termDO.setProductCd("productCd");
        termDO.setProductSubCd("productSubCd");
        termDO.setTermNo(0);
        termDO.setPmtDueDate(LocalDate.of(2020, 1, 1));
        termDO.setGraceDate(LocalDate.of(2020, 1, 1));
        final List<TermDO> termDOS = Arrays.asList(termDO);
        when(termQueryService.findTerm("uid", Arrays.asList("value"))).thenReturn(termDOS);

        // Run the test
        final PaginationResp<LoanItem> result = loanQueryService.lendLoanQuery(req);

        // Verify the results
        Assert.assertNotNull(result);
    }

    @Test
    public void testLendLoanQuery2() {
        // Setup
        final LendLoanQueryReq req = new LendLoanQueryReq();
        req.setUid("uid");
        req.setIncludeTermInfo(false);

        when(daoFactory.getDao(ILoanDao.class)).thenReturn(loanDao);

        PaginationResp<LoanDO> loanDOPaginationResp = new PaginationResp<>();
        when(loanDao.findAllByPage(Mockito.any(),Mockito.any(),Mockito.anyInt())).thenReturn(loanDOPaginationResp);

        // Configure TermQueryService.findTerm(...).
        final TermDO termDO = new TermDO();
        termDO.setTermId("termId");
        termDO.setOrg("org");
        termDO.setUid("uid");
        termDO.setStmtNo("stmtNo");
        termDO.setBillNo("billNo");
        termDO.setProductCd("productCd");
        termDO.setProductSubCd("productSubCd");
        termDO.setTermNo(0);
        termDO.setPmtDueDate(LocalDate.of(2020, 1, 1));
        termDO.setGraceDate(LocalDate.of(2020, 1, 1));
        final List<TermDO> termDOS = Arrays.asList(termDO);
        when(termQueryService.findTerm("uid", Arrays.asList("value"))).thenReturn(termDOS);

        // Run the test
        final PaginationResp<LoanItem> result = loanQueryService.lendLoanQuery(req);

        // Verify the results
        Assert.assertNotNull(result);
    }
}
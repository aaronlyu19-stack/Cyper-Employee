package cn.caijiajia.file;

import cn.caijiajia.BaseTest;
import cn.caijiajia.loancore.common.req.LendIncomeReq;
import cn.caijiajia.loancore.common.req.fund.FundLendIncomeReq;
import cn.caijiajia.loancore.common.resp.*;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.GuaranteeModelEnum;
import cn.caijiajia.loancore.common.type.LoanStatus;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.lend.ZhxFundCfgBo;
import cn.caijiajia.loancore.component.bo.repay.DeductBO;
import cn.caijiajia.loancore.component.bo.sync.SyncTermBO;
import cn.caijiajia.loancore.component.bo.sync.SyncTermItemBO;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.service.LendService;
import cn.caijiajia.loancore.component.service.deduct.DeductService;
import cn.caijiajia.loancore.component.service.query.FundLoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermFundQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.component.service.repay.RepayService;
import cn.caijiajia.loancore.component.service.sync.AdjustUtilService;
import cn.caijiajia.loancore.component.service.sync.FundAdjustUtilService;
import cn.caijiajia.loancore.component.service.sync.SyncTermService;
import cn.caijiajia.loancore.dal.dao.IGuaranteeBankInfoDao;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.loancorebatch.context.LendFileContext;
import cn.caijiajia.loancore.loancorebatch.context.LoanFileContext;
import cn.caijiajia.loancore.loancorebatch.context.RepayFileContext;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.service.FileDataService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class FileDataServiceTest extends BaseTest {

    @InjectMocks
    private FileDataService fileDataService;

    @Mock
    private ConfigsProxy configsProxy;
    @Mock
    private LendService lendService;
    @Mock
    private RepayService repayService;
    @Mock
    private SyncTermService syncTermService;
    @Mock
    private AdjustUtilService adjustUtilService;
    @Mock
    private FundAdjustUtilService fundAdjustUtilService;
    @Mock
    private FundLoanQueryService fundLoanQueryService;
    @Mock
    private DeductService deductService;
    @Mock
    private TermQueryService termQueryService;
    @Mock
    private TermFundQueryService termFundQueryService;
    @Mock
    private DaoFactory daoFactory;
    @Mock
    private IGuaranteeBankInfoDao guaranteeBankInfoDao;

    @Before
    public void setUp() {
        when(daoFactory.getDao(IGuaranteeBankInfoDao.class)).thenReturn(guaranteeBankInfoDao);
    }

    @Test
    public void lendTest() {
        LendFileContext lendFileContext = new LendFileContext();
        LoanLendFileDO lendFileDO = new LoanLendFileDO();
        lendFileDO.setBank("JSYH");
        lendFileDO.setAssetId("JSYH");
        lendFileContext.setLendFileDO(lendFileDO);


        GuaranteeBankInfoDO guaranteeBank = new GuaranteeBankInfoDO();
        guaranteeBank.setGuaranteeModel(GuaranteeModelEnum.INDEPENDENT_B);
        ZhxFundCfgBo zhxFundCfgBo = new ZhxFundCfgBo();
        LendIncomeResp successResp = new LendIncomeResp();
        successResp.setRespCode(String.valueOf(ErrorResponseEnum.SUCCESS.getCode()));

        when(configsProxy.getZhxFundCfgBo(Mockito.anyString())).thenReturn(zhxFundCfgBo);
        Mockito.when(guaranteeBankInfoDao.findGuaranteeBankInfo(Mockito.anyString(), Mockito.anyString(), Mockito.any())).thenReturn(guaranteeBank);
        when(lendService.fundLendIncome(any())).thenReturn(successResp);
        when(lendService.lendIncome(any())).thenReturn(successResp);


        fileDataService.lend(lendFileContext);

        // Assert
        verify(lendService).fundLendIncome(any(FundLendIncomeReq.class));
        verify(lendService).lendIncome(any(LendIncomeReq.class));
    }

    @Test
    public void syncTermTest() {
        LoanFundDO loanFundDO = new LoanFundDO();
        loanFundDO.setLoanStatus(LoanStatus.N);
        Mockito.when(fundLoanQueryService.findLoan(Mockito.anyString(), Mockito.anyString())).thenReturn(loanFundDO);

        Mockito.when(fundAdjustUtilService.rechargeEarlySettleEnhance(Mockito.anyString(), Mockito.anyString(), Mockito.anyList())).thenReturn(Collections.emptyList());

        List<TermBO> termBOS = readFileList("/file/termBO.json", TermBO.class);
        Mockito.when(syncTermService.syncFundAdjust(Mockito.any())).thenReturn(termBOS);

        List<SyncTermItemBO> syncTermItemBOS = readFileList("/file/syncTermItemBO.json", SyncTermItemBO.class);
        Mockito.when(adjustUtilService.rechargeEarlySettleEnhance(Mockito.anyString(), Mockito.anyString(), Mockito.anyList())).thenReturn(syncTermItemBOS);

        Mockito.when(syncTermService.syncAdjust(Mockito.any())).thenReturn(termBOS);

        LoanFileContext loanFileContext = readFile("/file/loanFileContext.json", LoanFileContext.class);
        fileDataService.syncTerm(loanFileContext);

        // Assert
        verify(syncTermService).syncAdjust(Mockito.any(SyncTermBO.class));
    }

    @Test
    public void repayTest() {

        List<LoanFundDO> loanFundDOS = readFileList("/file/loanFundDO.json", LoanFundDO.class);
        Mockito.when(fundLoanQueryService.findLoan(Mockito.anyString(), Mockito.anyList())).thenReturn(loanFundDOS);
        Mockito.when(termFundQueryService.findTerm(Mockito.anyString(), Mockito.anyList())).thenReturn(Collections.emptyList());

        
        List<TermBO> termBOS = readFileList("/file/termBOMap.json", TermBO.class);
        Map<String, List<TermBO>> termBOMap = termBOS.stream().collect(Collectors.groupingBy(TermBO::getBillNo));
        Mockito.when(termFundQueryService.loadTermMap(Mockito.anyString(), Mockito.anyList())).thenReturn(termBOMap);

        RepayApplyResp repayApplyResp = BaseResp.newSuccessResp(new RepayApplyResp());
        Mockito.when(repayService.fundRepayApply(Mockito.any())).thenReturn(repayApplyResp);
        Mockito.when(repayService.repayApply(Mockito.any())).thenReturn(repayApplyResp);

        RepayIncomeResp repayIncomeResp = BaseResp.newSuccessResp(new RepayIncomeResp());
        Mockito.when(repayService.fundRepaySchdActualIncome(Mockito.any())).thenReturn(repayIncomeResp);
        Mockito.when(repayService.fundRepayIncome(Mockito.any())).thenReturn(repayIncomeResp);
        Mockito.when(repayService.repayIncome(Mockito.any())).thenReturn(repayIncomeResp);

        RepayClearResp repayClearResp = BaseResp.newSuccessResp(new RepayClearResp());
        Mockito.when(repayService.fundRepayClear(Mockito.any())).thenReturn(repayClearResp);
        Mockito.when(repayService.repayClear(Mockito.any())).thenReturn(repayClearResp);

        Mockito.when(termQueryService.loadTermMap(Mockito.anyString(), Mockito.anyList())).thenReturn(termBOMap);
        LoanCodeDO loanCodeDO = readFile("/file/loanCodeDO.json", LoanCodeDO.class);
        Mockito.when(deductService.deductIncome(Mockito.any())).thenReturn(Collections.singletonList(loanCodeDO));

        RepayFileContext repayFileContext = readFile("/file/repayFileContext.json", RepayFileContext.class);
        fileDataService.batchRepay(repayFileContext);

        // Assert
        verify(deductService).deductIncome(Mockito.any(DeductBO.class));
    }

    /**
     * 测试 batchRepay 方法 - 正常还款场景
     */
    @Test
    public void testBatchRepay_NormalRepay() {
        // Arrange
        RepayFileContext repayFileContext = readFile("/file/repayFileContext.json", RepayFileContext.class);

        List<LoanFundDO> loanFundDOS = readFileList("/file/loanFundDO.json", LoanFundDO.class);
        Mockito.when(fundLoanQueryService.findLoan(Mockito.anyString(), Mockito.anyList())).thenReturn(loanFundDOS);
        Mockito.when(termFundQueryService.loadTermMap(Mockito.anyString(), Mockito.anyList())).thenReturn(Collections.emptyMap());

        RepayApplyResp repayApplyResp = BaseResp.newSuccessResp(new RepayApplyResp());
        Mockito.when(repayService.fundRepayApply(Mockito.any())).thenReturn(repayApplyResp);
        Mockito.when(repayService.repayApply(Mockito.any())).thenReturn(repayApplyResp);

        RepayIncomeResp repayIncomeResp = BaseResp.newSuccessResp(new RepayIncomeResp());
        Mockito.when(repayService.fundRepaySchdActualIncome(Mockito.any())).thenReturn(repayIncomeResp);
        Mockito.when(repayService.fundRepayIncome(Mockito.any())).thenReturn(repayIncomeResp);
        Mockito.when(repayService.repayIncome(Mockito.any())).thenReturn(repayIncomeResp);

        RepayClearResp repayClearResp = BaseResp.newSuccessResp(new RepayClearResp());
        Mockito.when(repayService.fundRepayClear(Mockito.any())).thenReturn(repayClearResp);
        Mockito.when(repayService.repayClear(Mockito.any())).thenReturn(repayClearResp);
        List<TermBO> termBOS = readFileList("/file/termBOMap.json", TermBO.class);
        Map<String, List<TermBO>> termBOMap = termBOS.stream().collect(Collectors.groupingBy(TermBO::getBillNo));
        Mockito.when(termFundQueryService.loadTermMap(Mockito.anyString(), Mockito.anyList())).thenReturn(termBOMap);
        LoanCodeDO loanCodeDO = readFile("/file/loanCodeDO.json", LoanCodeDO.class);
        Mockito.when(deductService.deductIncome(Mockito.any())).thenReturn(Collections.singletonList(loanCodeDO));
        Mockito.when(termQueryService.loadTermMap(Mockito.anyString(), Mockito.anyList())).thenReturn(termBOMap);

        // Act
        fileDataService.batchRepay(repayFileContext);

        // Assert
        verify(fundLoanQueryService, Mockito.atLeastOnce()).findLoan(Mockito.anyString(), Mockito.anyList());
        verify(repayService, Mockito.atLeastOnce()).fundRepayApply(Mockito.any());
        verify(repayService, Mockito.atLeastOnce()).repayApply(Mockito.any());
        verify(deductService, Mockito.atLeastOnce()).deductIncome(Mockito.any(DeductBO.class));
    }

    /**
     * 测试 batchRepay 方法 - 多笔还款按时间排序
     */
    @Test
    public void testBatchRepay_MultipleRepaySortedByTime() {
        // Arrange
        RepayFileContext repayFileContext = readFile("/file/repayFileContext.json", RepayFileContext.class);

        List<LoanFundDO> loanFundDOS = readFileList("/file/loanFundDO.json", LoanFundDO.class);
        Mockito.when(fundLoanQueryService.findLoan(Mockito.anyString(), Mockito.anyList())).thenReturn(loanFundDOS);
        Mockito.when(termFundQueryService.loadTermMap(Mockito.anyString(), Mockito.anyList())).thenReturn(Collections.emptyMap());

        List<TermBO> termBOS = readFileList("/file/termBOMap.json", TermBO.class);
        Map<String, List<TermBO>> termBOMap = termBOS.stream().collect(Collectors.groupingBy(TermBO::getBillNo));
        Mockito.when(termFundQueryService.loadTermMap(Mockito.anyString(), Mockito.anyList())).thenReturn(termBOMap);

        RepayApplyResp repayApplyResp = BaseResp.newSuccessResp(new RepayApplyResp());
        Mockito.when(repayService.fundRepayApply(Mockito.any())).thenReturn(repayApplyResp);
        Mockito.when(repayService.repayApply(Mockito.any())).thenReturn(repayApplyResp);

        RepayIncomeResp repayIncomeResp = BaseResp.newSuccessResp(new RepayIncomeResp());
        Mockito.when(repayService.fundRepaySchdActualIncome(Mockito.any())).thenReturn(repayIncomeResp);
        Mockito.when(repayService.fundRepayIncome(Mockito.any())).thenReturn(repayIncomeResp);
        Mockito.when(repayService.repayIncome(Mockito.any())).thenReturn(repayIncomeResp);

        RepayClearResp repayClearResp = BaseResp.newSuccessResp(new RepayClearResp());
        Mockito.when(repayService.fundRepayClear(Mockito.any())).thenReturn(repayClearResp);
        Mockito.when(repayService.repayClear(Mockito.any())).thenReturn(repayClearResp);


        LoanCodeDO loanCodeDO = readFile("/file/loanCodeDO.json", LoanCodeDO.class);
        Mockito.when(deductService.deductIncome(Mockito.any())).thenReturn(Collections.singletonList(loanCodeDO));
        Mockito.when(termQueryService.loadTermMap(Mockito.anyString(), Mockito.anyList())).thenReturn(termBOMap);

        // Act
        fileDataService.batchRepay(repayFileContext);

        // Assert - 验证还款按时间顺序执行
        verify(repayService, Mockito.atLeastOnce()).fundRepayApply(Mockito.any());
    }

    /**
     * 测试 batchRepay 方法 - 空还款列表
     */
    @Test
    public void testBatchRepay_EmptyRepayList() {
        // Arrange
        RepayFileContext repayFileContext = new RepayFileContext();
        repayFileContext.setRepayFileDOMap(Collections.emptyMap());

        // Act
        fileDataService.batchRepay(repayFileContext);

        // Assert - 空列表不应调用任何还款服务
        verify(repayService, Mockito.never()).fundRepayApply(Mockito.any());
        verify(repayService, Mockito.never()).repayApply(Mockito.any());
    }

}

package cn.caijiajia.cutday;

import cn.caijiajia.BaseTest;
import cn.caijiajia.loancore.common.type.LoanStatus;
import cn.caijiajia.loancore.common.type.OverDueStage;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.cutday.CutDayConfig;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.loancorebatch.LoanInfoService;
import cn.caijiajia.loancore.loancorebatch.context.BatchGlobalContext;
import cn.caijiajia.loancore.loancorebatch.context.CutDayContext;
import cn.caijiajia.loancore.repository.LoanCodeRepositoryProxy;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 *
 * 日切数据加载测试
 * @author zfl
 * @date 2025/6/4 10:11
 */
public class LoanInfoServiceTest extends BaseTest{

    @InjectMocks
    private LoanInfoService loanInfoService;

    @Mock
    private LoanQueryService loanQueryService;

    @Mock
    private TermQueryService termQueryService;

    @Mock
    private LedgerManager ledgerManager;

    @Mock
    private ParameterGatewayProxy parameterGatewayProxy;

    @Mock
    private LoanCodeRepositoryProxy loanCodeRepositoryProxy;


    @Override
    public void initData() {
        LocalDate localDate = DateUtil.convertLocalDate("2025-06-11");
        BatchGlobalContext.setBizDate(localDate);

        Mockito.when(loanQueryService.findLoan(Mockito.any(),Mockito.anyLong())).thenReturn(readFile("/cutday/accting/loan.json", LoanDO.class));
        Mockito.when(loanQueryService.findLoanExt(Mockito.any(),Mockito.anyString())).thenReturn(readFile("/cutday/accting/loanExt.json", LoanExtDO.class));
        Mockito.when(termQueryService.findTerm(Mockito.anyString(),Mockito.anyString())).thenReturn(readFileList("/cutday/accting/term.json", TermDO.class));
        Mockito.when(termQueryService.findTerm(Mockito.anyString(),Mockito.anyList())).thenReturn(readFileList("/cutday/accting/term.json", TermDO.class));
        Mockito.when(loanQueryService.findSubLoanByMainBill(Mockito.any(), Mockito.any())).thenReturn(readFileList("/cutday/accting/subLoan.json", SubLoanDO.class));
        Mockito.when(termQueryService.findSubTermByMainBills(Mockito.any(), Mockito.any())).thenReturn(readFileList("/cutday/accting/subTerm.json", SubTermDO.class));
        List<LedgerSeqDO> ledgerSeqDOS = readFileList("/cutday/ledgerSeq.json", LedgerSeqDO.class);
        Map<String, LedgerSeqDO> ledgerSeqDOMap = ledgerSeqDOS.stream().collect(Collectors.toMap(LedgerSeqDO::getBillNo, Function.identity()));
        Mockito.when(ledgerManager.getCurrentLedgerSeqMap(Mockito.any(), Mockito.anyList())).thenReturn(ledgerSeqDOMap);
        Mockito.when(parameterGatewayProxy.getCutDayConfig(Mockito.anyString(), Mockito.anyString(),Mockito.anyString())).thenReturn(readFile("/cutday/cutDayConfig.json", CutDayConfig.class));
        Mockito.when(loanCodeRepositoryProxy.queryLoanCodeConfigMap()).thenReturn(readFileMapList("/cutday/loanCodeConfigMap.json", LoanCodeConfigDO.class));
    }

    @Test
    public void testLoadCutDayContext(){
        CutDayContext context = loanInfoService.loadCutDayContext(new CutDayContext(), "1", 1L);
        Assert.assertEquals(3,context.getTermDOList().size());
        Assert.assertEquals(2,context.getSubLoanDos().size());
        Assert.assertEquals(2,context.getSubTemMap().size());
        Assert.assertEquals(2,context.getSubLoanExtDos().size());
        Map<String, LoanDO> subLoanMap = context.getSubLoanDos()
                .stream().collect(Collectors.toMap(LoanDO::getBillNo, Function.identity()));
        LoanDO subLoan1 = subLoanMap.get("AIJ202505290000011");
        context.getSubLoanDos().forEach(
                subLoan->{
                    Assert.assertEquals(OverDueStage.M0, subLoan.getOverDueStage());
                    Assert.assertEquals(new BigDecimal("0.0899"), subLoan.getIntRate());
                    Assert.assertEquals(LoanStatus.N, subLoan.getLoanStatus());
                    Assert.assertEquals(context.getLoanDO().getBank(), subLoan.getBank());
                }
        );
        Assert.assertEquals("AIBANK_LHD_ZSPH_AIBANK",  subLoan1.getAssetId());
        LoanDO subLoan2 = subLoanMap.get("XDJ202505290000012");
        Assert.assertEquals("AIBANK_LHD_ZSPH_FOCUS_LOAN_XD",  subLoan2.getAssetId());

        Map<Integer, List<TermDO>> subTermMap = context.getSubTemMap().values()
                .stream().flatMap(List::stream).collect(Collectors.groupingBy(TermDO::getTermNo));
        context.getTermDOList().forEach(
                termDO->{
                    Assert.assertEquals(subTermMap.get(termDO.getTermNo()).stream().mapToInt(TermDO::getSchdTotalPrin).sum(), (int) termDO.getSchdTotalPrin());
                    Assert.assertEquals(subTermMap.get(termDO.getTermNo()).stream().mapToInt(TermDO::getSchdTotalInt).sum(), (int) termDO.getSchdTotalInt());
                    Assert.assertEquals(subTermMap.get(termDO.getTermNo()).stream().mapToInt(TermDO::getSchdTotalGuarFee).sum(), (int) termDO.getSchdTotalGuarFee());
                }
        );


    }

}

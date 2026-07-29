package cn.caijiajia.xd.lend;

import cn.caijiajia.ConfigMockUtil;
import cn.caijiajia.DataFileUtil;
import cn.caijiajia.LoanCheckData;
import cn.caijiajia.LoanCodeCheck;
import cn.caijiajia.loancore.common.req.LendIncomeReq;
import cn.caijiajia.loancore.common.resp.LendIncomeResp;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.common.type.TermStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.processor.account.AccountConfigProcessor;
import cn.caijiajia.loancore.component.processor.lend.LendConfigProcessor;
import cn.caijiajia.loancore.component.service.LendService;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.xd.XdBaseTest;
import cn.caijiajia.xd.XdDaoTestExtService;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * 放款入账单测
 *
 * @author wangzhicheng
 **/

public class XdLendIncomeTest extends XdBaseTest {
    @Autowired
    private LendService lendService;
    @Autowired
    private LoanQueryService loanQueryService;
    @Autowired
    private TermQueryService termQueryService;
    @MockBean
    private ParameterGatewayProxy parameterGatewayProxy;
    @Autowired
    private LendConfigProcessor lendConfigProcessor;
    @Autowired
    private AccountConfigProcessor accountConfigProcessor;
    private static final LendConfig LEND_CONFIG = ConfigMockUtil.buildLendConfig();
    @Autowired
    private XdDaoTestExtService daoTestExtService;
    public static final String MONTH_END_ASSET = "bank_month_end";

    @Override
    protected void mock() {
        Mockito.when(parameterGatewayProxy.getAccountConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildAccountConfig(Indicator.N));
        Mockito.when(parameterGatewayProxy.getLendConfig(Mockito.any())).thenAnswer(it ->{
            LoanBO loanBO = it.getArgument(0);
            if(loanBO.getAssetId().equals(MONTH_END_ASSET)){
                return ConfigMockUtil.buildMonthEndLendConfig();
            }
            return LEND_CONFIG;
        } );
        Mockito.when(parameterGatewayProxy.getRepayConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildRepayConfig());
        lendConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
        accountConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);

    }

    private LendIncomeReq initAndMock() {
        LendIncomeReq req = DataFileUtil.readFile("lend/lend_income_success.json", LendIncomeReq.class);
        // 初始化账户
        this.initAndClean(req.getUid(), req.getWithdraw().getAssetId(), req.getWithdraw().getChannel(), req.getWithdraw().getProductCd());
        return req;
    }

    /**
     * 本息回灌——借款入账成功
     */
    @Test
    public void normal() {
        LendIncomeReq req = initAndMock();
        LendIncomeResp lendIncomeResp = lendService.lendIncome(req);
        // 响应码校验
        Assert.assertEquals("0", lendIncomeResp.getRespCode());
        checkDb(req,10);
    }

    @Test
    public void normalIdempotent() {
        LendIncomeReq req = initAndMock();
        LendIncomeResp lendIncomeResp = lendService.lendIncome(req);
        // 响应码校验
        Assert.assertEquals("0", lendIncomeResp.getRespCode());
        checkDb(req,10);
        lendIncomeResp = lendService.lendIncome(req);
        // 响应码校验
        Assert.assertEquals("0", lendIncomeResp.getRespCode());
        checkDb(req,10);
    }

    @Test
    public void month_end() {
        LendIncomeReq req = initAndMock();
        LocalDateTime localDateTime = LocalDateTime.of(2025, 5, 31,0,0);
        req.getWithdraw().setWithdrawDate(Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant()));
        req.getWithdraw().setAssetId(MONTH_END_ASSET);
        LendIncomeResp lendIncomeResp = lendService.lendIncome(req);
        // 响应码校验
        Assert.assertEquals("0", lendIncomeResp.getRespCode());
        checkDb(req,9);
    }

    private void checkDb(LendIncomeReq req,int interest) {
        String billNo = req.getWithdraw().getBillNo();
        LoanCheckData loanCheckData = daoTestExtService.findLoanCheckData(req.getUid());
        loanCheckData.checkLoan(
                billNo,
                req.getWithdraw().getProductCd(),
                req.getWithdraw().getBank(),
                req.getWithdraw().getAssetId(),
                req.getWithdraw().getChannel(),
                req.getWithdraw().getLoanPrincipal(),
                req.getWithdraw().getLoanTerm(),
                req.getWithdraw().getRiskIntRate(),
                null,
                null
        );

        loanCheckData.checkLoanLogXd(billNo, req.getWithdraw().getProductCd(),
                req.getWithdraw().getBank(), req.getWithdraw().getAssetId(),
                null,
                req.getWithdraw().getLoanPrincipal(), req.getWithdraw().getLoanTerm(),
                req.getWithdraw().getRiskIntRate(), null);

        loanCheckData.checkTerm(billNo, 1, TermStatus.U,1000,interest,
                1000,interest,0,0);

        loanCheckData.checkTermLog(billNo, 1, req.getBizSerial(),TermStatus.U,1000,interest,
                1000,interest,0,0);

        loanCheckData.checkLoanCode(billNo, null,
                Lists.newArrayList(
                        new LoanCodeCheck("1000", TermComponentType.PRINCIPAL, 1000),
                        new LoanCodeCheck("1100", TermComponentType.PRINCIPAL, 1000)));
        loanCheckData.checkLoanCode(billNo, 1,
                Lists.newArrayList(
                        new LoanCodeCheck("1200", TermComponentType.PRINCIPAL, 1000),
                        new LoanCodeCheck("1200", TermComponentType.INTEREST, interest)));
    }

}


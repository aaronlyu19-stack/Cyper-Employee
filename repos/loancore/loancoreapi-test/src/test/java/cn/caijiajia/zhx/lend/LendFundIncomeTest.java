package cn.caijiajia.zhx.lend;

import cn.caijiajia.*;
import cn.caijiajia.loancore.common.req.LendIncomeReq;
import cn.caijiajia.loancore.common.req.RechargeTerm;
import cn.caijiajia.loancore.common.req.fund.FundLendIncomeReq;
import cn.caijiajia.loancore.common.resp.LendIncomeResp;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.common.type.TermStatus;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.processor.account.AccountConfigProcessor;
import cn.caijiajia.loancore.component.processor.lend.LendConfigProcessor;
import cn.caijiajia.loancore.component.processor.lend.fund.FundLendConfigProcessor;
import cn.caijiajia.loancore.component.service.LendService;
import cn.caijiajia.loancore.component.service.query.FundLoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermFundQueryService;
import cn.caijiajia.loancore.dal.dao.domain.LoanFundDO;
import cn.caijiajia.loancore.dal.dao.domain.TermFundDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXGuaranteeBankInfoDaoImpl;
import cn.caijiajia.zhx.ZhxBaseTest;
import cn.caijiajia.zhx.ZhxDaoTestExtService;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Collections;
import java.util.List;

public class LendFundIncomeTest extends ZhxBaseTest {
    @Autowired
    private LendService lendService;
    @Autowired
    private FundLoanQueryService loanQueryService;
    @Autowired
    @MockBean
    private ParameterGatewayProxy parameterGatewayProxy;
    @Autowired
    private FundLendConfigProcessor lendConfigProcessor;
    @Autowired
    private TermFundQueryService termFundQueryService;
    private static final LendConfig LEND_CONFIG = ConfigMockUtil.buildLendRecharge();
    @Autowired
    private ZhxDaoTestExtService zhxDaoTestExtService;

    @Override
    protected void mock() {
        Mockito.when(parameterGatewayProxy.getAccountConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildAccountConfig(Indicator.N));
        Mockito.when(parameterGatewayProxy.getLendConfig(Mockito.any())).thenAnswer(it -> LEND_CONFIG);
        Mockito.when(parameterGatewayProxy.getRepayConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildRepayConfig());
        lendConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
    }

    private FundLendIncomeReq initMock() {
        FundLendIncomeReq req = DataFileUtil.readFile("lend/lend_income_success.json", FundLendIncomeReq.class);
        // 初始化账户
        this.initAndClean(req.getUid(), req.getWithdraw().getAssetId(), req.getWithdraw().getChannel(), req.getWithdraw().getProductCd());
        return req;
    }

    /**
     * 本息回灌——资账入账成功
     * <p>
     * 备注：执行前修改配置文件放款流水号、订单号、外部订单号
     */
    @Test
    public void lendFundIncomeSuccess() {
        FundLendIncomeReq req = initMock();
        LendIncomeResp lendIncomeResp = lendService.fundLendIncome(req);
        Assert.assertEquals("0", lendIncomeResp.getRespCode());
        checkDb(req, lendIncomeResp);
    }

    /**
     * 常规场景——借款入账幂等
     */
    @Test
    public void lendIncomeIdempotent() {
        FundLendIncomeReq req = initMock();
        LendIncomeResp lendIncomeResp = lendService.fundLendIncome(req);
        Assert.assertEquals("0", lendIncomeResp.getRespCode());
        //幂等
        lendIncomeResp = lendService.fundLendIncome(req);
        Assert.assertEquals("0", lendIncomeResp.getRespCode());
    }

    private void checkDb(FundLendIncomeReq req, LendIncomeResp incomeResp) {
        String billNo = req.getWithdraw().getBillNo();
        FundLoanCheckData loanCheckData = zhxDaoTestExtService.findFundLoanData(req.getUid());
        loanCheckData.checkLoan(billNo, req.getWithdraw().getProductCd(),
                req.getWithdraw().getBank(), req.getWithdraw().getAssetId(),
                req.getWithdraw().getChannel(),
                req.getWithdraw().getLoanPrincipal(), req.getWithdraw().getLoanTerm(),
                req.getWithdraw().getRiskIntRate(), LEND_CONFIG.getGuaranteeFeeTangent(),
                req.getWithdraw().getRealFundCostIntRate());

        loanCheckData.checkLoanLog(billNo, req.getWithdraw().getProductCd(),
                req.getWithdraw().getBank(), req.getWithdraw().getAssetId(),
                null,
                req.getWithdraw().getLoanPrincipal(), req.getWithdraw().getLoanTerm(),
                req.getWithdraw().getRiskIntRate(), LEND_CONFIG.getGuaranteeFeeTangent(),
                req.getWithdraw().getRealFundCostIntRate());

        List<RechargeTerm> rechargeTermList = req.getRechargeTermList();
        for (RechargeTerm item : rechargeTermList) {
            loanCheckData.checkTerm(billNo, item.getTermNo(), TermStatus.O,
                    item.getPrincipal(), item.getInterest(),
                    item.getPrincipal(), item.getInterest(),
                    0, 0);

            loanCheckData.checkTermLog(billNo, item.getTermNo(), req.getBizSerial(), TermStatus.O,
                    item.getPrincipal(), item.getInterest(),
                    item.getPrincipal(), item.getInterest(),
                    0, 0,0, 0);

            loanCheckData.checkLoanCode(billNo, item.getTermNo(),
                    Lists.newArrayList(new LoanCodeCheck("5000", TermComponentType.PRINCIPAL, 1000),
                            new LoanCodeCheck("5000", TermComponentType.INTEREST, 100)));
        }
    }

}

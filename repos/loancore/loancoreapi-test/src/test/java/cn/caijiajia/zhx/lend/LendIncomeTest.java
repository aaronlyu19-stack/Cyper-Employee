package cn.caijiajia.zhx.lend;

import cn.caijiajia.ConfigMockUtil;
import cn.caijiajia.DataFileUtil;
import cn.caijiajia.LoanCheckData;
import cn.caijiajia.LoanCodeCheck;
import cn.caijiajia.loancore.common.req.LendIncomeReq;
import cn.caijiajia.loancore.common.req.RechargeTerm;
import cn.caijiajia.loancore.common.resp.LendIncomeResp;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.common.type.TermStatus;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.processor.account.AccountConfigProcessor;
import cn.caijiajia.loancore.component.processor.lend.LendConfigProcessor;
import cn.caijiajia.loancore.component.service.LendService;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.dal.dao.*;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.zhx.ZhxBaseTest;
import cn.caijiajia.zhx.ZhxDaoTestExtService;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.List;

/**
 * 放款入账单测
 *
 * @author wangzhicheng
 **/

public class LendIncomeTest extends ZhxBaseTest {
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
    private static final LendConfig LEND_CONFIG = ConfigMockUtil.buildLendRecharge();
    @Autowired
    private ZhxDaoTestExtService zhxDaoTestExtService;
    @Autowired
    private DaoFactory daoFactory;

    @Override
    protected void mock() {
        Mockito.when(parameterGatewayProxy.getAccountConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildAccountConfig(Indicator.N));
        Mockito.when(parameterGatewayProxy.getLendConfig(Mockito.any())).thenAnswer(it -> LEND_CONFIG);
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
    public void lendIncomeSuccess() {
        LendIncomeReq req = initAndMock();
        LendIncomeResp lendIncomeResp = lendService.lendIncome(req);
        // 响应码校验
        Assert.assertEquals("0", lendIncomeResp.getRespCode());
        checkDb(req);
    }

    private void checkDb(LendIncomeReq req) {
        String billNo = req.getWithdraw().getBillNo();
        LoanCheckData loanCheckData = zhxDaoTestExtService.findLoanCheckData(req.getUid());
        loanCheckData.checkLoan(
                billNo,
                req.getWithdraw().getProductCd(),
                req.getWithdraw().getBank(),
                req.getWithdraw().getAssetId(),
                req.getWithdraw().getChannel(),
                req.getWithdraw().getLoanPrincipal(),
                req.getWithdraw().getLoanTerm(),
                req.getWithdraw().getRiskIntRate(),
                LEND_CONFIG.getGuaranteeFeeTangent(),
                LEND_CONFIG.getGuaranteeType()
        );

        loanCheckData.checkLoanLog(billNo, req.getWithdraw().getProductCd(),
                req.getWithdraw().getBank(), req.getWithdraw().getAssetId(),
                null,
                req.getWithdraw().getLoanPrincipal(), req.getWithdraw().getLoanTerm(),
                req.getWithdraw().getRiskIntRate(), LEND_CONFIG.getGuaranteeFeeTangent());

        List<RechargeTerm> rechargeTermList = req.getRechargeTermList();
        for (RechargeTerm item : rechargeTermList) {
            loanCheckData.checkTerm(billNo, item.getTermNo(), TermStatus.O,
                    item.getPrincipal(), item.getInterest(),
                    item.getPrincipal(), item.getInterest(),
                    0, 0);

            loanCheckData.checkTermLog(billNo, item.getTermNo(), req.getBizSerial(), TermStatus.O,
                    item.getPrincipal(), item.getInterest(),
                    item.getPrincipal(), item.getInterest(),
                    0, 0);

            loanCheckData.checkLoanCode(billNo, item.getTermNo(),
                    Lists.newArrayList(new LoanCodeCheck("1200", TermComponentType.PRINCIPAL, 1000),
                    new LoanCodeCheck("1200", TermComponentType.INTEREST, 100),
                            new LoanCodeCheck("1200", TermComponentType.GUARANTEE_FEE, 100)));

            loanCheckData.checkOwnedOrg(req.getBizSerial(), billNo, req.getWithdraw().getBank(), item.getTermNo());
        }


    }

    /**
     * 常规场景——借款入账幂等
     */
    @Test
    public void lendIncomeIdempotent() {
        LendIncomeReq req = initAndMock();
        LendIncomeResp lendIncomeResp = lendService.lendIncome(req);
        Assert.assertEquals("0", lendIncomeResp.getRespCode());
        //幂等
        lendIncomeResp = lendService.lendIncome(req);
        Assert.assertEquals("0", lendIncomeResp.getRespCode());
    }

    @Test
    public void getLoanLendFile(){
        ILoanLendFileDao lendFileDao = daoFactory.getDao(ILoanLendFileDao.class);
        List<LoanLendFileDO> lendFileDOS1 = lendFileDao.findAllByCondition("RD_JSYH-20250729-8");
        ILoanTermFileDao dao = daoFactory.getDao(ILoanTermFileDao.class);
        List<LoanTermFileDO> termFileDos1 = dao.findAllByCondition("RD_JSYH-20250729-8");
        List<LoanTermFileDO> termFileDos2 = dao.findAllByCondition("RD_JSYH-20250821-0");
        List<LoanTermFileDO> termFileDos = Lists.newArrayList();
        termFileDos.addAll(termFileDos1);
        termFileDos.addAll(termFileDos2);
        termFileDos.forEach(item -> {item.setId( null);});
        ILoanFileDao loanFileDao = daoFactory.getDao(ILoanFileDao.class);
        List<LoanFileDO> order115 = loanFileDao.findAllByCondition("RD_JSYH-20250729-8", Lists.newArrayList("FGO202507211000009"), Lists.newArrayList("5e9fd1d2-ee01-4091-9a22-b0a122641a3c"));
        List<LoanFileDO> order116 = loanFileDao.findAllByCondition("RD_JSYH-20250729-8", Lists.newArrayList("FGO202507191000009"), Lists.newArrayList("5e9fd1d2-ee01-4091-9a22-b0a122641a3c"));
        List<LoanFileDO> order117 = loanFileDao.findAllByCondition("RD_JSYH-20250729-8", Lists.newArrayList("FGO202507201000004"), Lists.newArrayList("5e9fd1d2-ee01-4091-9a22-b0a122641a3c"));
        List<LoanFileDO> order217 = loanFileDao.findAllByCondition("RD_JSYH-20250821-0", Lists.newArrayList("FGO202507211000009"), Lists.newArrayList("5e9fd1d2-ee01-4091-9a22-b0a122641a3c"));
        List<LoanFileDO> order120 = loanFileDao.findAllByCondition("RD_JSYH-20250821-0", Lists.newArrayList("FGO202507191000009"), Lists.newArrayList("5e9fd1d2-ee01-4091-9a22-b0a122641a3c"));
        List<LoanFileDO> order220 = loanFileDao.findAllByCondition("RD_JSYH-20250821-0", Lists.newArrayList("FGO202507201000004"), Lists.newArrayList("5e9fd1d2-ee01-4091-9a22-b0a122641a3c"));
        List<LoanFileDO> loanFileDOS = Lists.newArrayList();
        loanFileDOS.addAll(order115);
        loanFileDOS.addAll(order116);
        loanFileDOS.addAll(order117);
        loanFileDOS.addAll(order217);
        loanFileDOS.addAll(order120);
        loanFileDOS.addAll(order220);
        System.out.println(loanFileDOS);
        ILoanRepayFileDao loanRepayFileDao = daoFactory.getDao(ILoanRepayFileDao.class);
        List<LoanRepayFileDO> loanRepayFileDOS = loanRepayFileDao.findAllByCondition("RD_JSYH-20250821-0",
                Lists.newArrayList("MYJQ2025082111001001603128365689495A"), Lists.newArrayList("5e9fd1d2-ee01-4091-9a22-b0a122641a3c"));
        ILoanRepayDetailFileDao loanRepayDetailFileDao = daoFactory.getDao(ILoanRepayDetailFileDao.class);
        List<LoanRepayDetailDO> loanRepayDetailDOS = loanRepayDetailFileDao.findAllByCondition("RD_JSYH-20250821-0");
        System.out.println(loanRepayDetailDOS);
        ILoanRechargeTaskDao loanRechargeTaskDao = daoFactory.getDao(ILoanRechargeTaskDao.class);
        List<LoanRechargeTaskDO> rechargeTaskList1 = loanRechargeTaskDao.findRechargeTaskList("RD_JSYH-20250821-0");
        List<LoanRechargeTaskDO> rechargeTaskList2 = loanRechargeTaskDao.findRechargeTaskList("RD_JSYH-20250729-8");
        List<LoanRechargeTaskDO> rechargeTaskList = Lists.newArrayList();
        rechargeTaskList.addAll(rechargeTaskList1);
        rechargeTaskList.addAll(rechargeTaskList2);
        System.out.println(rechargeTaskList);
    }
}

package cn.caijiajia.zhx.repay;

import cn.caijiajia.ConfigMockUtil;
import cn.caijiajia.DataFileUtil;
import cn.caijiajia.FundLoanCheckData;
import cn.caijiajia.LoanCodeCheck;
import cn.caijiajia.loancore.common.req.*;
import cn.caijiajia.loancore.common.resp.RepayApplyResp;
import cn.caijiajia.loancore.common.resp.RepayClearResp;
import cn.caijiajia.loancore.common.resp.RepayIncomeLoanDetail;
import cn.caijiajia.loancore.common.resp.RepayIncomeResp;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.mapper.RepayMapper;
import cn.caijiajia.loancore.component.processor.account.AccountConfigProcessor;
import cn.caijiajia.loancore.component.processor.repay.RepayConfigProcessor;
import cn.caijiajia.loancore.component.service.repay.RepayService;
import cn.caijiajia.loancore.dal.dao.ITermDao;
import cn.caijiajia.loancore.dal.dao.ITermFundDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanFundDO;
import cn.caijiajia.loancore.dal.dao.domain.TermFundDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import cn.caijiajia.zhx.ZhxBaseTest;
import cn.caijiajia.zhx.ZhxDaoTestExtService;
import org.apache.commons.lang3.tuple.Pair;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 资金账应结-回灌场景
 */
public class FundRepaySchdActualServiceTest extends ZhxBaseTest {
    @Autowired
    private RepayService repayService;
    @Autowired
    private RepayConfigProcessor repayConfigProcessor;
    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private ZhxDaoTestExtService daoTestExtService;
    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;
    @Autowired
    private ConfigsProxy configsProxy;
    @MockBean
    private ParameterGatewayProxy parameterGatewayProxy;
    @Autowired
    private AccountConfigProcessor accountConfigProcessor;
    public static final String DEDUCT_CHANNEL = "test";

    protected void mock() {
        Mockito.when(parameterGatewayProxy.getAccountConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildAccountConfig(Indicator.N));
        Mockito.when(parameterGatewayProxy.getLendConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildLendConfig());
        Mockito.when(parameterGatewayProxy.getRepayConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildRechargeConfig());
        repayConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
        accountConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
    }

    private List<TermFundDO> findTermList(String uid, List<String> termIds) {
        ITermFundDao dao = daoFactory.getDao(ITermFundDao.class);
        List<TermFundDO> termList1 = dao.findByUid(uid);
        return termList1.stream().filter(it -> termIds.contains(it.getTermId())).collect(Collectors.toList());
    }

    private Pair<LoanFundDO, RepayApplyReq> initAndMock(String caseName) {
        String loanPath = "repayapply/" + caseName + "/loan.json";
        LoanFundDO loanDO = DataFileUtil.readFileList(loanPath, LoanFundDO.class).get(0);
        RepayApplyReq req = DataFileUtil.readFile("repayapply/" + caseName + "/request.json", RepayApplyReq.class);
        this.initAndClean(req.getUid(), loanDO.getAssetId(), loanDO.getChannel(), loanDO.getProductCd());
        daoTestExtService.initLoanFund(loanPath, "repayapply/" + caseName + "/term.json");
        return Pair.of(loanDO, req);
    }

    @Test
    public void order_1_deduct_1_term_payoff() throws InterruptedException {
        /**
         * 单订单 单扣款单 单分期还款
         */
        Pair<LoanFundDO, RepayApplyReq> pair = initAndMock("case1");
        RepayApplyReq applyReq = pair.getRight();
        applyReq.setRepaySerialNo(UUID.randomUUID().toString());
        LoanFundDO loanDO = pair.getLeft();

        final RepayBO repayBO = RepayMapper.INSTANCE.convertRepay(applyReq);
        RepayApplyResp repayApplyResp = repayService.fundRepayApply(repayBO);
        Assert.assertNotNull(repayApplyResp);
        List<String> termIds = applyReq.getRepayLoanList().stream().flatMap(it -> it.getRepayTermList().stream()).map(RepayTerm::getTermId).collect(Collectors.toList());
        List<TermFundDO> termList = findTermList(applyReq.getUid(), termIds);
        termList.forEach(it -> Assert.assertEquals(it.getPayFlag(), Indicator.Y));


        RepayIncomeReq incomeReq = new RepayIncomeReq();
        incomeReq.setUid(applyReq.getUid());
        incomeReq.setRepaySerialNo(applyReq.getRepaySerialNo());
        incomeReq.setRepayIncomeLoanList(repayLoanList(applyReq, RepaySceneEnum.DUE_REPAY, null, termList));
        incomeReq.setDeductDetailList(Lists.newArrayList(deductInfo("d1", 110000 - 1, 0)));
        final RepayBO incomeBo = RepayMapper.INSTANCE.convertRepay(incomeReq);
        incomeBo.setCompensate(Indicator.N);
        RepayIncomeResp repayIncomeResp = repayService.fundRepaySchdActualIncome(incomeBo);
        Assert.assertNotNull(repayIncomeResp);

        RepayClearReq clearReq = new RepayClearReq();
        clearReq.setRepaySerialNo(applyReq.getRepaySerialNo());
        clearReq.setUid(applyReq.getUid());
        final RepayBO clearBo = RepayMapper.INSTANCE.convertRepay(applyReq);
        RepayClearResp repayClearResp = repayService.fundRepayClear(clearBo);
        Assert.assertNotNull(repayClearResp);

        FundLoanCheckData uid001 = daoTestExtService.findFundLoanData("uid111");
        Assert.assertNotNull(uid001);

        uid001.checkLoanLogRepay("BT001", loanDO.getProductCd(), loanDO.getBank(), loanDO.getAssetId(), null,
                loanDO.getLoanPrin(), loanDO.getLoanTerm(), loanDO.getIntRate(), loanDO.getFundCostIntRate(),
                loanDO.getRealFundCostIntRate(),
                null);
        uid001.checkTermRepay("BT001", 2, TermStatus.O, 100000, 10000,
                100000, 10000, 0, 0, null);
        uid001.checkTermLogRepay("BT001", 2, "d1", TermStatus.O, 100000, 10000,
                100000, 10000, 0, 0,
                100000, 10000 - 1, null);
        uid001.checkLoanCode("BT001", 2,
                Lists.newArrayList(new LoanCodeCheck("5002", TermComponentType.PRINCIPAL, 100000),
                        new LoanCodeCheck("5002", TermComponentType.INTEREST, 10000 - 1)));
    }

    @Test
    public void order_1_deduct_1_loan_payoff() {
        /**
         * 单订单 单扣款单 提前结清
         */
        Pair<LoanFundDO, RepayApplyReq> pair = initAndMock("case2");
        RepayApplyReq applyReq = pair.getRight();
        applyReq.setRepaySerialNo(UUID.randomUUID().toString());
        LoanFundDO loanDO = pair.getLeft();

        applyReq.setRepaySerialNo(UUID.randomUUID().toString());
        final RepayBO repayBO = RepayMapper.INSTANCE.convertRepay(applyReq);
        RepayApplyResp repayApplyResp = repayService.fundRepayApply(repayBO);
        Assert.assertNotNull(repayApplyResp);
        ITermDao dao = daoFactory.getDao(ITermDao.class);
        List<String> termIds = applyReq.getRepayLoanList().stream().flatMap(it -> it.getRepayTermList().stream()).map(RepayTerm::getTermId).collect(Collectors.toList());
        List<TermFundDO> termList = findTermList(applyReq.getUid(), termIds);
        termList.forEach(it -> Assert.assertEquals(it.getPayFlag(), Indicator.Y));


        RepayIncomeReq incomeReq = new RepayIncomeReq();
        incomeReq.setUid(applyReq.getUid());
        incomeReq.setRepaySerialNo(applyReq.getRepaySerialNo());
        incomeReq.setRepayIncomeLoanList(repayLoanList(applyReq, RepaySceneEnum.EARLY_SETTLE, null, termList));
        incomeReq.setDeductDetailList(Lists.newArrayList(deductInfo("d1", (110000 - 1) * 2, 0)));
        final RepayBO incomeBo = RepayMapper.INSTANCE.convertRepay(incomeReq);
        incomeBo.setCompensate(Indicator.N);
        RepayIncomeResp repayIncomeResp = repayService.fundRepaySchdActualIncome(incomeBo);
        Assert.assertNotNull(repayIncomeResp);
        Assert.assertNotNull(repayIncomeResp.getRepayIncomeLoanMap());

        RepayIncomeLoanDetail loanDetail = repayIncomeResp.getRepayIncomeLoanMap().get("d1").get(0);

        RepayClearReq clearReq = new RepayClearReq();
        clearReq.setRepaySerialNo(applyReq.getRepaySerialNo());
        clearReq.setUid(applyReq.getUid());
        final RepayBO clearBo = RepayMapper.INSTANCE.convertRepay(applyReq);
        RepayClearResp repayClearResp = repayService.fundRepayClear(clearBo);
        Assert.assertNotNull(repayClearResp);

        FundLoanCheckData uid001 = daoTestExtService.findFundLoanData("uid111");
        Assert.assertNotNull(uid001);
        uid001.checkLoanLogRepay("BT001", loanDO.getProductCd(), loanDO.getBank(), loanDO.getAssetId(), null,
                loanDO.getLoanPrin(), loanDO.getLoanTerm(), loanDO.getIntRate(), loanDO.getFundCostIntRate(),
                loanDO.getRealFundCostIntRate(), null);

        uid001.checkTermRepay("BT001", 2, TermStatus.O, 100000, 10000,
                100000, 10000, 0, 0, null);

        uid001.checkTermLogRepay("BT001", 2, "d1", TermStatus.O, 100000, 10000,
                100000, 10000, 0, 0,
                100000, 10000 - 1, null);

        uid001.checkLoanCode("BT001", 2,
                Lists.newArrayList(new LoanCodeCheck("5002", TermComponentType.PRINCIPAL, 100000),
                        new LoanCodeCheck("5002", TermComponentType.INTEREST, 10000 - 1)));


        uid001.checkTermRepay("BT001", 3, TermStatus.O, 100000, 10000,
                100000, 10000, 0, 0, null);

        uid001.checkTermLogRepay("BT001", 3, "d1", TermStatus.O, 100000, 10000,
                100000, 10000, 0, 0,
                100000, 10000 - 1, null);

        uid001.checkLoanCode("BT001", 3,
                Lists.newArrayList(new LoanCodeCheck("5002", TermComponentType.PRINCIPAL, 100000),
                        new LoanCodeCheck("5002", TermComponentType.INTEREST, 10000 - 1)));
    }

    private DeductInfo deductInfo(String serialNo, Integer amt, int order) {
        DeductInfo deductInfo = new DeductInfo();
        deductInfo.setDeductSuccessTime(new Date());
        deductInfo.setDeductChannel("test");
        deductInfo.setDeductAmount(amt);
        deductInfo.setDeductBizSerialNo(serialNo);
        deductInfo.setDeductWayEnum(DeductWayEnum.THIRD_PAY_DEDUCT);
        deductInfo.setOrder(order);
        return deductInfo;
    }

    private List<RepayIncomeLoan> repayLoanList(RepayApplyReq applyReq,
                                                RepaySceneEnum sceneEnum,
                                                Map<String, RepaySceneEnum> map,
                                                List<TermFundDO> termList) {
        List<RepayIncomeLoan> incomeLoans = applyReq.getRepayLoanList().stream().map(it -> {
            RepayIncomeLoan incomeLoan = new RepayIncomeLoan();
            incomeLoan.setBillNo(it.getBillNo());
            List<RepayIncomeTerm> incomeTerms = it.getRepayTermList().stream().map(sub -> {
                RepayIncomeTerm term = new RepayIncomeTerm();
                term.setTermId(sub.getTermId());
                term.setRepaySceneEnum(sceneEnum);
                if (map != null) {
                    term.setRepaySceneEnum(map.get(it.getBillNo()));
                }
                return term;
            }).collect(Collectors.toList());
            incomeLoan.setRepayIncomeTermList(incomeTerms);
            incomeLoan.setRepayTermRechargeList(incomeTerms(incomeTerms, termList));
            return incomeLoan;
        }).collect(Collectors.toList());
        return incomeLoans;
    }

    private List<RepayTermRecharge> incomeTerms(List<RepayIncomeTerm> incomeTerms,
                                                List<TermFundDO> termList) {
        if (termList == null) {
            return null;
        }
        Map<String, TermFundDO> map = termList.stream().collect(Collectors.toMap(TermFundDO::getTermId, Function.identity()));
        return incomeTerms.stream().map(it -> repayTermRecharge(map.get(it.getTermId()))).collect(Collectors.toList());
    }

    private RepayTermRecharge repayTermRecharge(TermFundDO termDO) {
        RepayTermRecharge repayTermRecharge = new RepayTermRecharge();
        repayTermRecharge.setTermNo(termDO.getTermNo());
        repayTermRecharge.setPrincipal(termDO.getSchdTotalPrin());
        if (IntegerUtil.null2Zero(termDO.getSchdTotalInt()) > 0) {
            repayTermRecharge.setInterest(IntegerUtil.minus(termDO.getSchdTotalInt(), 1));
        }
        repayTermRecharge.setRepayPrincipal(repayTermRecharge.getPrincipal());
        repayTermRecharge.setRepayInterest(repayTermRecharge.getInterest());
        repayTermRecharge.setRepayGuaranteeFee(repayTermRecharge.getGuaranteeFee());
        return repayTermRecharge;
    }

}

package cn.caijiajia.zhx.repay;

import cn.caijiajia.*;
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
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanFundDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.domain.TermFundDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.exception.LoanBizException;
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

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 回灌没有多扣款单
 */
public class RepayRechargeServiceTest extends ZhxBaseTest {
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

    private List<TermDO> findTermList(String uid, List<String> termIds) {
        ITermDao dao = daoFactory.getDao(ITermDao.class);
        List<TermDO> termList1 = dao.findTermList(uid);
        return termList1.stream().filter(it -> termIds.contains(it.getTermId())).collect(Collectors.toList());
    }

    private Pair<LoanDO, RepayApplyReq> initAndMock(String caseName) {
        String loanPath = "repayapply/" + caseName + "/loan.json";
        LoanDO loanDO = DataFileUtil.readFileList(loanPath, LoanDO.class).get(0);
        RepayApplyReq req = DataFileUtil.readFile("repayapply/" + caseName + "/request.json", RepayApplyReq.class);
        this.initAndClean(req.getUid(), loanDO.getAssetId(), loanDO.getChannel(), loanDO.getProductCd());
        daoTestExtService.initLoan(loanPath, "repayapply/" + caseName + "/term.json");
        return Pair.of(loanDO, req);
    }

    @Test(expected = LoanBizException.class)
    public void applyIncomeException() throws InterruptedException {
        /**
         * 单订单 单扣款单 单分期还款,没有回灌明细
         */
        Pair<LoanDO, RepayApplyReq> pair = initAndMock("case1");
        RepayApplyReq applyReq = pair.getRight();
        applyReq.setRepaySerialNo(UUID.randomUUID().toString());
        LoanDO loanDO = pair.getLeft();
        final RepayBO repayBO = RepayMapper.INSTANCE.convertRepay(applyReq);
        RepayApplyResp repayApplyResp = repayService.repayApply(repayBO);
        Assert.assertNotNull(repayApplyResp);
        ITermDao dao = daoFactory.getDao(ITermDao.class);
        List<String> termIds = applyReq.getRepayLoanList().stream()
                .flatMap(it -> it.getRepayTermList().stream()).map(RepayTerm::getTermId).collect(Collectors.toList());
        List<TermDO> termList = findTermList(applyReq.getUid(), termIds);
        termList.forEach(it -> Assert.assertEquals(it.getPayFlag(), Indicator.Y));


        RepayIncomeReq incomeReq = new RepayIncomeReq();
        incomeReq.setUid(applyReq.getUid());
        incomeReq.setRepaySerialNo(applyReq.getRepaySerialNo());
        incomeReq.setRepayIncomeLoanList(repayLoanList(applyReq, RepaySceneEnum.DUE_REPAY, null, null,false));
        incomeReq.setDeductDetailList(Lists.newArrayList(deductInfo("d1", 110000, 0)));
        final RepayBO incomeBo = RepayMapper.INSTANCE.convertRepay(incomeReq);
        repayService.repayIncome(incomeBo);
    }

    @Test
    public void order_1_deduct_1_term_payoff() throws InterruptedException {
        /**
         * 单订单 单扣款单 单分期还款 单期结清
         */
        Pair<LoanDO, RepayApplyReq> pair = initAndMock("case1");
        RepayApplyReq applyReq = pair.getRight();
        applyReq.setRepaySerialNo(UUID.randomUUID().toString());
        LoanDO loanDO = pair.getLeft();

        final RepayBO repayBO = RepayMapper.INSTANCE.convertRepay(applyReq);
        RepayApplyResp repayApplyResp = repayService.repayApply(repayBO);
        Assert.assertNotNull(repayApplyResp);
        ITermDao dao = daoFactory.getDao(ITermDao.class);
        List<String> termIds = applyReq.getRepayLoanList().stream().flatMap(it -> it.getRepayTermList().stream()).map(RepayTerm::getTermId).collect(Collectors.toList());
        List<TermDO> termList = findTermList(applyReq.getUid(), termIds);
        termList.forEach(it -> Assert.assertEquals(it.getPayFlag(), Indicator.Y));


        RepayIncomeReq incomeReq = new RepayIncomeReq();
        incomeReq.setUid(applyReq.getUid());
        incomeReq.setRepaySerialNo(applyReq.getRepaySerialNo());
        incomeReq.setRepayIncomeLoanList(repayLoanList(applyReq, RepaySceneEnum.DUE_REPAY, null, termList,false));
        incomeReq.setDeductDetailList(Lists.newArrayList(deductInfo("d1", 110000 - 1, 0)));
        final RepayBO incomeBo = RepayMapper.INSTANCE.convertRepay(incomeReq);
        RepayIncomeResp repayIncomeResp = repayService.repayIncome(incomeBo);
        Assert.assertNotNull(repayIncomeResp);
        Assert.assertNotNull(repayIncomeResp.getRepayIncomeLoanMap());

        RepayIncomeLoanDetail loanDetail = repayIncomeResp.getRepayIncomeLoanMap().get("d1").get(0);
        Assert.assertEquals(loanDetail.getRepayAmount(), (Integer) (110000 - 1));

        RepayClearReq clearReq = new RepayClearReq();
        clearReq.setRepaySerialNo(applyReq.getRepaySerialNo());
        clearReq.setUid(applyReq.getUid());
        final RepayBO clearBo = RepayMapper.INSTANCE.convertRepay(applyReq);
        RepayClearResp repayClearResp = repayService.repayClear(clearBo);
        Assert.assertNotNull(repayClearResp);

        LoanCheckData uid001 = daoTestExtService.findLoanCheckData("uid111");
        Assert.assertNotNull(uid001);
        uid001.checkLoanLog("BT001", loanDO.getProductCd(), loanDO.getBank(), loanDO.getAssetId(), DEDUCT_CHANNEL,
                loanDO.getLoanPrin(), loanDO.getLoanTerm(), loanDO.getRiskIntRate(), loanDO.getFundCostIntRate());
        uid001.checkTermRepay("BT001", 2, TermStatus.S, 100000, 10000 - 1,
                0, 0, 100000, 10000 - 1, PaidOutType.OVERDUE);
        uid001.checkTermLogRepay("BT001", 2, "d1", TermStatus.S, 100000, 10000 - 1,
                0, 0, 100000, 10000 - 1, PaidOutType.OVERDUE);
        uid001.checkLoanCode("BT001", 2, Lists.newArrayList(new LoanCodeCheck("9010", TermComponentType.PRINCIPAL, 100000),
                new LoanCodeCheck("9010", TermComponentType.INTEREST, 10000 - 1)));
        uid001.checkLoanCode("BT001", 2, Lists.newArrayList(new LoanCodeCheck("2020", TermComponentType.PRINCIPAL, 100000),
                new LoanCodeCheck("2020", TermComponentType.INTEREST, 10000 - 1)));
    }

    @Test
    public void order_1_deduct_1_loan_payoff() {
        /**
         * 单订单 单扣款单 提前结清
         */
        Pair<LoanDO, RepayApplyReq> pair = initAndMock("case2");
        RepayApplyReq applyReq = pair.getRight();
        applyReq.setRepaySerialNo(UUID.randomUUID().toString());
        LoanDO loanDO = pair.getLeft();

        applyReq.setRepaySerialNo(UUID.randomUUID().toString());
        final RepayBO repayBO = RepayMapper.INSTANCE.convertRepay(applyReq);
        RepayApplyResp repayApplyResp = repayService.repayApply(repayBO);
        Assert.assertNotNull(repayApplyResp);
        ITermDao dao = daoFactory.getDao(ITermDao.class);
        List<String> termIds = applyReq.getRepayLoanList().stream().flatMap(it -> it.getRepayTermList().stream()).map(RepayTerm::getTermId).collect(Collectors.toList());
        List<TermDO> termList = findTermList(applyReq.getUid(), termIds);
        termList.forEach(it -> Assert.assertEquals(it.getPayFlag(), Indicator.Y));


        RepayIncomeReq incomeReq = new RepayIncomeReq();
        incomeReq.setUid(applyReq.getUid());
        incomeReq.setRepaySerialNo(applyReq.getRepaySerialNo());
        incomeReq.setRepayIncomeLoanList(repayLoanList(applyReq, RepaySceneEnum.EARLY_SETTLE, null, termList,false));
        incomeReq.setDeductDetailList(Lists.newArrayList(deductInfo("d1", (110000 - 1) * 2, 0)));
        final RepayBO incomeBo = RepayMapper.INSTANCE.convertRepay(incomeReq);
        RepayIncomeResp repayIncomeResp = repayService.repayIncome(incomeBo);
        Assert.assertNotNull(repayIncomeResp);
        Assert.assertNotNull(repayIncomeResp.getRepayIncomeLoanMap());

        RepayIncomeLoanDetail loanDetail = repayIncomeResp.getRepayIncomeLoanMap().get("d1").get(0);
        Assert.assertEquals(loanDetail.getRepayAmount(), (Integer) ((110000 - 1) * 2));

        RepayClearReq clearReq = new RepayClearReq();
        clearReq.setRepaySerialNo(applyReq.getRepaySerialNo());
        clearReq.setUid(applyReq.getUid());
        final RepayBO clearBo = RepayMapper.INSTANCE.convertRepay(applyReq);
        RepayClearResp repayClearResp = repayService.repayClear(clearBo);
        Assert.assertNotNull(repayClearResp);

        LoanCheckData uid001 = daoTestExtService.findLoanCheckData("uid111");
        Assert.assertNotNull(uid001);
        uid001.checkLoanLogRepay("BT001", loanDO.getProductCd(), loanDO.getBank(), loanDO.getAssetId(), DEDUCT_CHANNEL,
                loanDO.getLoanPrin(), loanDO.getLoanTerm(), loanDO.getIntRate(), loanDO.getFundCostIntRate(),
                PaidOutType.OVERDUE);
        uid001.checkTermRepay("BT001", 2, TermStatus.S, 100000, 10000 - 1, 0, 0,
                100000, 10000 - 1, PaidOutType.OVERDUE);
        uid001.checkTermLogRepay("BT001", 2, "d1", TermStatus.S, 100000, 10000 - 1,
                0, 0, 100000, 10000 - 1, PaidOutType.OVERDUE);
        uid001.checkLoanCode("BT001", 2, Lists.newArrayList(new LoanCodeCheck("9010", TermComponentType.PRINCIPAL, 100000),
                new LoanCodeCheck("9010", TermComponentType.INTEREST, 10000 - 1),
                new LoanCodeCheck("3010", TermComponentType.INTEREST, 1)));

        uid001.checkTermRepay("BT001", 3, TermStatus.S, 100000, 10000 - 1,
                0, 0, 100000, 10000 - 1, PaidOutType.OVERDUE);
        uid001.checkTermLogRepay("BT001", 3, "d1", TermStatus.S, 100000, 10000 - 1,
                0, 0, 100000, 10000 - 1, PaidOutType.OVERDUE);
        uid001.checkLoanCode("BT001", 3, Lists.newArrayList(
                new LoanCodeCheck("9010", TermComponentType.PRINCIPAL, 100000),
                new LoanCodeCheck("9010", TermComponentType.INTEREST, 10000 - 1),
                new LoanCodeCheck("3010", TermComponentType.INTEREST, 1),
                new LoanCodeCheck("2020", TermComponentType.PRINCIPAL, 100000),
                new LoanCodeCheck("2020", TermComponentType.INTEREST, 10000 - 1)
        ));
    }


    @Test
    public void order_1_deduct_1_loan_shrink_payoff() {
        /**
         * 单订单 单扣款单 提前结清,缩期
         */
        Pair<LoanDO, RepayApplyReq> pair = initAndMock("case2");
        RepayApplyReq applyReq = pair.getRight();
        applyReq.setRepaySerialNo(UUID.randomUUID().toString());
        LoanDO loanDO = pair.getLeft();

        applyReq.setRepaySerialNo(UUID.randomUUID().toString());
        final RepayBO repayBO = RepayMapper.INSTANCE.convertRepay(applyReq);
        RepayApplyResp repayApplyResp = repayService.repayApply(repayBO);
        Assert.assertNotNull(repayApplyResp);
        ITermDao dao = daoFactory.getDao(ITermDao.class);
        List<String> termIds = applyReq.getRepayLoanList().stream().flatMap(it -> it.getRepayTermList().stream()).map(RepayTerm::getTermId).collect(Collectors.toList());
        List<TermDO> termList = findTermList(applyReq.getUid(), termIds);
        termList.forEach(it -> Assert.assertEquals(it.getPayFlag(), Indicator.Y));


        RepayIncomeReq incomeReq = new RepayIncomeReq();
        incomeReq.setUid(applyReq.getUid());
        incomeReq.setRepaySerialNo(applyReq.getRepaySerialNo());
        incomeReq.setRepayIncomeLoanList(repayLoanList(applyReq, RepaySceneEnum.EARLY_SETTLE, null, termList, true));
        incomeReq.setDeductDetailList(Lists.newArrayList(deductInfo("d1", 100000 * 2 + 9999, 0)));
        final RepayBO incomeBo = RepayMapper.INSTANCE.convertRepay(incomeReq);
        RepayIncomeResp repayIncomeResp = repayService.repayIncome(incomeBo);
        Assert.assertNotNull(repayIncomeResp);
        Assert.assertNotNull(repayIncomeResp.getRepayIncomeLoanMap());

        RepayIncomeLoanDetail loanDetail = repayIncomeResp.getRepayIncomeLoanMap().get("d1").get(0);
        Assert.assertEquals(loanDetail.getRepayAmount(), (Integer) (100000 * 2 + 9999));

        RepayClearReq clearReq = new RepayClearReq();
        clearReq.setRepaySerialNo(applyReq.getRepaySerialNo());
        clearReq.setUid(applyReq.getUid());
        final RepayBO clearBo = RepayMapper.INSTANCE.convertRepay(applyReq);
        RepayClearResp repayClearResp = repayService.repayClear(clearBo);
        Assert.assertNotNull(repayClearResp);

        LoanCheckData uid001 = daoTestExtService.findLoanCheckData("uid111");
        Assert.assertNotNull(uid001);
        uid001.checkLoanLogRepay("BT001", loanDO.getProductCd(), loanDO.getBank(), loanDO.getAssetId(), DEDUCT_CHANNEL,
                loanDO.getLoanPrin(), loanDO.getLoanTerm(), loanDO.getIntRate(), loanDO.getFundCostIntRate(),
                PaidOutType.OVERDUE);
        uid001.checkTermRepay("BT001", 2, TermStatus.S, 200000, 10000 - 1, 0, 0,
                200000, 10000 - 1, PaidOutType.OVERDUE);
        uid001.checkTermLogRepay("BT001", 2, "d1", TermStatus.S, 200000, 10000 - 1,
                0, 0, 200000, 10000 - 1, PaidOutType.OVERDUE);
        uid001.checkLoanCode("BT001", 2, Lists.newArrayList(new LoanCodeCheck("9010", TermComponentType.PRINCIPAL, 200000),
                new LoanCodeCheck("3011", TermComponentType.PRINCIPAL, 100000),
                new LoanCodeCheck("9010", TermComponentType.INTEREST, 10000 - 1),
                new LoanCodeCheck("3010", TermComponentType.INTEREST, 1)));

        uid001.checkTermRepay("BT001", 3, TermStatus.S, 0, 0,
                0, 0, 0, 0, PaidOutType.OVERDUE);
        uid001.checkTermLogRepay("BT001", 3, "d1", TermStatus.S, 0, 0,
                0, 0, 0, 0, PaidOutType.OVERDUE);
        uid001.checkLoanCode("BT001", 3, Lists.newArrayList(
                new LoanCodeCheck("3010", TermComponentType.PRINCIPAL, 100000),
                new LoanCodeCheck("3010", TermComponentType.INTEREST, 10000)
        ));


    }

    private DeductInfo deductInfo(String serialNo, Integer amt, int order) {
        DeductInfo deductInfo = new DeductInfo();
        deductInfo.setDeductSuccessTime(new Date());
        deductInfo.setDeductChannel(DEDUCT_CHANNEL);
        deductInfo.setDeductAmount(amt);
        deductInfo.setDeductBizSerialNo(serialNo);
        deductInfo.setDeductWayEnum(DeductWayEnum.THIRD_PAY_DEDUCT);
        deductInfo.setOrder(order);
        return deductInfo;
    }

    private List<RepayIncomeLoan> repayLoanList(RepayApplyReq applyReq,
                                                RepaySceneEnum sceneEnum,
                                                Map<String, RepaySceneEnum> map,
                                                List<TermDO> termList,
                                                boolean shrink) {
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
            incomeLoan.setRepayTermRechargeList(incomeTerms(incomeTerms, termList, shrink));
            return incomeLoan;
        }).collect(Collectors.toList());
        return incomeLoans;
    }

    private List<RepayTermRecharge> incomeTerms(List<RepayIncomeTerm> incomeTerms,
                                                List<TermDO> termList,
                                                boolean shrink) {
        if (termList == null) {
            return null;
        }
        if (shrink) {
            return incomeTermsShrink(incomeTerms, termList);
        }
        Map<String, TermDO> map = termList.stream().collect(Collectors.toMap(TermDO::getTermId, Function.identity()));
        return incomeTerms.stream().map(it -> repayTermRecharge(map.get(it.getTermId()))).collect(Collectors.toList());
    }

    private List<RepayTermRecharge> incomeTermsShrink(List<RepayIncomeTerm> incomeTerms,
                                                      List<TermDO> termList) {
        if (termList == null) {
            return null;
        }
        List<TermDO> termDOS = termList.stream().filter(it -> !it.getTermStatus().isEnd())
                .sorted(Comparator.comparingInt(TermDO::getTermNo)).collect(Collectors.toList());

        List<RepayTermRecharge> result = Lists.newArrayList();
        int sum = termDOS.stream().mapToInt(TermDO::getUnpaidPrin).sum();
        for (int i = 0; i < termDOS.size(); i++) {
            TermDO termFundDO = termDOS.get(i);
            if (i == 0) {
                //当期缩本金
                result.add(repayTermRecharge(termFundDO.getTermNo(), sum,
                        termFundDO.getSchdTotalInt() - 1, null));
            } else {
                //非当期缩本金
                result.add(repayTermRecharge(termFundDO.getTermNo(), 0,
                        0, 0));
            }
        }
        return result;
    }

    private RepayTermRecharge repayTermRecharge(TermDO termDO) {
        RepayTermRecharge repayTermRecharge = new RepayTermRecharge();
        repayTermRecharge.setTermNo(termDO.getTermNo());
        repayTermRecharge.setPrincipal(termDO.getSchdTotalPrin());
        if (IntegerUtil.null2Zero(termDO.getSchdTotalInt()) > 0) {
            repayTermRecharge.setInterest(IntegerUtil.minus(termDO.getSchdTotalInt(), 1));
        }
        if (IntegerUtil.null2Zero(termDO.getSchdGuaranteeFee()) > 0) {
            repayTermRecharge.setGuaranteeFee(IntegerUtil.minus(termDO.getSchdGuaranteeFee(), 1));
        }
        repayTermRecharge.setRepayPrincipal(repayTermRecharge.getPrincipal());
        repayTermRecharge.setRepayInterest(repayTermRecharge.getInterest());
        repayTermRecharge.setRepayGuaranteeFee(repayTermRecharge.getGuaranteeFee());
        return repayTermRecharge;
    }

    private RepayTermRecharge repayTermRecharge(int termNo, int principal, Integer interest, Integer guarantee) {
        RepayTermRecharge repayTermRecharge = new RepayTermRecharge();
        repayTermRecharge.setTermNo(termNo);
        repayTermRecharge.setPrincipal(principal);
        repayTermRecharge.setInterest(interest);
        repayTermRecharge.setGuaranteeFee(guarantee);
        repayTermRecharge.setRepayPrincipal(repayTermRecharge.getPrincipal());
        repayTermRecharge.setRepayInterest(repayTermRecharge.getInterest());
        repayTermRecharge.setRepayGuaranteeFee(repayTermRecharge.getGuaranteeFee());
        return repayTermRecharge;
    }

}

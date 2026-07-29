package cn.caijiajia.xd.repay;

import cn.caijiajia.ConfigMockUtil;
import cn.caijiajia.DataFileUtil;
import cn.caijiajia.LoanCheckData;
import cn.caijiajia.LoanCodeCheck;
import cn.caijiajia.loancore.common.req.*;
import cn.caijiajia.loancore.common.resp.*;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.mapper.RepayMapper;
import cn.caijiajia.loancore.component.processor.account.AccountConfigProcessor;
import cn.caijiajia.loancore.component.processor.repay.RepayConfigProcessor;
import cn.caijiajia.loancore.component.service.repay.RepayService;
import cn.caijiajia.loancore.dal.dao.ITermDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import cn.caijiajia.xd.XdBaseTest;
import cn.caijiajia.xd.XdDaoTestExtService;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.tuple.Pair;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class RepayApplyServiceTest extends XdBaseTest {
    @Autowired
    private RepayService repayService;
    @Autowired
    private RepayConfigProcessor repayConfigProcessor;
    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private XdDaoTestExtService daoTestExtService;
    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;
    @Autowired
    private ConfigsProxy configsProxy;
    @MockBean
    private ParameterGatewayProxy parameterGatewayProxy;
    @Autowired
    private AccountConfigProcessor accountConfigProcessor;

    private Pair<LoanDO, RepayApplyReq> initAndMock(String caseName) {
        String loanPath = "repayapply/" + caseName + "/loan.json";
        LoanDO loanDO = DataFileUtil.readFileList(loanPath, LoanDO.class).get(0);
        RepayApplyReq req = DataFileUtil.readFile("repayapply/" + caseName + "/request.json", RepayApplyReq.class);
        this.initAndClean(req.getUid(), loanDO.getAssetId(), loanDO.getChannel(), loanDO.getProductCd());
        daoTestExtService.initLoan(loanPath, "repayapply/" + caseName + "/term.json");
        return Pair.of(loanDO, req);
    }

    @Test
    public void applyAndCancel() {
        /**
         * 锁单
         */
        Pair<LoanDO, RepayApplyReq> pair = initAndMock("case1");
        RepayApplyReq trialReq = pair.getRight();
        final RepayBO repayBO = RepayMapper.INSTANCE.convertRepay(pair.getRight());
        RepayApplyResp repayApplyResp = repayService.repayApply(repayBO);
        Assert.assertNotNull(repayApplyResp);

        List<String> termIds = trialReq.getRepayLoanList().stream().flatMap(it -> it.getRepayTermList().stream()).map(RepayTerm::getTermId).collect(Collectors.toList());
        List<TermDO> termList = findTermList(trialReq.getUid(), termIds);
        termList.forEach(it -> Assert.assertEquals(it.getPayFlag(), Indicator.Y));


        RepayClearReq clearReq = new RepayClearReq();
        clearReq.setRepaySerialNo(trialReq.getRepaySerialNo());
        clearReq.setUid(trialReq.getUid());
        final RepayBO clearBo = RepayMapper.INSTANCE.convertRepay(trialReq);
        RepayClearResp repayClearResp = repayService.repayClear(clearBo);
        Assert.assertNotNull(repayClearResp);
    }

    private List<TermDO> findTermList(String uid, List<String> termIds) {
        ITermDao dao = daoFactory.getDao(ITermDao.class);
        List<TermDO> termList1 = dao.findTermList(uid);
        return termList1.stream().filter(it -> termIds.contains(it.getTermId())).collect(Collectors.toList());
    }


    @Test
    public void applyIncomeCancel1() throws InterruptedException {
        /**
         * 单订单 单扣款单 单分期还款
         */
        Pair<LoanDO, RepayApplyReq> pair = initAndMock("case1");
        RepayApplyReq trialReq = pair.getRight();

        final RepayBO repayBO = RepayMapper.INSTANCE.convertRepay(trialReq);
        RepayApplyResp repayApplyResp = repayService.repayApply(repayBO);
        Assert.assertNotNull(repayApplyResp);
        ITermDao dao = daoFactory.getDao(ITermDao.class);
        List<String> termIds = trialReq.getRepayLoanList().stream().flatMap(it -> it.getRepayTermList().stream()).map(RepayTerm::getTermId).collect(Collectors.toList());
        List<TermDO> termList = findTermList(trialReq.getUid(), termIds);
        termList.forEach(it -> Assert.assertEquals(it.getPayFlag(), Indicator.Y));


        RepayIncomeReq incomeReq = new RepayIncomeReq();
        incomeReq.setUid(trialReq.getUid());
        incomeReq.setRepaySerialNo(trialReq.getRepaySerialNo());
        incomeReq.setRepayIncomeLoanList(repayLoanList(trialReq, RepaySceneEnum.DUE_REPAY, null));
        incomeReq.setDeductDetailList(Lists.newArrayList(deductInfo("d1", 110000, 0)));
        final RepayBO incomeBo = RepayMapper.INSTANCE.convertRepay(incomeReq);
        RepayIncomeResp repayIncomeResp = repayService.repayIncome(incomeBo);
        Assert.assertNotNull(repayIncomeResp);
        Assert.assertNotNull(repayIncomeResp.getRepayIncomeLoanMap());

        RepayIncomeLoanDetail loanDetail = repayIncomeResp.getRepayIncomeLoanMap().get("d1").get(0);
        Assert.assertEquals(loanDetail.getRepayAmount(), (Integer) 110000);

        RepayClearReq clearReq = new RepayClearReq();
        clearReq.setRepaySerialNo(trialReq.getRepaySerialNo());
        clearReq.setUid(trialReq.getUid());
        final RepayBO clearBo = RepayMapper.INSTANCE.convertRepay(trialReq);
        RepayClearResp repayClearResp = repayService.repayClear(clearBo);
        Assert.assertNotNull(repayClearResp);

        LoanCheckData uid001 = daoTestExtService.findLoanCheckData("uid111");
        Assert.assertNotNull(uid001);
        uid001.checkTerm("BT001", 2, TermStatus.S, 100000, 10000, 0, 0, 100000, 10000);
        uid001.checkTermLog("BT001", 2, "d1", TermStatus.S, 100000, 10000, 0, 0, 100000, 10000);
        uid001.checkLoanCode("BT001", 2, Lists.newArrayList(new LoanCodeCheck("9010", TermComponentType.PRINCIPAL, 100000),
                new LoanCodeCheck("9010", TermComponentType.INTEREST, 10000)));
    }

    @Test
    public void applyIncomeCancel2() {
        /**
         * 单订单 单扣款单 提前结清
         */
        Pair<LoanDO, RepayApplyReq> pair = initAndMock("case2");
        RepayApplyReq trialReq = pair.getRight();
        final RepayBO repayBO = RepayMapper.INSTANCE.convertRepay(trialReq);
        RepayApplyResp repayApplyResp = repayService.repayApply(repayBO);
        Assert.assertNotNull(repayApplyResp);
        ITermDao dao = daoFactory.getDao(ITermDao.class);
        List<String> termIds = trialReq.getRepayLoanList().stream().flatMap(it -> it.getRepayTermList().stream()).map(RepayTerm::getTermId).collect(Collectors.toList());
        List<TermDO> termList = findTermList(trialReq.getUid(), termIds);
        termList.forEach(it -> Assert.assertEquals(it.getPayFlag(), Indicator.Y));


        RepayIncomeReq incomeReq = new RepayIncomeReq();
        incomeReq.setUid(trialReq.getUid());
        incomeReq.setRepaySerialNo(trialReq.getRepaySerialNo());
        incomeReq.setRepayIncomeLoanList(repayLoanList(trialReq, RepaySceneEnum.EARLY_SETTLE, null));
        incomeReq.setDeductDetailList(Lists.newArrayList(deductInfo("d1", 210000, 0)));
        final RepayBO incomeBo = RepayMapper.INSTANCE.convertRepay(incomeReq);
        RepayIncomeResp repayIncomeResp = repayService.repayIncome(incomeBo);
        Assert.assertNotNull(repayIncomeResp);
        Assert.assertNotNull(repayIncomeResp.getRepayIncomeLoanMap());

        RepayIncomeLoanDetail loanDetail = repayIncomeResp.getRepayIncomeLoanMap().get("d1").get(0);
        Assert.assertEquals(loanDetail.getRepayAmount(), (Integer) 203444);

        RepayClearReq clearReq = new RepayClearReq();
        clearReq.setRepaySerialNo(trialReq.getRepaySerialNo());
        clearReq.setUid(trialReq.getUid());
        final RepayBO clearBo = RepayMapper.INSTANCE.convertRepay(trialReq);
        RepayClearResp repayClearResp = repayService.repayClear(clearBo);
        Assert.assertNotNull(repayClearResp);

        LoanCheckData uid001 = daoTestExtService.findLoanCheckData("uid111");
        Assert.assertNotNull(uid001);
        uid001.checkTerm("BT001", 2, TermStatus.S, 100000, 3444, 0, 0, 100000, 3444);
        uid001.checkTermLog("BT001", 2, "d1", TermStatus.S, 100000, 3444, 0, 0, 100000, 3444);
        uid001.checkLoanCode("BT001", 2, Lists.newArrayList(new LoanCodeCheck("9010", TermComponentType.PRINCIPAL, 100000),
                new LoanCodeCheck("9010", TermComponentType.INTEREST, 3444),
                new LoanCodeCheck("3010", TermComponentType.INTEREST, 10000 - 3444)));

        uid001.checkTerm("BT001", 3, TermStatus.S, 100000, 0, 0, 0, 100000, 0);
        uid001.checkTermLog("BT001", 3, "d1", TermStatus.S, 100000, 0, 0, 0, 100000, 0);
        uid001.checkLoanCode("BT001", 3, Lists.newArrayList(new LoanCodeCheck("9010", TermComponentType.PRINCIPAL, 100000),
                new LoanCodeCheck("3010", TermComponentType.INTEREST, 10000)));
    }

    @Test
    public void applyIncomeCancel3() {
        /**
         * 单订单 两个扣款单 提前结清
         * 扣款单1:入两个分期的本金
         * 扣款单2:入第一个分期的利息
         */
        Pair<LoanDO, RepayApplyReq> pair = initAndMock("case3");
        RepayApplyReq trialReq = pair.getRight();

        final RepayBO repayBO = RepayMapper.INSTANCE.convertRepay(trialReq);
        RepayApplyResp repayApplyResp = repayService.repayApply(repayBO);
        Assert.assertNotNull(repayApplyResp);
        ITermDao dao = daoFactory.getDao(ITermDao.class);
        List<String> termIds = trialReq.getRepayLoanList().stream().flatMap(it -> it.getRepayTermList().stream()).map(RepayTerm::getTermId).collect(Collectors.toList());
        List<TermDO> termList = findTermList(trialReq.getUid(), termIds);
        termList.forEach(it -> Assert.assertEquals(it.getPayFlag(), Indicator.Y));


        RepayIncomeReq incomeReq = new RepayIncomeReq();
        incomeReq.setUid(trialReq.getUid());
        incomeReq.setRepaySerialNo(trialReq.getRepaySerialNo());
        incomeReq.setRepayIncomeLoanList(repayLoanList(trialReq, RepaySceneEnum.EARLY_SETTLE, null));
        incomeReq.setDeductDetailList(Lists.newArrayList(deductInfo("d1", 200000, 0), deductInfo("d2", 3444, 1)));
        final RepayBO incomeBo = RepayMapper.INSTANCE.convertRepay(incomeReq);
        RepayIncomeResp repayIncomeResp = repayService.repayIncome(incomeBo);
        Assert.assertNotNull(repayIncomeResp);
        Assert.assertNotNull(repayIncomeResp.getRepayIncomeLoanMap());

        Map<String, RepayIncomeLoanDetail> d1 = repayIncomeResp.getRepayIncomeLoanMap().get("d1").stream().collect(Collectors.toMap(it -> it.getBillNo(), Function.identity()));
        Assert.assertEquals((Integer) 203444, d1.get("BT001").getRepayAmount());

        Map<String, RepayIncomeLoanDetail> d2 = repayIncomeResp.getRepayIncomeLoanMap().get("d2").stream().collect(Collectors.toMap(it -> it.getBillNo(), Function.identity()));
        Assert.assertEquals(d2.get("BT001").getRepayAmount(), (Integer) 3444);


        RepayClearReq clearReq = new RepayClearReq();
        clearReq.setRepaySerialNo(trialReq.getRepaySerialNo());
        clearReq.setUid(trialReq.getUid());
        final RepayBO clearBo = RepayMapper.INSTANCE.convertRepay(trialReq);
        RepayClearResp repayClearResp = repayService.repayClear(clearBo);
        Assert.assertNotNull(repayClearResp);

        LoanCheckData uid001 = daoTestExtService.findLoanCheckData("uid111");
        Assert.assertNotNull(uid001);
        //分期全部结清
        uid001.checkTerm("BT001",2, TermStatus.S, 100000, 3444, 0, 0, 100000, 3444);
        uid001.checkTerm("BT001", 3,TermStatus.S, 100000, 0, 0, 0, 100000, 0);

        //扣款单1 如02和03本金 利息没入
        uid001.checkTermLog("BT001",2, "d1", TermStatus.X, 100000, 3444, 0, 3444, 100000, 0);
        uid001.checkTermLog("BT001", 3,"d1", TermStatus.S, 100000, 0, 0, 0, 100000, 0);

        //扣款单2 入02的利息
        uid001.checkTermLog("BT001", 2,"d2", TermStatus.S, 100000, 3444, 0, 0, 100000, 3444);

        uid001.checkLoanCode("BT001",2, Lists.newArrayList(new LoanCodeCheck("9010", TermComponentType.PRINCIPAL, 100000),
                new LoanCodeCheck("9010", TermComponentType.INTEREST, 3444),
                new LoanCodeCheck("3010", TermComponentType.INTEREST, 10000 - 3444)));
        uid001.checkLoanCode("BT001",3, Lists.newArrayList(new LoanCodeCheck("9010", TermComponentType.PRINCIPAL, 100000),
                new LoanCodeCheck("3010", TermComponentType.INTEREST, 10000)));
    }

    @Test
    public void applyIncomeCancel4() {
        /**
         * 两个订单 两个扣款单 订单1 逾期还款  订单2提前结清
         * 扣款单1:入提前结清和逾期本金
         * 扣款单2:入逾期利息
         */
        Pair<LoanDO, RepayApplyReq> pair = initAndMock("case4");
        RepayApplyReq trialReq = pair.getRight();

        final RepayBO repayBO = RepayMapper.INSTANCE.convertRepay(trialReq);
        RepayApplyResp repayApplyResp = repayService.repayApply(repayBO);
        Assert.assertNotNull(repayApplyResp);
        ITermDao dao = daoFactory.getDao(ITermDao.class);
        List<String> termIds = trialReq.getRepayLoanList().stream().flatMap(it -> it.getRepayTermList().stream()).map(RepayTerm::getTermId).collect(Collectors.toList());
        List<TermDO> termList = findTermList(trialReq.getUid(), termIds);
        termList.forEach(it -> Assert.assertEquals(it.getPayFlag(), Indicator.Y));


        RepayIncomeReq incomeReq = new RepayIncomeReq();
        incomeReq.setUid(trialReq.getUid());
        incomeReq.setRepaySerialNo(trialReq.getRepaySerialNo());
        Map<String, RepaySceneEnum> map = Maps.newHashMap();
        map.put("BT001", RepaySceneEnum.DUE_REPAY);
        map.put("BT002", RepaySceneEnum.EARLY_SETTLE);
        incomeReq.setRepayIncomeLoanList(repayLoanList(trialReq, RepaySceneEnum.EARLY_SETTLE, map));
        incomeReq.setDeductDetailList(Lists.newArrayList(deductInfo("d1", 303444, 0), deductInfo("d2", 10000, 1)));
        final RepayBO incomeBo = RepayMapper.INSTANCE.convertRepay(incomeReq);
        RepayIncomeResp repayIncomeResp = repayService.repayIncome(incomeBo);
        Assert.assertNotNull(repayIncomeResp);
        Assert.assertNotNull(repayIncomeResp.getRepayIncomeLoanMap());

        Map<String, RepayIncomeLoanDetail> d1 = repayIncomeResp.getRepayIncomeLoanMap().get("d1").stream().collect(Collectors.toMap(RepayIncomeLoanDetail::getBillNo, Function.identity()));
        Assert.assertEquals(d1.get("BT002").getRepayAmount(), (Integer) 203444);
        Assert.assertEquals((Integer) 110000, d1.get("BT001").getRepayAmount());

        Map<String, RepayIncomeLoanDetail> d2 = repayIncomeResp.getRepayIncomeLoanMap().get("d2").stream().collect(Collectors.toMap(RepayIncomeLoanDetail::getBillNo, Function.identity()));
        Assert.assertEquals(d2.get("BT001").getRepayAmount(), (Integer) 10000);

        RepayIncomeQueryReq queryReq = new RepayIncomeQueryReq();
        queryReq.setUid(incomeReq.getUid());
        queryReq.setRepaySerialNo(incomeReq.getRepaySerialNo());
        RepayIncomeQueryResp repayIncomeQueryResp = repayService.repayIncomeQuery(queryReq);
        Map<String, RepayIncomeLoanDetail> d11 = repayIncomeQueryResp.getRepayIncomeLoanMap().get("d1").stream().collect(Collectors.toMap(RepayIncomeLoanDetail::getBillNo, Function.identity()));
        Assert.assertEquals(d11.get("BT002").getRepayAmount(), (Integer) 203444);
        Assert.assertEquals(d11.get("BT001").getRepayAmount(), (Integer) 100000);

        Map<String, RepayIncomeLoanDetail> d22 = repayIncomeQueryResp.getRepayIncomeLoanMap().get("d2").stream().collect(Collectors.toMap(RepayIncomeLoanDetail::getBillNo, Function.identity()));
        Assert.assertEquals(d22.get("BT001").getRepayAmount(), (Integer) 10000);


        RepayClearReq clearReq = new RepayClearReq();
        clearReq.setRepaySerialNo(trialReq.getRepaySerialNo());
        clearReq.setUid(trialReq.getUid());
        final RepayBO clearBo = RepayMapper.INSTANCE.convertRepay(trialReq);
        RepayClearResp repayClearResp = repayService.repayClear(clearBo);
        Assert.assertNotNull(repayClearResp);


        LoanCheckData uid001 = daoTestExtService.findLoanCheckData("uid111");
        Assert.assertNotNull(uid001);
        //分期全部结清
        //BT00102 入本金 利息未还
        uid001.checkTerm("BT001",2, TermStatus.S, 100000, 10000, 0, 0, 100000, 10000);
        //BT00202 提前结清
        uid001.checkTerm("BT001", 2,TermStatus.S, 100000, 3444, 0, 0, 100000, 3444);
        //BT00203 提前结清
        uid001.checkTerm("BT001",3, TermStatus.S, 100000, 0, 0, 0, 100000, 0);

        //扣款单1 02提前结清入账 01入本金
        uid001.checkTermLog("BT001",2, "d1", TermStatus.X, 100000, 10000, 0, 10000, 100000, 0);
        uid001.checkTermLog("BT001", 2,"d1", TermStatus.S, 100000, 3444, 0, 0, 100000, 3444);
        uid001.checkTermLog("BT001", 3,"d1", TermStatus.S, 100000, 0, 0, 0, 100000, 0);


        //扣款单2 入01的利息
        uid001.checkTermLog("BT001",2, "d2", TermStatus.S, 100000, 10000, 0, 0, 100000, 10000);

        uid001.checkLoanCode("BT001", 2,Lists.newArrayList(new LoanCodeCheck("9010", TermComponentType.PRINCIPAL, 100000),
                new LoanCodeCheck("9010", TermComponentType.INTEREST, 10000)));
        uid001.checkLoanCode("BT001", 2,Lists.newArrayList(new LoanCodeCheck("9010", TermComponentType.PRINCIPAL, 100000),
                new LoanCodeCheck("9010", TermComponentType.INTEREST, 3444),
                new LoanCodeCheck("3010", TermComponentType.INTEREST, 10000 - 3444)));
        uid001.checkLoanCode("BT001",3, Lists.newArrayList(new LoanCodeCheck("9010", TermComponentType.PRINCIPAL, 100000),
                new LoanCodeCheck("3010", TermComponentType.INTEREST, 10000)));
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

    private List<RepayIncomeLoan> repayLoanList(RepayApplyReq applyReq, RepaySceneEnum sceneEnum, Map<String, RepaySceneEnum> map) {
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
            return incomeLoan;
        }).collect(Collectors.toList());
        return incomeLoans;
    }

    @Override
    protected void mock() {
        Mockito.when(parameterGatewayProxy.getAccountConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildAccountConfig(Indicator.N));
        Mockito.when(parameterGatewayProxy.getLendConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildLendConfig());
        Mockito.when(parameterGatewayProxy.getRepayConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildRepayConfig());
        repayConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
        accountConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
    }
}

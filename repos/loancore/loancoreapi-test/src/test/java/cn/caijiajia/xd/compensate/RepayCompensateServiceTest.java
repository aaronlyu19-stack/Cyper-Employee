package cn.caijiajia.xd.compensate;

import cn.caijiajia.ConfigMockUtil;
import cn.caijiajia.DataFileUtil;
import cn.caijiajia.LoanCheckData;
import cn.caijiajia.LoanCodeCheck;
import cn.caijiajia.loancore.common.req.*;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermBO;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.mapper.RepayMapper;
import cn.caijiajia.loancore.component.processor.account.AccountConfigProcessor;
import cn.caijiajia.loancore.component.processor.repay.RepayConfigProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContext;
import cn.caijiajia.loancore.component.service.repay.RepayService;
import cn.caijiajia.loancore.dal.dao.ITermDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.domain.TermLogDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import cn.caijiajia.xd.XdBaseTest;
import cn.caijiajia.xd.XdDaoTestExtService;
import com.alibaba.fastjson.JSON;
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
import java.util.stream.Collectors;

public class RepayCompensateServiceTest extends XdBaseTest {
    @Autowired
    private RepayService repayService;
    @MockBean
    private DailyRepositoryProxy dailyRepositoryProxy;
    @MockBean
    private ParameterGatewayProxy parameterGatewayProxy;
    @Autowired
    private RepayConfigProcessor repayConfigProcessor;
    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private XdDaoTestExtService daoTestExtService;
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

    @Test(expected = Exception.class)
    public void compensateFail() {
        Pair<LoanDO, RepayApplyReq> pair = initAndMock("case1");
        RepayApplyReq trialReq = pair.getRight();

        final RepayBO repayBO = RepayMapper.INSTANCE.convertRepay(trialReq);


        RepayIncomeContext repayIncomeContext = repayService.compensateRepayIncome(repayBO);
        Assert.assertNotNull(repayIncomeContext);
        ITermDao dao = daoFactory.getDao(ITermDao.class);
        List<String> termIds = trialReq.getRepayLoanList().stream().flatMap(it -> it.getRepayTermList().stream()).map(RepayTerm::getTermId).collect(Collectors.toList());
        List<TermDO> termList = dao.findTermList(trialReq.getUid(), termIds);
        termList.forEach(it -> Assert.assertEquals(it.getCompensated(), CompensateStatus.Y));
    }

    @Test
    public void compensate() {
        /**
         * 单订单 单扣款单 单分期还款
         */
        Pair<LoanDO, RepayApplyReq> pair = initAndMock("case1");
        RepayApplyReq trialReq = pair.getRight();

        RepayIncomeReq incomeReq = new RepayIncomeReq();
        incomeReq.setUid(trialReq.getUid());
        incomeReq.setRepaySerialNo(trialReq.getRepaySerialNo());
        incomeReq.setRepayIncomeLoanList(repayLoanList(trialReq, RepaySceneEnum.DUE_REPAY, null));
        incomeReq.setDeductDetailList(Lists.newArrayList(deductInfo("d1", 110000, 0)));

        final RepayBO incomeBo = RepayMapper.INSTANCE.convertRepay(incomeReq);
        incomeBo.setDeductType(DeductType.OFFLINE_REPAY);
        incomeBo.setRepayAmount(100000);
        incomeBo.setRepayDay(LocalDate.of(2024,11,14));
        incomeBo.setRepaySerialNo(trialReq.getRepaySerialNo());
        RepayLoanBO repayLoanBO = incomeBo.getRepayLoanList().get(0);
        RepayTermBO repayTermBO = repayLoanBO.getRepayTermList().get(0);
        repayTermBO.setTermNo(2);

        RepayIncomeContext repayIncomeContext = repayService.compensateRepayIncome(incomeBo);
        Assert.assertNotNull(repayIncomeContext);


        LoanCheckData uid001 = daoTestExtService.findLoanCheckData("uid111");
        Assert.assertNotNull(uid001);
        TermDO bt00102 = uid001.termMap.get("BT00102");
        Assert.assertEquals(CompensateStatus.Y, bt00102.getCompensated());

        TermLogDO termLogDO = uid001.termLogDOMap.get("d1").get("BT00102");
        Assert.assertEquals(CompensateStatus.Y, termLogDO.getPostTermCompensatory());
        Assert.assertEquals(CompensateStatus.N, termLogDO.getPreTermCompensatory());

        uid001.checkTerm("BT00102",2,TermStatus.S,100000,10000,0,0,100000,10000);
        uid001.checkTermLog("BT00102",2,"d1",TermStatus.S,100000,10000,0,0,100000,10000);
        uid001.checkLoanCode("BT00102",2,Lists.newArrayList(new LoanCodeCheck("9040",TermComponentType.PRINCIPAL,100000),
                new LoanCodeCheck("9040",TermComponentType.INTEREST,10000)));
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

    @Test
    public void jsonReq() {
        RepayApplyReq req = new RepayApplyReq()
                .setRepaySerialNo(SimpleUUIDUtils.generator())
                .setUid("U001")
                .setDeductType("MANUAL_REPAY")
                .setRepayLoanList(Lists.newArrayList(buildRepayLoan()));
        System.out.println(JSON.toJSONString(req));

    }

    private RepayLoan buildRepayLoan() {
        RepayLoan loan = new RepayLoan();
        loan.setBillNo("BT001");
        loan.setRepayTermList(Lists.newArrayList(new RepayTerm().setTermId("BT00101")));
        return loan;
    }


    @Test
    public void testJson() {
        System.out.println(JSON.toJSONString(buildTerm()));
    }


    private TermDO buildTerm() {
        TermDO termDO = new TermDO();
        termDO.setTermId("123");
        termDO.setOrg("testOrg");
        termDO.setLoanRegId("regId");
        termDO.setCustId("custId");
        termDO.setLoanAcctNo("acctNo");
        termDO.setUid("uid");
        termDO.setStmtNo("stmtNo");
        termDO.setBillNo("billNo");
        termDO.setProductCd("productCd");
        termDO.setProductSubCd("productSubCd");
        termDO.setTermNo(1);
        termDO.setPmtDueDate(LocalDate.of(2023, 1, 1));
        termDO.setGraceDate(LocalDate.of(2023, 1, 2));
        termDO.setTermStatus(TermStatus.A);
        termDO.setAgeCd("ageCd");
        termDO.setDueBal(1000);
        termDO.setOrigSchdPrin(500);
        termDO.setOrigSchdInt(300);
        termDO.setOrigSchdGuarFee(100);
        termDO.setOrigSchdPen(50);
        termDO.setOrigSchdComp(20);
        termDO.setOrigSchdLateFee(30);
        termDO.setOrigSchdPreFee(40);
        termDO.setOrigLoanAmt(2000);
        termDO.setOrigSchdAmt(1500);
        termDO.setSchdPrin(500);
        termDO.setSchdInt(300);
        termDO.setSchdGuaranteeFee(100);
        termDO.setSchdAmt(900);
        termDO.setCtdPrin(400);
        termDO.setCtdInt(200);
        termDO.setCtdPen(50);
        termDO.setCtdComp(20);
        termDO.setCtdLateFee(30);
        termDO.setCtdGuaranteeFee(10);
        termDO.setAcruInt(200);
        termDO.setAcruPen(50);
        termDO.setCoupPrin(400);
        termDO.setCoupInt(200);
        termDO.setCoupGuarFee(10);
        termDO.setCoupAmt(610);
        termDO.setTotInt(500);
        termDO.setTotPen(50);
        termDO.setTotComp(20);
        termDO.setTotLateFee(30);
        termDO.setAcctingInt(200);
        termDO.setAcctingPen(50);
        termDO.setSetupDate(LocalDate.of(2023, 1, 1));
        termDO.setPaidOutDate(LocalDate.of(2023, 1, 2));
        termDO.setPaidOutTime(LocalDateTime.of(2023, 1, 2, 10, 30));
        termDO.setIntRate(BigDecimal.valueOf(0.05));
        termDO.setPenRate(BigDecimal.valueOf(0.01));
        termDO.setCompRate(BigDecimal.valueOf(0.005));
        termDO.setAdjPrin(400);
        termDO.setAdjInt(200);
        termDO.setAdjGuarFee(10);
        termDO.setAdjPen(50);
        termDO.setAdjComp(20);
        termDO.setAdjLateFee(30);
        termDO.setAdjPreFee(40);
        termDO.setAdjAmt(750);
        termDO.setSchdTotalPrin(500);
        termDO.setSchdTotalInt(300);
        termDO.setSchdTotalGuarFee(100);
        termDO.setSchdTotalPen(50);
        termDO.setSchdTotalComp(20);
        termDO.setSchdTotalLateFee(30);
        termDO.setSchdTotalPreFee(40);
        termDO.setPaidPrin(400);
        termDO.setPaidInt(200);
        termDO.setPaidPen(50);
        termDO.setPaidLateFee(30);
        termDO.setPaidComp(20);
        termDO.setPaidGuaranteeFee(10);
        termDO.setPaidPreFee(40);
        termDO.setUnpaidPrin(100);
        termDO.setUnpaidInt(100);
        termDO.setUnpaidPen(0);
        termDO.setUnpaidLateFee(0);
        termDO.setUnpaidComp(0);
        termDO.setUnpaidPreFee(0);
        termDO.setDeductType("deductType");
        termDO.setOverdueStage(OverDueStage.M0);
        termDO.setHstMaxOverdueStage(OverDueStage.M0);
        termDO.setOverdueDays(1);
        termDO.setHstMaxOverdueDays(2);
        termDO.setTermDealType(TermDealType.S);
        termDO.setRefundInt(200);
        termDO.setRefundPrin(400);
        termDO.setRefundGuarFee(10);
        termDO.setReturnDepositBal(50);
        termDO.setPayFlag(Indicator.N);
        termDO.setFund("fund");
        termDO.setAssetId("assetId");
        termDO.setSchdTotalAmt(1500);
        termDO.setPaidAmt(750);
        termDO.setUnpaidAmt(750);
        termDO.setCompensated(CompensateStatus.N);
        termDO.setOutAccount(Indicator.N);
        return termDO;
    }

    @Override
    protected void mock() {
        Mockito.when(parameterGatewayProxy.getAccountConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildAccountConfig(Indicator.N));
        Mockito.when(parameterGatewayProxy.getLendConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildLendConfig());
        Mockito.when(parameterGatewayProxy.getRepayConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildRepayConfig());
        Mockito.when(dailyRepositoryProxy.querySystemStatus()).thenAnswer(it -> new SystemStatusDO().setBusinessDate(LocalDate.now()).setOrg("XXX").setProcessDate(LocalDate.now()));
        repayConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
        accountConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
    }
}

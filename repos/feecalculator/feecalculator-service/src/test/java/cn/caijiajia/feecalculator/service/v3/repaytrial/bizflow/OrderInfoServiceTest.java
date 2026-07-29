package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow;

import cn.caijiajia.feecalculator.common.bo.config.CustomerIncomeConfig;
import cn.caijiajia.feecalculator.common.bo.config.TacEarlySettleConfig;
import cn.caijiajia.feecalculator.common.constant.*;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BizFlowRepaymentTrialBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.OrderConfigsBo;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentPlanResult;
import cn.caijiajia.feecalculator.service.CommonBaseTest;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.FeatureHubClient;
import cn.caijiajia.feecalculator.service.OrderInfoService;
import cn.caijiajia.fundconfig.common.constant.accountprocess.SettlementAdvanceTypeEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.lendrule.RepayPlanConfig;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.productconfig.common.bo.OrderedItem;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.ImmutableMap;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.*;

public class OrderInfoServiceTest extends CommonBaseTest {

    @InjectMocks
    private OrderInfoService orderInfoService;
    @Mock
    private FeatureHubClient featureHubClient;
    @Mock
    private Configs configs;

    @InjectMocks
    private DeductService deductService;

    public static final String PATH = "repay_order";


    @Test
    public void queryOrderByStmtNo() {
    }

    @Test
    public void queryOrderInfoByOrder() {
    }

    @Test
    public void tnqBillByBillNos() {
    }

    @Test
    public void componentConvert() {
        assertEquals(ComponentsEnum.PRINCIPAL, orderInfoService.componentConvert("PRINCIPAL"));
        assertEquals(ComponentsEnum.FEE, orderInfoService.componentConvert("INTEREST"));
        assertEquals(ComponentsEnum.WARRANTY_FEE, orderInfoService.componentConvert("GUARANTEE_FEE"));
        assertEquals(ComponentsEnum.LATE_FEE, orderInfoService.componentConvert("LATE_FEE"));
        assertEquals(ComponentsEnum.INTEREST, orderInfoService.componentConvert("PENALTY"));
        assertEquals(ComponentsEnum.COMPOUND_INTEREST, orderInfoService.componentConvert("COMPOUND"));
        assertEquals(ComponentsEnum.EARLY_SETTLE_FEE, orderInfoService.componentConvert("ADV_SETTLE_FEE"));
    }

    @Test
    public void subComponentConvert() {
        assertEquals(SubComponentsEnum.WARRANTY_FEE_IN,
                orderInfoService.subComponentConvert("GUARANTEE_FEE_IN"));
        assertEquals(SubComponentsEnum.WARRANTY_FEE_OUT,
                orderInfoService.subComponentConvert("GUARANTEE_FEE_OUT"));
    }

    @Test
    public void getOrderCapitalIrr() {
        LendRule lendRule = LendRule.builder()
                .repayPlanConfig(RepayPlanConfig.builder().containWarrantyFee(false).build())
                .build();
        BigDecimal rate = orderInfoService.getOrderCapitalIrr(lendRule, BigDecimal.valueOf(0.08), BigDecimal.valueOf(0.35));
        assertEquals(rate, BigDecimal.valueOf(0.35));
    }

    @Test
    public void getEarlySettleFeeRule() {
        Mockito.when(featureHubClient.getValue(Mockito.anyString())).thenReturn("1");
        Mockito.when(configs.getTacEarlySettleConfig()).thenReturn(JSONObject.parseObject("{\"featureKey\":\"off_usr_grp_ds_fst_lon_val\",\"idType\":\"UID\",\"tacEarlySettleFlag\":\"1\",\"tacOpenSwitch\":\"0\",\"grayUids\":[\"0\"],\"queryTacFeatureLog\":true}\n", TacEarlySettleConfig.class));
        assertEquals(EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_TAC,
                orderInfoService.getEarlySettleFeeRule(null, "0asd12easda"));
    }

    @Test
    public void getEarlySettleRule() {
        assertEquals(EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_DAY,
                orderInfoService.getEarlySettleRule("CASH_ANY_REPAY",null,null,null));

    }

    @Test
    public void getEarlySettleJudgeType() {
        assertEquals(EarlySettleJudgeTypeEnum.ALL,
                orderInfoService.getEarlySettleJudgeType(null));
        assertEquals(EarlySettleJudgeTypeEnum.PRINCIPAL_AND_FEE,
                orderInfoService.getEarlySettleJudgeType(AccountingProcess.builder()
                        .earlySettleFeeConfig(AccountingProcess.EarlySettleFeeConfig.builder()
                                .settlementType(SettlementAdvanceTypeEnum.PRINCIPLE_FEE_SETTLE).build()
                        )
                        .build()));
        assertEquals(EarlySettleJudgeTypeEnum.PRINCIPAL_AND_FEE_AND_WARRANTY_IN_SETTLE,
                orderInfoService.getEarlySettleJudgeType(AccountingProcess.builder()
                        .earlySettleFeeConfig(AccountingProcess.EarlySettleFeeConfig.builder()
                                .settlementType(SettlementAdvanceTypeEnum.PRINCIPLE_FEE_IN_GUARANTEE_FEE_SETTLE).build()
                        )
                        .build()));
    }

    @Test
    public void getDefaultIncomeOrder() {
        String defaultIncomeOrderConfig = "";
        List<OrderedItem<ComponentsEnum>> incomeOrder=  JSONObject.parseObject(defaultIncomeOrderConfig, new TypeReference<List<OrderedItem<ComponentsEnum>>>() {});
        System.out.println(JSONObject.toJSONString(incomeOrder));
    }

    @Test
    public void getAllowCouponComponents() {
    }

    @Test
    public void getRepayPlanSortedByRepaymentDate() {
        List<OrderInfoBo> orderInfoBos = Lists.newArrayList();
        OrderInfoBo a = new OrderInfoBo();
        OrderInfoBo b = new OrderInfoBo();
        StagePlanInfoBo aa = StagePlanInfoBo.builder()
                .stagePlanNo("aa")
                .repaymentDate(new Date())
                .build();
        StagePlanInfoBo bb = StagePlanInfoBo.builder()
                .stagePlanNo("bb")
                .repaymentDate(new Date())
                .build();
        StagePlanInfoBo cc = StagePlanInfoBo.builder()
                .stagePlanNo("cc")
                .repaymentDate(new Date())
                .build();
        StagePlanInfoBo dd = StagePlanInfoBo.builder()
                .stagePlanNo("dd")
                .repaymentDate(new Date())
                .build();
        a.setOriginalStagePlanList(Lists.newArrayList(aa, bb));
        a.setRepayStagePlanList(Lists.newArrayList(bb));
        b.setOriginalStagePlanList(Lists.newArrayList(cc, dd));
        b.setRepayStagePlanList(Lists.newArrayList(cc));
        orderInfoBos.add(a);
        orderInfoBos.add(b);
        List<StagePlanInfoBo> stagePlanInfoBoList = orderInfoService.getRepayPlanSortedByRepaymentDate(orderInfoBos);
        assertEquals(2, stagePlanInfoBoList.size());
        assertTrue(stagePlanInfoBoList.contains(bb));
        assertTrue(stagePlanInfoBoList.contains(cc));
    }

    @Test
    public void isDsUid() {
        Mockito.when(featureHubClient.getValue(Mockito.anyString())).thenReturn("1");
        Mockito.when(configs.getTacEarlySettleConfig()).thenReturn(JSONObject.parseObject("{\"featureKey\":\"off_usr_grp_ds_fst_lon_val\",\"idType\":\"UID\",\"tacEarlySettleFlag\":\"1\",\"tacOpenSwitch\":\"0\",\"grayUids\":[\"0\"],\"queryTacFeatureLog\":true}\n", TacEarlySettleConfig.class));
        boolean flag = orderInfoService.isDsUid("024123qwdsa234rewds");
        assertTrue(flag);
        flag = orderInfoService.isDsUid("124123qwdsa234rewds");
        assertFalse(flag);
    }

    @Test
    public void setContractClient() {
    }

    @Test
    public void setTnqBillClientV2() {
    }

    @Test
    public void setStmtQueryClient() {
    }

    @Test
    public void setBankGateWayClient() {
    }

    /**
     * 提前还未来-单期
     * 总4期，第一期内还2
     */
    @Test
    public void calcRepayModel1() {
        Date repayDay = DateTime.of("2024-01-15", "yyyy-MM-dd");
        List<StagePlanInfoBo> repayStagePlanList = Lists.newArrayList(
//                StagePlanInfoBo.builder()
//                        .repaymentDate(DateTime.of("2024-02-15", "yyyy-MM-dd"))
//                        .stageNo(1)
//                        .build(),
                StagePlanInfoBo.builder()
                        .repaymentDate(DateTime.of("2024-03-15", "yyyy-MM-dd"))
                        .stageNo(2)
                        .build()
        );
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = new LoanInfoNewItemFeignV2();
        List<LoanTermNewItemFeignV2> loanTermNewItemFeignV2s = Lists.newArrayList();
        loanInfoNewItemFeignV2.setTermList(loanTermNewItemFeignV2s);
        LoanTermNewItemFeignV2 term1 = new LoanTermNewItemFeignV2();
        term1.setPmtDueDate(DateTime.of("2024-02-15", "yyyy-MM-dd"));
        term1.setTermNo("1");
        LoanTermNewItemFeignV2 term2 = new LoanTermNewItemFeignV2();
        term2.setPmtDueDate(DateTime.of("2024-03-15", "yyyy-MM-dd"));
        term2.setTermNo("2");
        LoanTermNewItemFeignV2 term3 = new LoanTermNewItemFeignV2();
        term3.setPmtDueDate(DateTime.of("2024-04-15", "yyyy-MM-dd"));
        term3.setTermNo("3");
        LoanTermNewItemFeignV2 term4 = new LoanTermNewItemFeignV2();
        term4.setPmtDueDate(DateTime.of("2024-05-15", "yyyy-MM-dd"));
        term4.setTermNo("4");

        loanTermNewItemFeignV2s.add(term1);
        loanTermNewItemFeignV2s.add(term2);
        loanTermNewItemFeignV2s.add(term3);
        RepayTxnModel.RepayPeriod repayPeriod = OrderInfoService.calcRepayPeriod(repayStagePlanList, loanInfoNewItemFeignV2, repayDay);
        assertEquals(repayPeriod,RepayTxnModel.RepayPeriod.AFTER_EARLY);

        RepayTxnModel.RepayCount repayCount = OrderInfoService.calcRepayCount(repayStagePlanList, loanInfoNewItemFeignV2);
        assertEquals(repayCount,RepayTxnModel.RepayCount.SINGLE);

    }

    /**
     * 提前还未来-多期
     * 总4期，第一期内还2、3
     */
    @Test
    public void calcRepayModel2() {
        Date repayDay = DateTime.of("2024-01-15", "yyyy-MM-dd");
        List<StagePlanInfoBo> repayStagePlanList = Lists.newArrayList(
//                StagePlanInfoBo.builder()
//                        .repaymentDate(DateTime.of("2024-02-15", "yyyy-MM-dd"))
//                        .stageNo(1)
//                        .build(),
                StagePlanInfoBo.builder()
                        .repaymentDate(DateTime.of("2024-03-15", "yyyy-MM-dd"))
                        .stageNo(2)
                        .build(),
                StagePlanInfoBo.builder()
                        .repaymentDate(DateTime.of("2024-04-15", "yyyy-MM-dd"))
                        .stageNo(3)
                        .build()
        );
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = new LoanInfoNewItemFeignV2();
        List<LoanTermNewItemFeignV2> loanTermNewItemFeignV2s = Lists.newArrayList();
        loanInfoNewItemFeignV2.setTermList(loanTermNewItemFeignV2s);
        LoanTermNewItemFeignV2 term1 = new LoanTermNewItemFeignV2();
        term1.setPmtDueDate(DateTime.of("2024-02-15", "yyyy-MM-dd"));
        term1.setTermNo("1");
        term1.setTermStatus(TermStatus.U);
        LoanTermNewItemFeignV2 term2 = new LoanTermNewItemFeignV2();
        term2.setPmtDueDate(DateTime.of("2024-03-15", "yyyy-MM-dd"));
        term2.setTermNo("2");
        term2.setTermStatus(TermStatus.U);
        LoanTermNewItemFeignV2 term3 = new LoanTermNewItemFeignV2();
        term3.setPmtDueDate(DateTime.of("2024-04-15", "yyyy-MM-dd"));
        term3.setTermNo("3");
        term3.setTermStatus(TermStatus.U);
        LoanTermNewItemFeignV2 term4 = new LoanTermNewItemFeignV2();
        term4.setPmtDueDate(DateTime.of("2024-05-15", "yyyy-MM-dd"));
        term4.setTermNo("4");
        term4.setTermStatus(TermStatus.U);

        loanTermNewItemFeignV2s.add(term1);
        loanTermNewItemFeignV2s.add(term2);
        loanTermNewItemFeignV2s.add(term3);
        loanTermNewItemFeignV2s.add(term4);
        RepayTxnModel.RepayPeriod repayPeriod = OrderInfoService.calcRepayPeriod(repayStagePlanList, loanInfoNewItemFeignV2, repayDay);
        assertEquals(repayPeriod,RepayTxnModel.RepayPeriod.AFTER_EARLY);

        RepayTxnModel.RepayCount repayCount = OrderInfoService.calcRepayCount(repayStagePlanList, loanInfoNewItemFeignV2);
        assertEquals(repayCount, RepayTxnModel.RepayCount.MULTI);
    }

    /**
     * 提前还未来-结清
     * 总4期，第一期内还2、3、4
     */
    @Test
    public void calcRepayModel3() {
        Date repayDay = DateTime.of("2024-01-15", "yyyy-MM-dd");
        List<StagePlanInfoBo> repayStagePlanList = Lists.newArrayList(
//                StagePlanInfoBo.builder()
//                        .repaymentDate(DateTime.of("2024-02-15", "yyyy-MM-dd"))
//                        .stageNo(1)
//                        .build(),
                StagePlanInfoBo.builder()
                        .repaymentDate(DateTime.of("2024-03-15", "yyyy-MM-dd"))
                        .stageNo(2)
                        .build(),
                StagePlanInfoBo.builder()
                        .repaymentDate(DateTime.of("2024-04-15", "yyyy-MM-dd"))
                        .stageNo(3)
                        .build(),
                StagePlanInfoBo.builder()
                        .repaymentDate(DateTime.of("2024-05-15", "yyyy-MM-dd"))
                        .stageNo(4)
                        .build()
        );
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = new LoanInfoNewItemFeignV2();
        List<LoanTermNewItemFeignV2> loanTermNewItemFeignV2s = Lists.newArrayList();
        loanInfoNewItemFeignV2.setTermList(loanTermNewItemFeignV2s);
        loanInfoNewItemFeignV2.setLoanTerm(4);
        LoanTermNewItemFeignV2 term1 = new LoanTermNewItemFeignV2();
        term1.setPmtDueDate(DateTime.of("2024-02-15", "yyyy-MM-dd"));
        term1.setTermNo("1");
        LoanTermNewItemFeignV2 term2 = new LoanTermNewItemFeignV2();
        term2.setPmtDueDate(DateTime.of("2024-03-15", "yyyy-MM-dd"));
        term2.setTermNo("2");
        LoanTermNewItemFeignV2 term3 = new LoanTermNewItemFeignV2();
        term3.setPmtDueDate(DateTime.of("2024-04-15", "yyyy-MM-dd"));
        term3.setTermNo("3");
        LoanTermNewItemFeignV2 term4 = new LoanTermNewItemFeignV2();
        term4.setPmtDueDate(DateTime.of("2024-05-15", "yyyy-MM-dd"));
        term4.setTermNo("4");

        loanTermNewItemFeignV2s.add(term1);
        loanTermNewItemFeignV2s.add(term2);
        loanTermNewItemFeignV2s.add(term3);
        RepayTxnModel.RepayPeriod repayPeriod = OrderInfoService.calcRepayPeriod(repayStagePlanList, loanInfoNewItemFeignV2, repayDay);
        assertEquals(repayPeriod,RepayTxnModel.RepayPeriod.AFTER_EARLY);

        RepayTxnModel.RepayCount repayCount = OrderInfoService.calcRepayCount(repayStagePlanList, loanInfoNewItemFeignV2);
        assertEquals(repayCount,RepayTxnModel.RepayCount.SETTLE);
    }



    /**
     * 提前还当期-单期
     * 总4期，第一期内还2
     */
    @Test
    public void calcRepayModel4() {
        Date repayDay = DateTime.of("2024-01-15", "yyyy-MM-dd");
        List<StagePlanInfoBo> repayStagePlanList = Lists.newArrayList(
                StagePlanInfoBo.builder()
                        .repaymentDate(DateTime.of("2024-02-15", "yyyy-MM-dd"))
                        .stageNo(1)
                        .build()
//                StagePlanInfoBo.builder()
//                        .repaymentDate(DateTime.of("2024-03-15", "yyyy-MM-dd"))
//                        .stageNo(2)
//                        .build()
        );
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = new LoanInfoNewItemFeignV2();
        List<LoanTermNewItemFeignV2> loanTermNewItemFeignV2s = Lists.newArrayList();
        loanInfoNewItemFeignV2.setTermList(loanTermNewItemFeignV2s);
        LoanTermNewItemFeignV2 term1 = new LoanTermNewItemFeignV2();
        term1.setPmtDueDate(DateTime.of("2024-02-15", "yyyy-MM-dd"));
        term1.setTermNo("1");
        LoanTermNewItemFeignV2 term2 = new LoanTermNewItemFeignV2();
        term2.setPmtDueDate(DateTime.of("2024-03-15", "yyyy-MM-dd"));
        term2.setTermNo("2");
        LoanTermNewItemFeignV2 term3 = new LoanTermNewItemFeignV2();
        term3.setPmtDueDate(DateTime.of("2024-04-15", "yyyy-MM-dd"));
        term3.setTermNo("3");
        LoanTermNewItemFeignV2 term4 = new LoanTermNewItemFeignV2();
        term4.setPmtDueDate(DateTime.of("2024-05-15", "yyyy-MM-dd"));
        term4.setTermNo("4");

        loanTermNewItemFeignV2s.add(term1);
        loanTermNewItemFeignV2s.add(term2);
        loanTermNewItemFeignV2s.add(term3);
        RepayTxnModel.RepayPeriod repayPeriod = OrderInfoService.calcRepayPeriod(repayStagePlanList, loanInfoNewItemFeignV2, repayDay);
        assertEquals(repayPeriod,RepayTxnModel.RepayPeriod.EARLY);

        RepayTxnModel.RepayCount repayCount = OrderInfoService.calcRepayCount(repayStagePlanList, loanInfoNewItemFeignV2);
        assertEquals(repayCount,RepayTxnModel.RepayCount.SINGLE);

    }

    /**
     * 提前还当期-多期
     * 总4期，第一期内还1、2、3
     */
    @Test
    public void calcRepayModel5() {
        Date repayDay = DateTime.of("2024-01-15", "yyyy-MM-dd");
        List<StagePlanInfoBo> repayStagePlanList = Lists.newArrayList(
                StagePlanInfoBo.builder()
                        .repaymentDate(DateTime.of("2024-02-15", "yyyy-MM-dd"))
                        .stageNo(1)
                        .build(),
                StagePlanInfoBo.builder()
                        .repaymentDate(DateTime.of("2024-03-15", "yyyy-MM-dd"))
                        .stageNo(2)
                        .build(),
                StagePlanInfoBo.builder()
                        .repaymentDate(DateTime.of("2024-04-15", "yyyy-MM-dd"))
                        .stageNo(3)
                        .build()
        );
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = new LoanInfoNewItemFeignV2();
        List<LoanTermNewItemFeignV2> loanTermNewItemFeignV2s = Lists.newArrayList();
        loanInfoNewItemFeignV2.setTermList(loanTermNewItemFeignV2s);
        LoanTermNewItemFeignV2 term1 = new LoanTermNewItemFeignV2();
        term1.setPmtDueDate(DateTime.of("2024-02-15", "yyyy-MM-dd"));
        term1.setTermNo("1");
        term1.setTermStatus(TermStatus.U);
        LoanTermNewItemFeignV2 term2 = new LoanTermNewItemFeignV2();
        term2.setPmtDueDate(DateTime.of("2024-03-15", "yyyy-MM-dd"));
        term2.setTermNo("2");
        term2.setTermStatus(TermStatus.U);
        LoanTermNewItemFeignV2 term3 = new LoanTermNewItemFeignV2();
        term3.setPmtDueDate(DateTime.of("2024-04-15", "yyyy-MM-dd"));
        term3.setTermNo("3");
        term3.setTermStatus(TermStatus.U);
        LoanTermNewItemFeignV2 term4 = new LoanTermNewItemFeignV2();
        term4.setPmtDueDate(DateTime.of("2024-05-15", "yyyy-MM-dd"));
        term4.setTermNo("4");
        term4.setTermStatus(TermStatus.U);

        loanTermNewItemFeignV2s.add(term1);
        loanTermNewItemFeignV2s.add(term2);
        loanTermNewItemFeignV2s.add(term3);
        loanTermNewItemFeignV2s.add(term4);
        RepayTxnModel.RepayPeriod repayPeriod = OrderInfoService.calcRepayPeriod(repayStagePlanList, loanInfoNewItemFeignV2, repayDay);
        assertEquals(repayPeriod,RepayTxnModel.RepayPeriod.EARLY);

        RepayTxnModel.RepayCount repayCount = OrderInfoService.calcRepayCount(repayStagePlanList, loanInfoNewItemFeignV2);
        assertEquals(repayCount,RepayTxnModel.RepayCount.MULTI);
    }

    /**
     * 提前还当期-结清
     * 总4期，第一期内还1、2、3、4
     */
    @Test
    public void calcRepayModel6() {
        Date repayDay = DateTime.of("2024-01-15", "yyyy-MM-dd");
        List<StagePlanInfoBo> repayStagePlanList = Lists.newArrayList(
                StagePlanInfoBo.builder()
                        .repaymentDate(DateTime.of("2024-02-15", "yyyy-MM-dd"))
                        .stageNo(1)
                        .build(),
                StagePlanInfoBo.builder()
                        .repaymentDate(DateTime.of("2024-03-15", "yyyy-MM-dd"))
                        .stageNo(2)
                        .build(),
                StagePlanInfoBo.builder()
                        .repaymentDate(DateTime.of("2024-04-15", "yyyy-MM-dd"))
                        .stageNo(3)
                        .build(),
                StagePlanInfoBo.builder()
                        .repaymentDate(DateTime.of("2024-05-15", "yyyy-MM-dd"))
                        .stageNo(4)
                        .build()
        );
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = new LoanInfoNewItemFeignV2();
        List<LoanTermNewItemFeignV2> loanTermNewItemFeignV2s = Lists.newArrayList();
        loanInfoNewItemFeignV2.setTermList(loanTermNewItemFeignV2s);
        loanInfoNewItemFeignV2.setLoanTerm(4);
        LoanTermNewItemFeignV2 term1 = new LoanTermNewItemFeignV2();
        term1.setPmtDueDate(DateTime.of("2024-02-15", "yyyy-MM-dd"));
        term1.setTermNo("1");
        term1.setTermStatus(TermStatus.U);
        LoanTermNewItemFeignV2 term2 = new LoanTermNewItemFeignV2();
        term2.setPmtDueDate(DateTime.of("2024-03-15", "yyyy-MM-dd"));
        term2.setTermNo("2");
        term2.setTermStatus(TermStatus.U);
        LoanTermNewItemFeignV2 term3 = new LoanTermNewItemFeignV2();
        term3.setPmtDueDate(DateTime.of("2024-04-15", "yyyy-MM-dd"));
        term3.setTermNo("3");
        term3.setTermStatus(TermStatus.U);
        LoanTermNewItemFeignV2 term4 = new LoanTermNewItemFeignV2();
        term4.setPmtDueDate(DateTime.of("2024-05-15", "yyyy-MM-dd"));
        term4.setTermNo("4");
        term4.setTermStatus(TermStatus.U);
        LoanTermNewItemFeignV2 term5 = new LoanTermNewItemFeignV2();
        term5.setPmtDueDate(DateTime.of("2024-06-15", "yyyy-MM-dd"));
        term5.setTermNo("5");
        term5.setTermStatus(TermStatus.S);

        loanTermNewItemFeignV2s.add(term1);
        loanTermNewItemFeignV2s.add(term2);
        loanTermNewItemFeignV2s.add(term3);
        RepayTxnModel.RepayPeriod repayPeriod = OrderInfoService.calcRepayPeriod(repayStagePlanList, loanInfoNewItemFeignV2, repayDay);
        assertEquals(repayPeriod,RepayTxnModel.RepayPeriod.EARLY);

        RepayTxnModel.RepayCount repayCount = OrderInfoService.calcRepayCount(repayStagePlanList, loanInfoNewItemFeignV2);
        assertEquals(repayCount,RepayTxnModel.RepayCount.SETTLE);
    }

    static RepaymentPlanResult result1;
    static RepaymentPlanResult result2;
    static RepaymentPlanResult result3;
    static StagePlanInfoBo origPlan1;
    static StagePlanInfoBo origPlan2;
    static StagePlanInfoBo origPlan3;
    static List<RepaymentPlanResult> repaymentPlanResults = Lists.newArrayList();
    static List<StagePlanInfoBo> originalStagePlanList;

    static {
        AdjustAmountInfoBo adjustAmountInfoBo = AdjustAmountInfoBo.builder().postLeftValue(0).build();
        Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap = ImmutableMap.of(
                ComponentsEnum.FEE, adjustAmountInfoBo,
                ComponentsEnum.WARRANTY_FEE, adjustAmountInfoBo
        );

        result1 = RepaymentPlanResult.builder()
                .adjustAmountInfoBo(adjustAmountInfoBoMap)
                .stageNo(1)
                .stagePlanNo("1")
                .build();
        result2 = RepaymentPlanResult.builder()
                .adjustAmountInfoBo(adjustAmountInfoBoMap)
                .stageNo(2)
                .stagePlanNo("2")
                .build();
        result3 = RepaymentPlanResult.builder()
                .adjustAmountInfoBo(adjustAmountInfoBoMap)
                .stageNo(3)
                .stagePlanNo("3")
                .build();

        origPlan1 = StagePlanInfoBo.builder()
                .stageNo(1)
                .stagePlanNo("1")
                .repaymentDate(DateTime.of("2024-01-20", "yyyy-MM-dd"))
                .build();
        origPlan2 = StagePlanInfoBo.builder()
                .stageNo(2)
                .stagePlanNo("2")
                .repaymentDate(DateTime.of("2024-02-20", "yyyy-MM-dd"))
                .build();
        origPlan3 = StagePlanInfoBo.builder()
                .stageNo(3)
                .stagePlanNo("3")
                .repaymentDate(DateTime.of("2024-03-20", "yyyy-MM-dd"))
                .build();

        originalStagePlanList = Lists.newArrayList(origPlan1, origPlan2, origPlan3);
    }

    @Test
    public void calcSettleFeeDate1() {
        Date repayDate = DateTime.of("2024-01-15", "yyyy-MM-dd");
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setOriginalStagePlanList(originalStagePlanList);
        orderInfoBo.setRepayStagePlanNos(Lists.newArrayList("1","2"));
        Date settleFeeDate = orderInfoService.calcSettleFeeDate(repaymentPlanResults, orderInfoBo, repayDate);
        System.out.println(settleFeeDate);
        assertNull(settleFeeDate);
    }
    @Test
    public void calcSettleFeeDate2() {
        Date repayDate = DateTime.of("2024-01-15", "yyyy-MM-dd");
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setOriginalStagePlanList(originalStagePlanList);
        orderInfoBo.setRepayStagePlanNos(Lists.newArrayList("1","2"));
        orderInfoBo.setLastSettleDate(DateTime.of("2024-03-20", "yyyy-MM-dd"));
        OrderConfigsBo repayTrialOrderConfigs = OrderConfigsBo.builder()
                .earlySettleFeeRule(EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_DAY)
                .earlyRepayRule(EarlyRepayRuleEnum.BY_HIGHEST_IRR.name())
                .earlySettleJudgeTypeEnum(EarlySettleJudgeTypeEnum.PRINCIPAL_AND_FEE)
                .build();
        orderInfoBo.setRepayTrialOrderConfigs(repayTrialOrderConfigs);
        Date settleFeeDate = orderInfoService.calcSettleFeeDate(repaymentPlanResults, orderInfoBo, repayDate);
        System.out.println(settleFeeDate);
        assertEquals(settleFeeDate, orderInfoBo.getLastSettleDate());
    }
    @Test
    public void calcSettleFeeDate3() {
        repaymentPlanResults.clear();
        Date repayDate = DateTime.of("2024-01-15", "yyyy-MM-dd");
        repaymentPlanResults.add(result1);
        repaymentPlanResults.add(result2);
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setOriginalStagePlanList(originalStagePlanList);
        orderInfoBo.setRepayStagePlanNos(Lists.newArrayList("1","2"));
        orderInfoBo.setLastSettleDate(DateTime.of("2024-03-20", "yyyy-MM-dd"));
        Date settleFeeDate = orderInfoService.calcSettleFeeDate(repaymentPlanResults, orderInfoBo, repayDate);
        System.out.println(settleFeeDate);
        assertEquals(settleFeeDate, origPlan2.getRepaymentDate());
    }
    @Test
    public void calcSettleFeeDate4() {
        repaymentPlanResults.clear();
        Date repayDate = DateTime.of("2024-01-15", "yyyy-MM-dd");
        repaymentPlanResults.add(result1);
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setOriginalStagePlanList(originalStagePlanList);
        orderInfoBo.setRepayStagePlanNos(Lists.newArrayList("1","2"));
        orderInfoBo.setLastSettleDate(DateTime.of("2024-03-20", "yyyy-MM-dd"));
        Date settleFeeDate = orderInfoService.calcSettleFeeDate(repaymentPlanResults, orderInfoBo, repayDate);
        System.out.println(settleFeeDate);
        assertEquals(settleFeeDate, origPlan1.getRepaymentDate());
    }
    @Test
    public void calcSettleFeeDate5() {
        repaymentPlanResults.clear();
        Date repayDate = DateTime.of("2024-01-15", "yyyy-MM-dd");
        repaymentPlanResults.add(result1);
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setOriginalStagePlanList(originalStagePlanList);
        orderInfoBo.setRepayStagePlanNos(Lists.newArrayList("1","2"));
        orderInfoBo.setLastSettleDate(DateTime.of("2024-03-20", "yyyy-MM-dd"));
        orderInfoBo.setRepayTrialOrderConfigs(OrderConfigsBo.builder().earlyRepayRule(EarlyRepayRuleEnum.BY_CUST_IRR.name()).build());
        Date settleFeeDate = orderInfoService.calcSettleFeeDate(repaymentPlanResults, orderInfoBo, repayDate);
        System.out.println(settleFeeDate);
        assertEquals(settleFeeDate, repayDate);
    }
    @Test
    public void calcSettleFeeDate6() {
        repaymentPlanResults.clear();
        Date repayDate = DateTime.of("2024-01-15", "yyyy-MM-dd");
        repaymentPlanResults.add(result1);
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setOriginalStagePlanList(originalStagePlanList);
        orderInfoBo.setRepayStagePlanNos(Lists.newArrayList("1","2"));
        orderInfoBo.setLastSettleDate(DateTime.of("2024-03-20", "yyyy-MM-dd"));
        orderInfoBo.setRepayTrialOrderConfigs(OrderConfigsBo.builder().earlyRepayRule(EarlyRepayRuleEnum.BY_HIGHEST_IRR.name()).build());
        Date settleFeeDate = orderInfoService.calcSettleFeeDate(repaymentPlanResults, orderInfoBo, repayDate);
        System.out.println(settleFeeDate);
        assertEquals(settleFeeDate, repayDate);
    }
    @Test
    public void calcSettleFeeDate7() {
        repaymentPlanResults.clear();
        Date repayDate = DateTime.of("2024-01-15", "yyyy-MM-dd");
        repaymentPlanResults.add(result1);
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setOriginalStagePlanList(originalStagePlanList);
        orderInfoBo.setRepayStagePlanNos(Lists.newArrayList("1","2"));
        orderInfoBo.setLastSettleDate(DateTime.of("2024-03-20", "yyyy-MM-dd"));
        orderInfoBo.setRepayTrialOrderConfigs(OrderConfigsBo.builder().earlyRepayRule(EarlyRepayRuleEnum.BY_FULL.name()).build());
        Date settleFeeDate = orderInfoService.calcSettleFeeDate(repaymentPlanResults, orderInfoBo, repayDate);
        System.out.println(settleFeeDate);
        assertEquals(settleFeeDate, origPlan1.getRepaymentDate());
    }
    @Test
    public void calcSettleFeeDate8() {
        repaymentPlanResults.clear();
        Date repayDate = DateTime.of("2024-02-15", "yyyy-MM-dd");
        repaymentPlanResults.add(result1);
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setOriginalStagePlanList(originalStagePlanList);
        orderInfoBo.setRepayStagePlanNos(Lists.newArrayList("1","2"));
        orderInfoBo.setLastSettleDate(DateTime.of("2024-03-20", "yyyy-MM-dd"));
        orderInfoBo.setRepayTrialOrderConfigs(OrderConfigsBo.builder().earlyRepayRule(EarlyRepayRuleEnum.BY_HIGHEST_IRR.name()).build());
        Date settleFeeDate = orderInfoService.calcSettleFeeDate(repaymentPlanResults, orderInfoBo, repayDate);
        System.out.println(settleFeeDate);
        assertEquals(settleFeeDate, origPlan1.getRepaymentDate());
    }
    @Test
    public void calcSettleFeeDate9() {
        repaymentPlanResults.clear();
        Date repayDate = DateTime.of("2024-02-15", "yyyy-MM-dd");
        repaymentPlanResults.add(result1);
        repaymentPlanResults.add(result2);
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setOriginalStagePlanList(originalStagePlanList);
        orderInfoBo.setRepayStagePlanNos(Lists.newArrayList("1","2"));
        orderInfoBo.setLastSettleDate(DateTime.of("2024-03-20", "yyyy-MM-dd"));
        orderInfoBo.setRepayTrialOrderConfigs(OrderConfigsBo.builder().earlyRepayRule(EarlyRepayRuleEnum.BY_HIGHEST_IRR.name()).build());
        Date settleFeeDate = orderInfoService.calcSettleFeeDate(repaymentPlanResults, orderInfoBo, repayDate);
        System.out.println(settleFeeDate);
        assertEquals(settleFeeDate, repayDate);
    }

    @Test
    public void testGetLastTerm_withValidList() {
        // 创建一个含有未结清分期的列表
        List<LoanTermNewItemFeignV2> termList = new ArrayList<>();
        LoanTermNewItemFeignV2 term1 = new LoanTermNewItemFeignV2();
        term1.setTermNo("1");
        term1.setTermStatus(TermStatus.U);
        LoanTermNewItemFeignV2 term2 = new LoanTermNewItemFeignV2();
        term2.setTermNo("2");
        term2.setTermStatus(TermStatus.S);
        LoanTermNewItemFeignV2 term3 = new LoanTermNewItemFeignV2();
        term3.setTermNo("3");
        term3.setTermStatus(TermStatus.U);
        termList.add(term1);
        termList.add(term2);
        termList.add(term3);

        // 执行测试方法
        LoanTermNewItemFeignV2 lastTerm = OrderInfoService.getLastTerm(termList);

        // 验证结果
        assertNotNull(lastTerm);
        assertEquals("3", lastTerm.getTermNo());
        assertEquals(TermStatus.U, lastTerm.getTermStatus());
    }

    /**
     * 包含第9期的案例
     * 由于termNo是String格式，按String排序规则，8、9、10、11 中，最大值为 9，期望最大值实际为11
     */
    @Test
    public void testGetLastTerm_withStringCompare() {
        // 创建一个含有未结清分期的列表
        List<LoanTermNewItemFeignV2> termList = new ArrayList<>();
        LoanTermNewItemFeignV2 term1 = new LoanTermNewItemFeignV2();
        term1.setTermNo("8");
        term1.setTermStatus(TermStatus.U);
        LoanTermNewItemFeignV2 term2 = new LoanTermNewItemFeignV2();
        term2.setTermNo("9");
        term2.setTermStatus(TermStatus.U);
        LoanTermNewItemFeignV2 term3 = new LoanTermNewItemFeignV2();
        term3.setTermNo("10");
        term3.setTermStatus(TermStatus.U);
        LoanTermNewItemFeignV2 term4 = new LoanTermNewItemFeignV2();
        term4.setTermNo("11");
        term4.setTermStatus(TermStatus.U);
        termList.add(term1);
        termList.add(term2);
        termList.add(term3);
        termList.add(term4);

        // 执行测试方法
        LoanTermNewItemFeignV2 lastTerm = OrderInfoService.getLastTerm(termList);

        // 验证结果
        assertNotNull(lastTerm);
        assertEquals("11", lastTerm.getTermNo());
        assertEquals(TermStatus.U, lastTerm.getTermStatus());
    }

    @Test(expected = CjjServerException.class)
    public void testGetLastTerm_withEmptyList() {
        // 创建一个空列表
        List<LoanTermNewItemFeignV2> termList = new ArrayList<>();
        // 执行测试方法并验证期望的异常被抛出
        OrderInfoService.getLastTerm(termList);
        Assert.fail();
    }

    @Test(expected = CjjServerException.class)
    public void testGetLastTerm_withAllPaidList() {
        // 创建一个所有分期都已结清的列表
        List<LoanTermNewItemFeignV2> termList = new ArrayList<>();
        LoanTermNewItemFeignV2 term1 = new LoanTermNewItemFeignV2();
        term1.setTermNo("1");
        term1.setTermStatus(TermStatus.S);
        LoanTermNewItemFeignV2 term2 = new LoanTermNewItemFeignV2();
        term2.setTermNo("2");
        term2.setTermStatus(TermStatus.S);
        termList.add(term1);
        termList.add(term2);

        // 执行测试方法并验证期望的异常被抛出
        OrderInfoService.getLastTerm(termList);
        Assert.fail();
    }

    /**
     * 灵活还款订单试算金额不增加
     */
    @Test
    public void testEnhanceOrderAmount() {
        Mockito.when(configs.getRepayTrialByOrderAmountSwitch()).thenReturn(true);
        // 创建一个含有未结清分期的列表
        BizFlowRepaymentTrialBo bizFlowRepaymentTrialBo = loadTestObj(PATH, "enhance_stage_1.json", BizFlowRepaymentTrialBo.class);
        // 执行测试方法
        int amount = deductService.enhanceOrderAmount(bizFlowRepaymentTrialBo, 1000);
        // 验证结果
        assertEquals(1000, amount);
        assertEquals(1000, bizFlowRepaymentTrialBo.getRepayAmount().intValue());
    }

    /**
     * 非灵活还款订单试算金额增加
     */
    @Test
    public void testEnhanceOrderAmount2() {
        Mockito.when(configs.getRepayTrialByOrderAmountSwitch()).thenReturn(true);
        // 创建一个含有未结清分期的列表
        BizFlowRepaymentTrialBo bizFlowRepaymentTrialBo = loadTestObj(PATH, "enhance_stage_2.json", BizFlowRepaymentTrialBo.class);
        // 执行测试方法
        int amount = deductService.enhanceOrderAmount(bizFlowRepaymentTrialBo, 100000);
        // 验证结果
        assertEquals(400000, amount);
        assertEquals(400000, bizFlowRepaymentTrialBo.getRepayAmount().intValue());
    }

    /**
     * 到期还多期
     */
    @Test
    public void testCalcPlanRepayScene1() {
        // 准备测试数据
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        Date repayDate = new Date();
        orderInfoBo.setOriginalStagePlanList(Lists.newArrayList(
                StagePlanInfoBo.builder().stageNo(1).stagePlanNo("1").repaymentDate(DateUtil.offsetMonth(repayDate,-1).toJdkDate()).build(),
                StagePlanInfoBo.builder().stageNo(2).stagePlanNo("2").repaymentDate(DateUtil.offsetMonth(repayDate,0).toJdkDate()).build(),
                StagePlanInfoBo.builder().stageNo(3).stagePlanNo("3").repaymentDate(DateUtil.offsetMonth(repayDate,1).toJdkDate()).build(),
                StagePlanInfoBo.builder().stageNo(4).stagePlanNo("4").repaymentDate(DateUtil.offsetMonth(repayDate,2).toJdkDate()).build(),
                StagePlanInfoBo.builder().stageNo(5).stagePlanNo("5").repaymentDate(DateUtil.offsetMonth(repayDate,3).toJdkDate()).build(),
                StagePlanInfoBo.builder().stageNo(6).stagePlanNo("6").repaymentDate(DateUtil.offsetMonth(repayDate,4).toJdkDate()).build()
        ));
        orderInfoBo.setRepayTrialOrderConfigs(new OrderConfigsBo());
        orderInfoBo.setTotalStage(orderInfoBo.getOriginalStagePlanList().size());

        orderInfoBo.setRepayStagePlanNos(Lists.newArrayList("2","3","4"));
        List<StagePlanInfoBo> repayStagePlans = orderInfoBo.getRepayStagePlanList();

        // 调用待测试方法
//        OrderInfoService.calcPlanRepayScene(orderInfoBo.getRepayStagePlanList(), orderInfoBo.getOriginalStagePlanList(), orderInfoBo.getTotalStage(), repayDate);
        OrderInfoService.buildRepayTxnModel(orderInfoBo, repayDate);
        // 分期还款模式计算
        OrderInfoService.calcPlanRepayScene(orderInfoBo.getRepayStagePlanList(), orderInfoBo.getOriginalStagePlanList(),orderInfoBo.getTotalStage(), repayDate);
        // 验证结果
        // 验证订单维度还款模式
        Assert.assertEquals(orderInfoBo.getRepayTxnModel(),RepayTxnModel.REPAY_DAY_MULTI_FULL);
        // 验证逾期分期
        Assert.assertTrue(repayStagePlans.stream()
                .noneMatch(plan -> RepaySceneEnum.OVERDUE_REPAY.equals(plan.getRepayScene())));

        // 验证提前结清
        Assert.assertTrue(repayStagePlans.stream()
                .noneMatch(plan -> RepaySceneEnum.EARLY_SETTLE.equals(plan.getRepayScene())));

        // 验证当期还款
        Assert.assertTrue(repayStagePlans.stream()
                .anyMatch(plan -> plan.getRepaymentDate().equals(repayDate) &&
                        RepaySceneEnum.DUE_REPAY.equals(plan.getRepayScene())));

        // 验证提前还款
        Assert.assertTrue(repayStagePlans.stream()
                .anyMatch(plan -> plan.getRepaymentDate().after(repayDate) &&
                        RepaySceneEnum.AFTER_EARLY_REPAY.equals(plan.getRepayScene()))
        );
        // 验证未来期还款
        Assert.assertTrue(repayStagePlans.stream()
                .anyMatch(plan -> plan.getRepaymentDate().after(repayDate) &&
                        RepaySceneEnum.EARLY_REPAY.equals(plan.getRepayScene()))
        );
    }

    /**
     * 到期提前结清
     */
    @Test
    public void testCalcPlanRepayScene2() {
        // 准备测试数据
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        Date repayDate = new Date();
        orderInfoBo.setOriginalStagePlanList(Lists.newArrayList(
                StagePlanInfoBo.builder().stageNo(1).stagePlanNo("1").repaymentDate(DateUtil.offsetMonth(repayDate,-1).toJdkDate()).build(),
                StagePlanInfoBo.builder().stageNo(2).stagePlanNo("2").repaymentDate(DateUtil.offsetMonth(repayDate,0).toJdkDate()).build(),
                StagePlanInfoBo.builder().stageNo(3).stagePlanNo("3").repaymentDate(DateUtil.offsetMonth(repayDate,1).toJdkDate()).build(),
                StagePlanInfoBo.builder().stageNo(4).stagePlanNo("4").repaymentDate(DateUtil.offsetMonth(repayDate,2).toJdkDate()).build(),
                StagePlanInfoBo.builder().stageNo(5).stagePlanNo("5").repaymentDate(DateUtil.offsetMonth(repayDate,3).toJdkDate()).build(),
                StagePlanInfoBo.builder().stageNo(6).stagePlanNo("6").repaymentDate(DateUtil.offsetMonth(repayDate,4).toJdkDate()).build()
        ));
        orderInfoBo.setRepayTrialOrderConfigs(new OrderConfigsBo());
        orderInfoBo.setTotalStage(orderInfoBo.getOriginalStagePlanList().size());

        orderInfoBo.setRepayStagePlanNos(Lists.newArrayList("2","3","4","5","6"));
        List<StagePlanInfoBo> repayStagePlans = orderInfoBo.getRepayStagePlanList();

        // 调用待测试方法
        OrderInfoService.buildRepayTxnModel(orderInfoBo, repayDate);
        // 分期还款模式计算
        OrderInfoService.calcPlanRepayScene(orderInfoBo.getRepayStagePlanList(), orderInfoBo.getOriginalStagePlanList(),orderInfoBo.getTotalStage(), repayDate);
        // 验证结果
        // 验证订单维度还款模式
        Assert.assertEquals(orderInfoBo.getRepayTxnModel(),RepayTxnModel.REPAY_DAY_SETTLE_FULL);
        // 验证逾期分期
        Assert.assertTrue(repayStagePlans.stream()
                .noneMatch(plan -> RepaySceneEnum.OVERDUE_REPAY.equals(plan.getRepayScene())));

        // 验证提前结清
        Assert.assertTrue(repayStagePlans.stream()
                .anyMatch(plan -> RepaySceneEnum.EARLY_SETTLE.equals(plan.getRepayScene())));

        // 验证当期还款
        Assert.assertTrue(repayStagePlans.stream()
                .noneMatch(plan -> plan.getRepaymentDate().equals(repayDate) &&
                        RepaySceneEnum.DUE_REPAY.equals(plan.getRepayScene())));

        // 验证提前还款
        Assert.assertTrue(repayStagePlans.stream()
                .noneMatch(plan -> plan.getRepaymentDate().after(repayDate) &&
                        RepaySceneEnum.AFTER_EARLY_REPAY.equals(plan.getRepayScene()))
        );
        // 验证未来期还款
        Assert.assertTrue(repayStagePlans.stream()
                .noneMatch(plan -> plan.getRepaymentDate().after(repayDate) &&
                        RepaySceneEnum.EARLY_REPAY.equals(plan.getRepayScene()))
        );
    }

    /**
     * 逾期期提前结清
     */
    @Test
    public void testCalcPlanRepayScene3() {
        // 准备测试数据
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        Date repayDate = new Date();
        orderInfoBo.setOriginalStagePlanList(Lists.newArrayList(
                StagePlanInfoBo.builder().stageNo(1).stagePlanNo("1").repaymentDate(DateUtil.offsetMonth(repayDate,-1).toJdkDate()).build(),
                StagePlanInfoBo.builder().stageNo(2).stagePlanNo("2").repaymentDate(DateUtil.offsetMonth(repayDate,0).toJdkDate()).build(),
                StagePlanInfoBo.builder().stageNo(3).stagePlanNo("3").repaymentDate(DateUtil.offsetMonth(repayDate,1).toJdkDate()).build(),
                StagePlanInfoBo.builder().stageNo(4).stagePlanNo("4").repaymentDate(DateUtil.offsetMonth(repayDate,2).toJdkDate()).build(),
                StagePlanInfoBo.builder().stageNo(5).stagePlanNo("5").repaymentDate(DateUtil.offsetMonth(repayDate,3).toJdkDate()).build(),
                StagePlanInfoBo.builder().stageNo(6).stagePlanNo("6").repaymentDate(DateUtil.offsetMonth(repayDate,4).toJdkDate()).build()
        ));
        orderInfoBo.setRepayTrialOrderConfigs(new OrderConfigsBo());
        orderInfoBo.setTotalStage(orderInfoBo.getOriginalStagePlanList().size());

        orderInfoBo.setRepayStagePlanNos(Lists.newArrayList("1","2","3","4","5","6"));
        List<StagePlanInfoBo> repayStagePlans = orderInfoBo.getRepayStagePlanList();

        // 调用待测试方法
        OrderInfoService.buildRepayTxnModel(orderInfoBo, repayDate);
        // 分期还款模式计算
        OrderInfoService.calcPlanRepayScene(orderInfoBo.getRepayStagePlanList(), orderInfoBo.getOriginalStagePlanList(),orderInfoBo.getTotalStage(), repayDate);
        // 验证结果
        // 验证订单维度还款模式
        Assert.assertEquals(orderInfoBo.getRepayTxnModel(),RepayTxnModel.OVERDUE_EARLY_SETTLE_FULL);
        // 验证逾期分期
        Assert.assertTrue(repayStagePlans.stream()
                .anyMatch(plan -> RepaySceneEnum.OVERDUE_REPAY.equals(plan.getRepayScene())));

        // 验证提前结清
        Assert.assertTrue(repayStagePlans.stream()
                .anyMatch(plan -> RepaySceneEnum.EARLY_SETTLE.equals(plan.getRepayScene())));

        // 验证当期还款
        Assert.assertTrue(repayStagePlans.stream()
                .noneMatch(plan -> plan.getRepaymentDate().equals(repayDate) &&
                        RepaySceneEnum.DUE_REPAY.equals(plan.getRepayScene())));

        // 验证提前还款
        Assert.assertTrue(repayStagePlans.stream()
                .noneMatch(plan -> plan.getRepaymentDate().after(repayDate) &&
                        RepaySceneEnum.AFTER_EARLY_REPAY.equals(plan.getRepayScene()))
        );
        // 验证未来期还款
        Assert.assertTrue(repayStagePlans.stream()
                .noneMatch(plan -> plan.getRepaymentDate().after(repayDate) &&
                        RepaySceneEnum.EARLY_REPAY.equals(plan.getRepayScene()))
        );
    }

    /**
     * 逾期到期还多期
     */
    @Test
    public void testCalcPlanRepayScene4() {
        // 准备测试数据
        OrderInfoBo orderInfoBo = new OrderInfoBo();
        Date repayDate = new Date();
        orderInfoBo.setOriginalStagePlanList(Lists.newArrayList(
                StagePlanInfoBo.builder().stageNo(1).stagePlanNo("1").repaymentDate(DateUtil.offsetMonth(repayDate,-1).toJdkDate()).build(),
                StagePlanInfoBo.builder().stageNo(2).stagePlanNo("2").repaymentDate(DateUtil.offsetMonth(repayDate,0).toJdkDate()).build(),
                StagePlanInfoBo.builder().stageNo(3).stagePlanNo("3").repaymentDate(DateUtil.offsetMonth(repayDate,1).toJdkDate()).build(),
                StagePlanInfoBo.builder().stageNo(4).stagePlanNo("4").repaymentDate(DateUtil.offsetMonth(repayDate,2).toJdkDate()).build(),
                StagePlanInfoBo.builder().stageNo(5).stagePlanNo("5").repaymentDate(DateUtil.offsetMonth(repayDate,3).toJdkDate()).build(),
                StagePlanInfoBo.builder().stageNo(6).stagePlanNo("6").repaymentDate(DateUtil.offsetMonth(repayDate,4).toJdkDate()).build()
        ));
        orderInfoBo.setRepayTrialOrderConfigs(new OrderConfigsBo());
        orderInfoBo.setTotalStage(orderInfoBo.getOriginalStagePlanList().size());

        orderInfoBo.setRepayStagePlanNos(Lists.newArrayList("1","2","3","4"));
        List<StagePlanInfoBo> repayStagePlans = orderInfoBo.getRepayStagePlanList();

        // 调用待测试方法
        OrderInfoService.buildRepayTxnModel(orderInfoBo, repayDate);
        // 分期还款模式计算
        OrderInfoService.calcPlanRepayScene(orderInfoBo.getRepayStagePlanList(), orderInfoBo.getOriginalStagePlanList(),orderInfoBo.getTotalStage(), repayDate);
        // 验证结果
        // 验证订单维度还款模式
        Assert.assertEquals(orderInfoBo.getRepayTxnModel(),RepayTxnModel.OVERDUE_EARLY_MULTI_FULL);
        // 验证逾期分期
        Assert.assertTrue(repayStagePlans.stream()
                .anyMatch(plan -> RepaySceneEnum.OVERDUE_REPAY.equals(plan.getRepayScene())));

        // 验证提前结清
        Assert.assertTrue(repayStagePlans.stream()
                .noneMatch(plan -> RepaySceneEnum.EARLY_SETTLE.equals(plan.getRepayScene())));

        // 验证当期还款
        Assert.assertTrue(repayStagePlans.stream()
                .anyMatch(plan -> plan.getRepaymentDate().equals(repayDate) &&
                        RepaySceneEnum.DUE_REPAY.equals(plan.getRepayScene())));

        // 验证提前还款
        Assert.assertTrue(repayStagePlans.stream()
                .anyMatch(plan -> plan.getRepaymentDate().after(repayDate) &&
                        RepaySceneEnum.AFTER_EARLY_REPAY.equals(plan.getRepayScene()))
        );
        // 验证未来期还款
        Assert.assertTrue(repayStagePlans.stream()
                .anyMatch(plan -> plan.getRepaymentDate().after(repayDate) &&
                        RepaySceneEnum.EARLY_REPAY.equals(plan.getRepayScene()))
        );
    }
}
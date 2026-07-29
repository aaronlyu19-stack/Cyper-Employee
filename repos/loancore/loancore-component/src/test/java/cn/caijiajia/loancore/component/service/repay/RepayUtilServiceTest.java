package cn.caijiajia.loancore.component.service.repay;


import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import cn.caijiajia.loancore.common.type.TermStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermRechargeBO;
import cn.caijiajia.loancore.component.bo.sync.SyncTermItemBO;
import cn.caijiajia.loancore.component.service.sync.AdjustUtilService;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import cn.caijiajia.loancore.component.service.query.TermQueryService;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;


public class RepayUtilServiceTest {

    @InjectMocks
    private RepayUtilService repayUtilService;
    @InjectMocks
    private AdjustUtilService adjustUtilService;

    @Mock
    private TermQueryService termQueryService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * TC01: 正常输入，回灌包含所有未还分期
     */
    @Test
    public void testRechargeEarlySettleEnhance_ContainsAllUnpaidTerms() {
        String uid = "testUid";
        String billNo = "bill123";

        TermBO term1 = TermBO.builder().termNo(1).termStatus(TermStatus.U).principal(100).build();
        TermBO term2 = TermBO.builder().termNo(2).termStatus(TermStatus.U).principal(200).build();
        Map<String,List<TermBO>> map = Maps.newHashMap();
        map.put(billNo,  Arrays.asList(term1, term2));
        when(termQueryService.loadTermMap(eq(uid), anyList())).thenReturn(map);

        // 构造回灌数据
        RepayTermRechargeBO bo1 = new RepayTermRechargeBO();
        bo1.setTermNo(1);
        bo1.setPrincipal(100);

        RepayTermRechargeBO bo2 = new RepayTermRechargeBO();
        bo2.setTermNo(2);
        bo2.setPrincipal(200);

        List<SyncTermItemBO> inputList = Lists.newArrayList(bo1, bo2);

        List<SyncTermItemBO> result = adjustUtilService.rechargeEarlySettleEnhance(uid, billNo, inputList);

        assertEquals(inputList, result);
    }

    /**
     * TC02: 正常输入，回灌不包含所有未还分期
     */
    @Test
    public void testRechargeEarlySettleEnhance_NotContainsAllUnpaidTerms() {
        String uid = "testUid";
        String billNo = "bill123";

        TermBO term1 = TermBO.builder().termNo(1).termStatus(TermStatus.U).principal(100).build();
        TermBO term2 = TermBO.builder().termNo(2).termStatus(TermStatus.U).principal(200).build();
        TermBO term3 = TermBO.builder().termNo(3).termStatus(TermStatus.U).principal(300).build();
        Map<String,List<TermBO>> map = Maps.newHashMap();
        map.put(billNo,  Arrays.asList(term1, term2,term3));
        when(termQueryService.loadTermMap(eq(uid), anyList())).thenReturn(map);

        SyncTermItemBO bo1 = new SyncTermItemBO();
        bo1.setTermNo(1);
        bo1.setPrincipal(600);


        List<SyncTermItemBO> inputList = Lists.newArrayList(bo1);

        List<SyncTermItemBO> result = adjustUtilService.rechargeEarlySettleEnhance(uid, billNo, inputList);

        assertEquals(3, result.size());
        assertEquals(Integer.valueOf(1), result.get(0).getTermNo());
        assertEquals(Integer.valueOf(2), result.get(1).getTermNo());
        assertEquals(Integer.valueOf(3), result.get(2).getTermNo());
        assertEquals(Integer.valueOf(0), result.get(1).getPrincipal());
        assertEquals(Integer.valueOf(0), result.get(2).getPrincipal());
    }

    /**
     * TC03: 回灌本金总额不等于未还本金总额
     */
    @Test(expected = LoanBizException.class)
    public void testRechargeEarlySettleEnhance_UnpaidNotEqualRecharge() {
        String uid = "testUid";
        String billNo = "bill123";

        TermBO term1 = TermBO.builder().termNo(1).termStatus(TermStatus.U).principal(100).build();
        TermBO term2 = TermBO.builder().termNo(2).termStatus(TermStatus.U).principal(200).build();
        Map<String,List<TermBO>> map = Maps.newHashMap();
        map.put(billNo,  Arrays.asList(term1, term2));
        when(termQueryService.loadTermMap(eq(uid), anyList())).thenReturn(map);

        RepayTermRechargeBO bo1 = new RepayTermRechargeBO();
        bo1.setTermNo(1);
        bo1.setPrincipal(100);

        RepayTermRechargeBO bo2 = new RepayTermRechargeBO();
        bo2.setTermNo(2);
        bo2.setPrincipal(100); // 总额不匹配

        List<SyncTermItemBO> inputList = Lists.newArrayList(bo1, bo2);

        adjustUtilService.rechargeEarlySettleEnhance(uid, billNo, inputList);
    }

    /**
     * TC04: 无未还分期
     */
    @Test
    public void testRechargeEarlySettleEnhance_NoUnpaidTerms() {
        String uid = "testUid";
        String billNo = "bill123";

        TermBO term1 = TermBO.builder().termNo(1).termStatus(TermStatus.S).principal(0).build();
        TermBO term2 = TermBO.builder().termNo(2).termStatus(TermStatus.S).principal(0).build();
        Map<String,List<TermBO>> map = Maps.newHashMap();
        map.put(billNo,  Arrays.asList(term1, term2));
        when(termQueryService.loadTermMap(eq(uid), anyList())).thenReturn(map);

        List<SyncTermItemBO> inputList = new ArrayList<>();

        List<SyncTermItemBO> result = adjustUtilService.rechargeEarlySettleEnhance(uid, billNo, inputList);

        assertTrue(result.isEmpty());
    }

    /**
     * TC05: 空回灌列表
     */
    @Test(expected = LoanBizException.class)
    public void testRechargeEarlySettleEnhance_EmptyRechargeList() {
        String uid = "testUid";
        String billNo = "bill123";

        TermBO term1 = TermBO.builder().termNo(1).termStatus(TermStatus.U).principal(100).build();
        TermBO term2 = TermBO.builder().termNo(2).termStatus(TermStatus.U).principal(200).build();
        Map<String,List<TermBO>> map = Maps.newHashMap();
        map.put(billNo,  Arrays.asList(term1, term2));
        when(termQueryService.loadTermMap(eq(uid), anyList())).thenReturn(map);

        List<SyncTermItemBO> inputList = new ArrayList<>();

        List<SyncTermItemBO> result = adjustUtilService.rechargeEarlySettleEnhance(uid, billNo, inputList);

        assertEquals(2, result.size());
        assertEquals(Integer.valueOf(1), result.get(0).getTermNo());
        assertEquals(Integer.valueOf(0), result.get(0).getPrincipal());
        assertEquals(Integer.valueOf(2), result.get(1).getTermNo());
        assertEquals(Integer.valueOf(0), result.get(1).getPrincipal());
    }

    /**
     * TC01: 空输入列表
     */
    @Test
    public void testRechargeRepayLoan_EmptyInputList() {
        List<RepayLoanBO> result = repayUtilService.rechargeRepayLoan(new ArrayList<>());
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * TC02: 所有元素 recharge 为 Y
     */
    @Test
    public void testRechargeRepayLoan_AllY() {
        // 创建测试数据
        RepayLoanBO bo1 = new RepayLoanBO();
        bo1.setRecharge(Indicator.Y);
        RepayLoanBO bo2 = new RepayLoanBO();
        bo2.setRecharge(Indicator.Y);
        List<RepayLoanBO> inputList = Arrays.asList(bo1, bo2);
        // 执行测试
        List<RepayLoanBO> result = repayUtilService.rechargeRepayLoan(inputList);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertSame(bo1, result.get(0));
        assertSame(bo2, result.get(1));
    }

    /**
     * TC01: 多个贷款，其中部分是回灌贷款
     */
    @Test
    public void test_orderRepayLoan_withRechargeLoans() {
        // 构造两个贷款：一个是回灌贷款，另一个不是
        RepayLoanBO loan1 = new RepayLoanBO();
        loan1.setBillNo("bill1");
        loan1.setRecharge(Indicator.Y); // 回灌贷款
        loan1.setRepayTermList(Collections.singletonList(new RepayTermBO().setRepaySceneEnum(RepaySceneEnum.EARLY_REPAY)));

        RepayLoanBO loan2 = new RepayLoanBO();
        loan2.setBillNo("bill2");
        loan2.setRecharge(Indicator.N); // 非回灌贷款
        RepayTermBO term = new RepayTermBO().setRepaySceneEnum(RepaySceneEnum.OVERDUE_REPAY);
        loan2.setRepayTermList(Collections.singletonList(term));


        List<RepayLoanBO> inputList = Arrays.asList(loan1, loan2);
        Map<RepaySceneEnum, List<RepayLoanBO>> result = repayUtilService.orderRepayLoan(
                repayUtilService.noneRechargeRepayLoan(inputList));
        // 验证结果只包含非回灌贷款
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.containsKey(RepaySceneEnum.OVERDUE_REPAY));
        assertEquals(1, result.get(RepaySceneEnum.OVERDUE_REPAY).size());
        assertEquals("bill2", result.get(RepaySceneEnum.OVERDUE_REPAY).get(0).getBillNo());
    }


    @Test(expected = Exception.class)
    public void repaySceneEnumError(){
        /*
         * 1期 1个月后 结清
         * 2期 2个月后
         * 3期 3个月后
         * 4期 4个月后
         * 还1期报错
         */
        String billNo = "BT001";
        RepayLoanBO repayLoanBO = buildRepayLoanBO(billNo, com.google.common.collect.Lists.newArrayList(1,2,3,4));
        List<TermBO> termBOS = repayInterestList(billNo);
        LocalDate repayDate = LocalDate.now().plusMonths(2).plusDays(1);
        Map<RepaySceneEnum, Set<Integer>> repaySceneEnumSetMap = repayUtilService.repaySceneEnum(repayLoanBO.getRepayTermList(), termBOS, repayDate);
        Assert.assertNotNull(repaySceneEnumSetMap);
    }
    @Test
    public void repaySceneEnum(){
        /*
         * 1期 1个月后 结清
         * 2期 2个月后
         * 3期 3个月后
         * 4期 4个月后
         * 还款日 2个月后+1天 2期逾期 3 4提前结清
         */
        String billNo = "BT001";
        RepayLoanBO repayLoanBO = buildRepayLoanBO(billNo, com.google.common.collect.Lists.newArrayList(2,3,4));
        List<TermBO> termBOS = repayInterestList(billNo);
        LocalDate repayDate = LocalDate.now().plusMonths(2).plusDays(1);
        Map<RepaySceneEnum, Set<Integer>> repaySceneEnumSetMap = repayUtilService.repaySceneEnum(repayLoanBO.getRepayTermList(), termBOS, repayDate);
        Assert.assertNotNull(repaySceneEnumSetMap);
        Set<Integer> integers = repaySceneEnumSetMap.get(RepaySceneEnum.OVERDUE_REPAY);
        Assert.assertTrue(integers.contains(2));
        integers = repaySceneEnumSetMap.get(RepaySceneEnum.EARLY_SETTLE);
        Assert.assertTrue(integers.contains(3) && integers.contains(4));
    }

    @Test
    public void repaySceneEnum2(){
        /*
         * 1期 1个月后 结清
         * 2期 2个月后
         * 3期 3个月后
         * 4期 4个月后
         * 还款日 2个月后  2期到期 3提前还未来期
         */
        String billNo = "BT001";
        RepayLoanBO repayLoanBO = buildRepayLoanBO(billNo, com.google.common.collect.Lists.newArrayList(2,3));
        List<TermBO> termBOS = repayInterestList(billNo);
        LocalDate repayDate = LocalDate.now().plusMonths(2);
        Map<RepaySceneEnum, Set<Integer>> repaySceneEnumSetMap = repayUtilService.repaySceneEnum(repayLoanBO.getRepayTermList(), termBOS, repayDate);
        Assert.assertNotNull(repaySceneEnumSetMap);
        Set<Integer> integers = repaySceneEnumSetMap.get(RepaySceneEnum.DUE_REPAY);
        Assert.assertTrue(integers.contains(2));
        integers = repaySceneEnumSetMap.get(RepaySceneEnum.AFTER_EARLY_REPAY);
        Assert.assertTrue(integers.contains(3));
    }

    @Test
    public void repaySceneEnum22(){
        /*
         * 1期 1个月后 结清
         * 2期 2个月后
         * 3期 3个月后
         * 4期 4个月后
         * 还款日 1个月-1天  2提前还未来期 3提前还未来期
         */
        String billNo = "BT001";
        RepayLoanBO repayLoanBO = buildRepayLoanBO(billNo, com.google.common.collect.Lists.newArrayList(2,3));
        List<TermBO> termBOS = repayInterestList(billNo);
        LocalDate repayDate = LocalDate.now().plusMonths(1).minusDays(1);
        Map<RepaySceneEnum, Set<Integer>> repaySceneEnumSetMap = repayUtilService.repaySceneEnum(repayLoanBO.getRepayTermList(), termBOS, repayDate);
        Assert.assertNotNull(repaySceneEnumSetMap);
        Set<Integer> integers = repaySceneEnumSetMap.get(RepaySceneEnum.AFTER_EARLY_REPAY);
        Assert.assertTrue(integers.contains(2));
        Assert.assertTrue(integers.contains(3));
    }
    @Test
    public void repaySceneEnum23(){
        /*
         * 1期 1个月后 结清
         * 2期 2个月后
         * 3期 3个月后
         * 4期 4个月后
         * 还款日 1个月-1天  2 3 4提前结清
         */
        String billNo = "BT001";
        RepayLoanBO repayLoanBO = buildRepayLoanBO(billNo, com.google.common.collect.Lists.newArrayList(2,3,4));
        List<TermBO> termBOS = repayInterestList(billNo);
        LocalDate repayDate = LocalDate.now().plusMonths(1).minusDays(1);
        Map<RepaySceneEnum, Set<Integer>> repaySceneEnumSetMap = repayUtilService.repaySceneEnum(repayLoanBO.getRepayTermList(), termBOS, repayDate);
        Assert.assertNotNull(repaySceneEnumSetMap);
        Set<Integer> integers = repaySceneEnumSetMap.get(RepaySceneEnum.EARLY_SETTLE);
        Assert.assertTrue(integers.contains(2));
        Assert.assertTrue(integers.contains(3));
        Assert.assertTrue(integers.contains(4));
    }
    @Test
    public void repaySceneEnum24(){
        /*
         * 1期 1个月后 结清
         * 2期 2个月后
         * 3期 3个月后
         * 4期 4个月后
         * 还款日 2个月  第二期到期日提前结清
         */
        String billNo = "BT001";
        RepayLoanBO repayLoanBO = buildRepayLoanBO(billNo, com.google.common.collect.Lists.newArrayList(2,3,4));
        List<TermBO> termBOS = repayInterestList(billNo);
        LocalDate repayDate = LocalDate.now().plusMonths(2);
        Map<RepaySceneEnum, Set<Integer>> repaySceneEnumSetMap = repayUtilService.repaySceneEnum(repayLoanBO.getRepayTermList(), termBOS, repayDate);
        Assert.assertNotNull(repaySceneEnumSetMap);
        Set<Integer> integers = repaySceneEnumSetMap.get(RepaySceneEnum.EARLY_SETTLE);
        Assert.assertTrue(integers.contains(2));
        Assert.assertTrue(integers.contains(3));
        Assert.assertTrue(integers.contains(4));
    }

    @Test
    public void repaySceneEnum3(){
        /*
         * 1期 1个月后 结清
         * 2期 2个月后
         * 3期 3个月后
         * 4期 4个月后
         * 还款日 2个月后-1天  2期提前还当期 3提前还未来期
         */
        String billNo = "BT001";
        RepayLoanBO repayLoanBO = buildRepayLoanBO(billNo, com.google.common.collect.Lists.newArrayList(2,3));
        List<TermBO> termBOS = repayInterestList(billNo);
        LocalDate repayDate = LocalDate.now().plusMonths(2).minusDays(1);
        Map<RepaySceneEnum, Set<Integer>> repaySceneEnumSetMap = repayUtilService.repaySceneEnum(repayLoanBO.getRepayTermList(), termBOS, repayDate);
        Assert.assertNotNull(repaySceneEnumSetMap);
        Set<Integer> integers = repaySceneEnumSetMap.get(RepaySceneEnum.EARLY_REPAY);
        Assert.assertTrue(integers.contains(2));
        integers = repaySceneEnumSetMap.get(RepaySceneEnum.AFTER_EARLY_REPAY);
        Assert.assertTrue(integers.contains(3));
    }

    @Test
    public void repaySceneEnum4(){
        /*
         * 1期 1个月后 结清
         * 2期 2个月后
         * 3期 3个月后
         * 4期 4个月后
         * 还款日 4个月后+1天 还  2 3 4全部逾期
         */
        String billNo = "BT001";
        RepayLoanBO repayLoanBO = buildRepayLoanBO(billNo, com.google.common.collect.Lists.newArrayList(2,3,4));
        List<TermBO> termBOS = repayInterestList(billNo);
        LocalDate repayDate = LocalDate.now().plusMonths(4).plusDays(1);
        Map<RepaySceneEnum, Set<Integer>> repaySceneEnumSetMap = repayUtilService.repaySceneEnum(repayLoanBO.getRepayTermList(), termBOS, repayDate);
        Assert.assertNotNull(repaySceneEnumSetMap);
        Set<Integer> integers = repaySceneEnumSetMap.get(RepaySceneEnum.OVERDUE_REPAY);
        Assert.assertTrue(integers.contains(2));
        Assert.assertTrue(integers.contains(3));
        Assert.assertTrue(integers.contains(4));

    }

    private List<TermBO> repayInterestList(String billNo) {
        List<TermBO> result = com.google.common.collect.Lists.newArrayList();
        for (int i = 0; i < 4; i++) {
            result.add(TermBO.builder()
                    .billNo(billNo)
                    .termNo(i + 1)
                    .pmtDueDate(LocalDate.now().plusMonths(i+1))
                    .principal(i*100)
                    .unpaidPrincipal(i*100)
                    .adjustPrincipal(0)
                    .interest(i*10)
                    .unpaidInterest(i*10)
                    .adjustInterest(0)
                    .build());
        }
        return result;
    }
    public RepayLoanBO buildRepayLoanBO(String billNo,List<Integer> termNos) {
        RepayLoanBO loanBO = new RepayLoanBO();
        loanBO.setRecharge(Indicator.N);
        loanBO.setBillNo(billNo);
        loanBO.setRepayTermList(com.google.common.collect.Lists.newArrayList());
        termNos.forEach(it-> loanBO.getRepayTermList().add(new RepayTermBO().setTermNo(it).setRepaySceneEnum(null)));
        return loanBO;
    }

    @Test
    public void transferMainIncomeResult() {
        List<LoanChangeBO> changeBOS = JSONObject.parseArray("[{\"assetId\":\"SUB_FZXD_LHD\",\"billNo\":\"XDJ202505160000001\",\"mainBIllNo\":\"XDCH202503157000002\",\"channel\":\"SHHB\",\"loanChange\":true,\"productCd\":\"CASH_JOINT\",\"termChangeBOS\":[{\"billNo\":\"XDJ202505160000001\",\"mainBIllNo\":\"XDCH202503157000002\",\"postCompensatedStatus\":\"N\",\"postOutAccountStatus\":\"Y\",\"preCompensatedStatus\":\"N\",\"preOutAccountStatus\":\"N\",\"termChange\":true,\"termComponentChangeBOS\":[{\"amountBO\":{\"changeVal\":0,\"postVal\":13466,\"preVal\":13466},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":13466,\"preVal\":13466},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":13466,\"postVal\":13466,\"preVal\":0},\"amountChange\":true,\"componentAmountType\":\"PAID\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":-13466,\"postVal\":0,\"preVal\":13466},\"amountChange\":true,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":135,\"preVal\":135},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":135,\"preVal\":135},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"GUARANTEE_FEE\"}],\"termId\":\"XDJ2025051600000010302\",\"termNo\":3,\"termStatusChange\":true},{\"billNo\":\"XDJ202505160000001\",\"mainBIllNo\":\"XDCH202503157000002\",\"postCompensatedStatus\":\"N\",\"postOutAccountStatus\":\"Y\",\"preCompensatedStatus\":\"N\",\"preOutAccountStatus\":\"N\",\"termChange\":true,\"termComponentChangeBOS\":[{\"amountBO\":{\"changeVal\":0,\"postVal\":13333,\"preVal\":13333},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":13333,\"preVal\":13333},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":13333,\"postVal\":13333,\"preVal\":0},\"amountChange\":true,\"componentAmountType\":\"PAID\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":-13333,\"postVal\":0,\"preVal\":13333},\"amountChange\":true,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":268,\"preVal\":268},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":268,\"preVal\":268},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"GUARANTEE_FEE\"}],\"termId\":\"XDJ2025051600000010301\",\"termNo\":2,\"termStatusChange\":true},{\"billNo\":\"XDJ202505160000001\",\"postCompensatedStatus\":\"N\",\"postOutAccountStatus\":\"Y\",\"preCompensatedStatus\":\"N\",\"preOutAccountStatus\":\"N\",\"termChange\":true,\"termComponentChangeBOS\":[{\"amountBO\":{\"changeVal\":0,\"postVal\":13201,\"preVal\":13201},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":13201,\"preVal\":13201},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":13201,\"postVal\":13201,\"preVal\":0},\"amountChange\":true,\"componentAmountType\":\"PAID\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":-13201,\"postVal\":0,\"preVal\":13201},\"amountChange\":true,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":400,\"preVal\":400},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":400,\"preVal\":400},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"GUARANTEE_FEE\"}],\"termId\":\"XDJ2025051600000010300\",\"mainBIllNo\":\"XDCH202503157000002\",\"termNo\":1,\"termStatusChange\":true}]},{\"assetId\":\"AI_LHD\",\"billNo\":\"AIJ202505160000002\",\"mainBIllNo\":\"XDCH202503157000002\",\"channel\":\"SHHB\",\"loanChange\":true,\"productCd\":\"CASH_JOINT\",\"termChangeBOS\":[{\"billNo\":\"AIJ202505160000002\",\"postCompensatedStatus\":\"N\",\"postOutAccountStatus\":\"Y\",\"preCompensatedStatus\":\"N\",\"preOutAccountStatus\":\"N\",\"termChange\":true,\"termComponentChangeBOS\":[{\"amountBO\":{\"changeVal\":0,\"postVal\":20200,\"preVal\":20200},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":20200,\"preVal\":20200},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":20200,\"postVal\":20200,\"preVal\":0},\"amountChange\":true,\"componentAmountType\":\"PAID\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":-20200,\"postVal\":0,\"preVal\":20200},\"amountChange\":true,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":202,\"preVal\":202},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":202,\"preVal\":202},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"GUARANTEE_FEE\"}],\"termId\":\"AIJ2025051600000020302\",\"mainBIllNo\":\"XDCH202503157000002\",\"termNo\":3,\"termStatusChange\":true},{\"billNo\":\"AIJ202505160000002\",\"postCompensatedStatus\":\"N\",\"postOutAccountStatus\":\"Y\",\"preCompensatedStatus\":\"N\",\"preOutAccountStatus\":\"N\",\"termChange\":true,\"termComponentChangeBOS\":[{\"amountBO\":{\"changeVal\":0,\"postVal\":19801,\"preVal\":19801},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":19801,\"preVal\":19801},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":19801,\"postVal\":19801,\"preVal\":0},\"amountChange\":true,\"componentAmountType\":\"PAID\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":-19801,\"postVal\":0,\"preVal\":19801},\"amountChange\":true,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":600,\"preVal\":600},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":600,\"preVal\":600},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"GUARANTEE_FEE\"}],\"termId\":\"AIJ2025051600000020300\",\"mainBIllNo\":\"XDCH202503157000002\",\"termNo\":1,\"termStatusChange\":true},{\"billNo\":\"AIJ202505160000002\",\"postCompensatedStatus\":\"N\",\"postOutAccountStatus\":\"Y\",\"preCompensatedStatus\":\"N\",\"preOutAccountStatus\":\"N\",\"termChange\":true,\"termComponentChangeBOS\":[{\"amountBO\":{\"changeVal\":0,\"postVal\":19999,\"preVal\":19999},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":19999,\"preVal\":19999},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":19999,\"postVal\":19999,\"preVal\":0},\"amountChange\":true,\"componentAmountType\":\"PAID\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":-19999,\"postVal\":0,\"preVal\":19999},\"amountChange\":true,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"PRINCIPAL\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":402,\"preVal\":402},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":402,\"preVal\":402},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"INTEREST\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"PENALTY\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"COMPOUND\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"LATE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"ADV_SETTLE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ORIG\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"SCHD\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"PAID\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"UNPAID\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ADJUST\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"COUPON\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"RETURN\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"OVER_PAY\",\"termComponentType\":\"GUARANTEE_FEE\"},{\"amountBO\":{\"changeVal\":0,\"postVal\":0,\"preVal\":0},\"amountChange\":false,\"componentAmountType\":\"ACCTING\",\"termComponentType\":\"GUARANTEE_FEE\"}],\"termId\":\"AIJ2025051600000020301\",\"mainBIllNo\":\"XDCH202503157000002\",\"termNo\":2,\"termStatusChange\":true}]}]", LoanChangeBO.class);
        Map<String, List<LoanChangeBO>> subRepayIncomeResult = ImmutableMap.of("124q3wesd1243wr4eytghdbf", changeBOS);

        Map<String, LoanBO> loanMap = ImmutableMap.of(
                "XDCH202503157000002", new LoanBO().setBillNo("XDCH202503157000002").setAssetId("FZXD_LHD")
        );
        Map<String, List<TermBO>> termMap = ImmutableMap.of(
                "XDCH202503157000002", Lists.newArrayList(
                        TermBO.builder().termId("XDCH2025031570000020300").termNo(1).build(),
                        TermBO.builder().termId("XDCH2025031570000020301").termNo(2).build(),
                        TermBO.builder().termId("XDCH2025031570000020302").termNo(3).build()
                )
        );
        Map<String, List<LoanChangeBO>>  map = RepayUtilService.transferMainIncomeResult(subRepayIncomeResult,loanMap, termMap);
        System.out.println(JSONObject.toJSONString(map));
    }
}

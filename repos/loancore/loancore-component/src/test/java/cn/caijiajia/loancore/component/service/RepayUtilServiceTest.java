package cn.caijiajia.loancore.component.service;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermBO;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RepayUtilServiceTest extends BaseTestWithoutSpring {
    @InjectMocks
    private RepayUtilService repayUtilService;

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
        RepayLoanBO repayLoanBO = buildRepayLoanBO(billNo,Lists.newArrayList(1,2,3,4));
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
        RepayLoanBO repayLoanBO = buildRepayLoanBO(billNo,Lists.newArrayList(2,3,4));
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
        RepayLoanBO repayLoanBO = buildRepayLoanBO(billNo,Lists.newArrayList(2,3));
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
        RepayLoanBO repayLoanBO = buildRepayLoanBO(billNo,Lists.newArrayList(2,3));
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
        RepayLoanBO repayLoanBO = buildRepayLoanBO(billNo,Lists.newArrayList(2,3,4));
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
        RepayLoanBO repayLoanBO = buildRepayLoanBO(billNo,Lists.newArrayList(2,3,4));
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
        RepayLoanBO repayLoanBO = buildRepayLoanBO(billNo,Lists.newArrayList(2,3));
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
        RepayLoanBO repayLoanBO = buildRepayLoanBO(billNo,Lists.newArrayList(2,3,4));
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
        List<TermBO> result = Lists.newArrayList();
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
        loanBO.setRepayTermList(Lists.newArrayList());
        termNos.forEach(it-> loanBO.getRepayTermList().add(new RepayTermBO().setTermNo(it).setRepaySceneEnum(null)));
        return loanBO;
    }

}

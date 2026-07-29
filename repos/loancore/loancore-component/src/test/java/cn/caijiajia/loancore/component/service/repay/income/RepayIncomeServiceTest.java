package cn.caijiajia.loancore.component.service.repay.income;

import cn.caijiajia.loancore.common.type.RepayIncomeType;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.RepayIncomeBO;
import cn.caijiajia.loancore.component.manager.LoanCheckManager;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.function.bo.rule.RepayIncomeComponentOrder;
import cn.caijiajia.loancore.function.bo.rule.RepayIncomeRule;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;

import java.util.List;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/9/25 10:58 AM
 */
public class RepayIncomeServiceTest extends BaseTestWithoutSpring {

    @InjectMocks
    private IncomeService incomeService;
    @InjectMocks
    private LoanCheckManager loanCheckManager;

    @Test
    public void repayIncomeAllRepay() {
        int leftAmt = enoughAmt(308, RepayIncomeType.TERM);
        Assert.assertEquals(leftAmt, 0);

        leftAmt = enoughAmt(308, RepayIncomeType.COMPONENT);
        Assert.assertEquals(leftAmt, 0);
    }

    @Test
    public void repayIncomeAllRepay1() {
        int leftAmt = enoughAmt(309, RepayIncomeType.TERM);
        Assert.assertEquals(leftAmt, 1);

        leftAmt = enoughAmt(309, RepayIncomeType.COMPONENT);
        Assert.assertEquals(leftAmt, 1);
    }

    private int enoughAmt(int repayAmount, RepayIncomeType repayIncomeType) {
        RepayIncomeBO repayIncome = mockRepayIncome(repayAmount, repayIncomeType);
        int sum = repayIncome.getTermBOS().stream().map(LoanAmtReflectionUtil::totalUnpaidAmt).mapToInt(IntegerUtil::sum).sum();
        System.out.println("入账前:" + JSONObject.toJSONString(repayIncome.getTermBOS()) + " totalRepay=" + sum);
        int leftAmt = incomeService.repayIncome(repayIncome);
        System.out.println("入账后:" + JSONObject.toJSONString(repayIncome.getTermBOS()));
        int paidAmt = repayIncome.getTermBOS().stream().mapToInt(LoanAmtReflectionUtil::totalPaidAmt).sum();
        Assert.assertEquals(repayAmount, leftAmt + paidAmt);
        loanCheckManager.checkTermBOList(repayIncome.getTermBOS());
        return leftAmt;
    }

    @Test
    public void repayIncomePartRepay() {
        //第一期本=100 利息=3
        RepayIncomeBO repayIncome = mockRepayIncome(102, RepayIncomeType.TERM);
        int left = partRepay(repayIncome);
        validateTermOne(repayIncome,100,2);
        Assert.assertEquals(left, 0);

        repayIncome = mockRepayIncome(1, RepayIncomeType.TERM);
         left = partRepay(repayIncome);
        validateTermOne(repayIncome,1,0);
        Assert.assertEquals(left, 0);
    }

    @Test
    public void repayIncomePartRepayComponent() {
        //第一期本=100 利息=3
        RepayIncomeBO repayIncome = mockRepayIncome(102, RepayIncomeType.COMPONENT);
        int left = partRepay(repayIncome);
        validateTermTwo(repayIncome,100,2);
        Assert.assertEquals(left, 0);

        repayIncome = mockRepayIncome(1, RepayIncomeType.COMPONENT);
        left = partRepay(repayIncome);
        validateTermTwo(repayIncome,1,0);
        Assert.assertEquals(left, 0);
    }

    private int partRepay(RepayIncomeBO repayIncome) {
        System.out.println("入账前:" + JSONObject.toJSONString(repayIncome.getTermBOS()));
        int leftAmt = incomeService.repayIncome(repayIncome);
        int paidAmt = repayIncome.getTermBOS().stream().mapToInt(LoanAmtReflectionUtil::totalPaidAmt).sum();
        System.out.println("入账后:" + JSONObject.toJSONString(repayIncome.getTermBOS()));
        Assert.assertEquals(repayIncome.getLeftRepayAmount(), leftAmt + paidAmt);
        loanCheckManager.checkTermBOList(repayIncome.getTermBOS());
        return leftAmt;
    }

    private void validateTermOne(RepayIncomeBO repayIncome, Integer paidPrin, Integer paidInt) {
        repayIncome.getTermBOS().forEach(termBO -> {
            if (termBO.getTermNo() == 1) {
                Assert.assertEquals(paidPrin, termBO.getPaidPrincipal());
                Assert.assertEquals(paidInt, termBO.getPaidInterest());
            }
        });
    }

    private void validateTermTwo(RepayIncomeBO repayIncome,Integer onePrin, Integer twoPrin){
        repayIncome.getTermBOS().forEach(termBO -> {
            if (termBO.getTermNo() == 1) {
                Assert.assertEquals(onePrin, termBO.getPaidPrincipal());
                Assert.assertEquals(new Integer(0), termBO.getPaidInterest());
            }
            if (termBO.getTermNo() == 2) {
                Assert.assertEquals(twoPrin, termBO.getPaidPrincipal());
                Assert.assertEquals(new Integer(0), termBO.getPaidInterest());
            }
        });
    }

    private RepayIncomeBO mockRepayIncome(int repayAmount, RepayIncomeType repayIncomeType) {
        RepayIncomeBO repayIncome = new RepayIncomeBO();
        repayIncome.setLeftRepayAmount(repayAmount);
        repayIncome.setRepayIncomeRule(repayOrderIncomeList(repayIncomeType));
        repayIncome.setBillNo("BT222222");
        repayIncome.setTermBOS(mockTermBOList());
        return repayIncome;
    }

    public List<TermBO> mockTermBOList() {
        return JSONObject.parseArray("[\n" +
                "    {\n" +
                "        \"adjustGuaranteeFee\": 0,\n" +
                "        \"adjustInterest\": 8,\n" +
                "        \"adjustPreFee\": 0,\n" +
                "        \"adjustPrincipal\": 0,\n" +
                "        \"couponGuaranteeFee\": 0,\n" +
                "        \"couponInterest\": 0,\n" +
                "        \"guaranteeFee\": 0,\n" +
                "        \"interest\": 3,\n" +
                "        \"originGuaranteeFee\": 0,\n" +
                "        \"originInterest\": 11,\n" +
                "        \"originPrincipal\": 100,\n" +
                "        \"paidGuaranteeFee\": 0,\n" +
                "        \"paidInterest\": 0,\n" +
                "        \"paidPrincipal\": 0,\n" +
                "        \"penalty\": 0,\n" +
                "        \"pmtDueDate\": \"2024-10-15\",\n" +
                "        \"preFee\": 0,\n" +
                "        \"principal\": 100,\n" +
                "        \"termNo\": 1,\n" +
                "        \"unpaidGuaranteeFee\": 0,\n" +
                "        \"unpaidInterest\": 3,\n" +
                "        \"unpaidPenalty\": 0,\n" +
                "        \"unpaidPreFee\": 0,\n" +
                "        \"unpaidPrincipal\": 100\n" +
                "    },\n" +
                "    {\n" +
                "        \"adjustGuaranteeFee\": 0,\n" +
                "        \"adjustInterest\": 11,\n" +
                "        \"adjustPreFee\": 0,\n" +
                "        \"adjustPrincipal\": 0,\n" +
                "        \"couponGuaranteeFee\": 0,\n" +
                "        \"couponInterest\": 0,\n" +
                "        \"guaranteeFee\": 0,\n" +
                "        \"interest\": 0,\n" +
                "        \"originGuaranteeFee\": 0,\n" +
                "        \"originInterest\": 11,\n" +
                "        \"originPrincipal\": 100,\n" +
                "        \"paidGuaranteeFee\": 0,\n" +
                "        \"paidInterest\": 0,\n" +
                "        \"paidPrincipal\": 0,\n" +
                "        \"penalty\": 0,\n" +
                "        \"pmtDueDate\": \"2024-11-15\",\n" +
                "        \"preFee\": 0,\n" +
                "        \"principal\": 100,\n" +
                "        \"termNo\": 2,\n" +
                "        \"unpaidGuaranteeFee\": 0,\n" +
                "        \"unpaidInterest\": 0,\n" +
                "        \"unpaidPenalty\": 0,\n" +
                "        \"unpaidPreFee\": 0,\n" +
                "        \"unpaidPrincipal\": 100\n" +
                "    },\n" +
                "    {\n" +
                "        \"adjustGuaranteeFee\": 0,\n" +
                "        \"adjustInterest\": 11,\n" +
                "        \"adjustPreFee\": 0,\n" +
                "        \"adjustPrincipal\": 0,\n" +
                "        \"couponGuaranteeFee\": 0,\n" +
                "        \"couponInterest\": 0,\n" +
                "        \"guaranteeFee\": 0,\n" +
                "        \"interest\": 5,\n" +
                "        \"originGuaranteeFee\": 0,\n" +
                "        \"originInterest\": 16,\n" +
                "        \"originPrincipal\": 100,\n" +
                "        \"paidGuaranteeFee\": 0,\n" +
                "        \"paidInterest\": 0,\n" +
                "        \"paidPrincipal\": 0,\n" +
                "        \"penalty\": 0,\n" +
                "        \"pmtDueDate\": \"2024-12-15\",\n" +
                "        \"preFee\": 0,\n" +
                "        \"principal\": 100,\n" +
                "        \"termNo\": 3,\n" +
                "        \"unpaidGuaranteeFee\": 0,\n" +
                "        \"unpaidInterest\": 5,\n" +
                "        \"unpaidPenalty\": 0,\n" +
                "        \"unpaidPreFee\": 0,\n" +
                "        \"unpaidPrincipal\": 100\n" +
                "    }\n" +
                "]", TermBO.class);
    }


    private RepayIncomeRule repayOrderIncomeList(RepayIncomeType repayIncomeType) {
        List<RepayIncomeComponentOrder> incomes = Lists.newArrayList();
        incomes.add(new RepayIncomeComponentOrder(TermComponentType.PRINCIPAL, 1));
        incomes.add(new RepayIncomeComponentOrder(TermComponentType.INTEREST, 5));
        incomes.add(new RepayIncomeComponentOrder(TermComponentType.GUARANTEE_FEE, 10));
        incomes.add(new RepayIncomeComponentOrder(TermComponentType.ADV_SETTLE_FEE, 15));
        incomes.add(new RepayIncomeComponentOrder(TermComponentType.PENALTY, 20));
        return RepayIncomeRule.builder().repayIncomeType(repayIncomeType).incomeComponentOrders(incomes).build();
    }


}
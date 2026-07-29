package cn.caijiajia.loancore.component;

import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.common.type.TermStatus;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import com.google.common.collect.Maps;
import org.junit.Assert;

import java.util.List;
import java.util.Map;
import java.util.Optional;


public class FundLoanCheckData {
    public Map<String, LoanFundDO> loamMap = Maps.newHashMap();
    public Map<String, LoanFundLogDO> loanLogDOMap = Maps.newHashMap();
    public Map<String, TermFundDO> termMap = Maps.newHashMap();
    public Map<String, Map<String, TermFundLogDO>> termLogDOMap = Maps.newHashMap();
    public Map<String, List<LoanCodeFundDO>> loanCodeMap = Maps.newHashMap();


    public void checkTerm(String termId,
                          TermStatus termStatus,
                          Integer principle,
                          Integer interest,
                          Integer unpaidPrinciple,
                          Integer unpaidInterest,
                          Integer paidPrinciple,
                          Integer paidInterest) {

        TermFundDO term = termMap.get(termId);
        if (term.getPaidInt().compareTo(0) < 0) {
            System.out.println("getPaidPrin" + term.getPaidPrin());
        }
        Assert.assertEquals(termStatus, term.getTermStatus());

        Assert.assertEquals(principle, (Integer) term.getSchdTotalPrin());
        Assert.assertEquals(interest, (Integer) term.getSchdTotalInt());
        Assert.assertEquals(unpaidPrinciple, (Integer) term.getUnpaidPrin());
        Assert.assertEquals(unpaidInterest, (Integer) term.getUnpaidInt());
        Assert.assertEquals(paidPrinciple, (Integer) term.getPaidPrin());
        Assert.assertEquals(paidInterest, (Integer) term.getPaidInt());
    }

    public void checkTermSchdActual(String termId,
                                    TermStatus termStatus,
                                    Integer principle,
                                    Integer interest,
                                    Integer unpaidPrinciple,
                                    Integer unpaidInterest,
                                    Integer paidPrinciple,
                                    Integer paidInterest) {

        TermFundDO term = termMap.get(termId);

        Assert.assertNotEquals(term.getTermStatus(), termStatus);
        Assert.assertEquals(principle, (Integer) term.getSchdTotalPrin());
        Assert.assertEquals(interest, (Integer) term.getSchdTotalInt());
        Assert.assertEquals(unpaidPrinciple, (Integer) term.getUnpaidPrin());
        Assert.assertEquals(unpaidInterest, (Integer) term.getUnpaidInt());
        Assert.assertEquals(0, (int) term.getPaidPrin());
        Assert.assertEquals(0, (int) term.getPaidInt());
        Assert.assertEquals(paidPrinciple, (Integer) term.getSchdActualPrin());
        Assert.assertEquals(paidInterest, (Integer) term.getSchdActualInt());
    }

    public void checkTermLog(String termId,
                             String deductNo,
                             TermStatus termStatus,
                             Integer principle,
                             Integer interest,
                             Integer unpaidPrinciple,
                             Integer unpaidInterest,
                             Integer paidPrinciple,
                             Integer paidInterest) {
        TermFundLogDO term = termLogDOMap.get(deductNo).get(termId);
        Assert.assertEquals(termStatus, term.getPostTermStatus());
        Assert.assertEquals(principle, (Integer) term.getPostSchdTotalPrin());
        Assert.assertEquals(interest, (Integer) term.getPostSchdTotalInt());
        Assert.assertEquals(unpaidPrinciple, (Integer) term.getPostUnpaidPrin());
        Assert.assertEquals(unpaidInterest, (Integer) term.getPostUnpaidInt());
        Assert.assertEquals(paidPrinciple, (Integer) IntegerUtil.null2Zero(term.getPostPaidPrin()));
        Assert.assertEquals(paidInterest, (Integer) IntegerUtil.null2Zero(term.getPostPaidInt()));
    }

    public void checkTermLogSchdActual(
            String termId,
            String deductNo,
            TermStatus termStatus,
            Integer principle,
            Integer interest,
            Integer unpaidPrinciple,
            Integer unpaidInterest,
            Integer paidPrinciple,
            Integer paidInterest) {
        TermFundLogDO term = termLogDOMap.get(deductNo).get(termId);
        Assert.assertNotEquals(termStatus, term.getPostTermStatus());
        Assert.assertEquals(principle, (Integer) term.getPostSchdTotalPrin());
        Assert.assertEquals(interest, (Integer) term.getPostSchdTotalInt());
        Assert.assertEquals(unpaidPrinciple, (Integer) term.getPostUnpaidPrin());
        Assert.assertEquals(unpaidInterest, (Integer) term.getPostUnpaidInt());
        Assert.assertEquals(0, (int) term.getPostPaidPrin());
        Assert.assertEquals(0, (int) term.getPostPaidInt());
        Assert.assertEquals(paidPrinciple, (Integer) term.getPostSchdActualPrin());
        Assert.assertEquals(paidInterest, (Integer) term.getPostSchdActualInt());
    }

    public void checkLoanCode(String termId,
                              List<LoanCodeCheck> loanCodeChecks) {
        List<LoanCodeFundDO> loanCodeDOList = loanCodeMap.get(termId);
        loanCodeChecks.forEach(it -> {
            Optional<LoanCodeFundDO> first = loanCodeDOList.stream().filter(entity -> entity.getLoanCode().equals(it.code)
                    && entity.getBalanceComponent().equals(componentName(it.type))
                    && it.amount.equals(entity.getAmount())).findFirst();
            Assert.assertTrue(first.isPresent());
        });

    }

    public void checkLoanCodeSchdActual(String termId,
                                        List<LoanCodeCheck> loanCodeChecks) {
        List<LoanCodeFundDO> loanCodeDOList = loanCodeMap.get(termId);
        loanCodeChecks.forEach(it -> {
            Optional<LoanCodeFundDO> first = loanCodeDOList.stream().filter(entity -> entity.getLoanCode().equals(it.code)
                    && entity.getBalanceComponent().equals(componentName(it.type))
                    && it.amount.equals(entity.getAmount())).findFirst();
            Assert.assertTrue(first.isPresent());
        });

    }

    private String componentName(TermComponentType componentType) {
        if (componentType == TermComponentType.INTEREST) {
            return "LEGAL_INTEREST";
        }
        return componentType.name();
    }
}

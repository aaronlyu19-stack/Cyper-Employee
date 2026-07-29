package cn.caijiajia.loancore.component;

import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.common.type.TermStatus;
import cn.caijiajia.loancore.dal.dao.domain.*;
import com.google.common.collect.Maps;
import org.junit.Assert;

import java.util.List;
import java.util.Map;
import java.util.Optional;


public class LoanCheckData {
    public Map<String, LoanDO> loamMap = Maps.newHashMap();
    public Map<String, LoanLogDO> loanLogDOMap = Maps.newHashMap();
    public Map<String, TermDO> termMap = Maps.newHashMap();
    public Map<String,Map<String, TermLogDO>> termLogDOMap = Maps.newHashMap();
    public Map<String, List<LoanCodeDO>> loanCodeMap = Maps.newHashMap();


    public void checkTerm(String termId,
                          TermStatus termStatus,
                          Integer principle,
                          Integer interest,
                          Integer unpaidPrinciple,
                          Integer unpaidInterest,
                          Integer paidPrinciple,
                          Integer paidInterest) {

        TermDO term = termMap.get(termId);
        if(term.getPaidInt().compareTo(0) < 0) {
            System.out.println("getPaidPrin" + term.getPaidPrin());
        }
        Assert.assertEquals(term.getTermStatus(), termStatus);
        Assert.assertEquals(principle, (Integer) term.getSchdTotalPrin());
        Assert.assertEquals(interest, (Integer) term.getSchdTotalInt());
        Assert.assertEquals(unpaidPrinciple, (Integer) term.getUnpaidPrin());
        Assert.assertEquals(unpaidInterest, (Integer) term.getUnpaidInt());
        Assert.assertEquals(paidPrinciple, (Integer) term.getPaidPrin());
        Assert.assertEquals(paidInterest, (Integer) term.getPaidInt());
    }

    public void checkTermLog(
                             String termId,
                             String deductNo,
                             TermStatus termStatus,
                             Integer principle,
                             Integer interest,
                             Integer unpaidPrinciple,
                             Integer unpaidInterest,
                             Integer paidPrinciple,
                             Integer paidInterest) {
        TermLogDO term = termLogDOMap.get(deductNo).get(termId);
        Assert.assertEquals(termStatus, term.getPostTermStatus());
        Assert.assertEquals(principle, (Integer) term.getPostSchdTotalPrin());
        Assert.assertEquals(interest, (Integer) term.getPostSchdTotalInt());
        Assert.assertEquals(unpaidPrinciple, (Integer) term.getPostUnpaidPrin());
        Assert.assertEquals(unpaidInterest, (Integer) term.getPostUnpaidInt());
        Assert.assertEquals(paidPrinciple, (Integer) term.getPostPaidPrin());
        Assert.assertEquals(paidInterest, (Integer) term.getPostPaidInt());
    }

    public void checkLoanCode(String termId,
                             List<LoanCodeCheck> loanCodeChecks) {
        List<LoanCodeDO> loanCodeDOList = loanCodeMap.get(termId);
        loanCodeChecks.forEach(it->{
            Optional<LoanCodeDO> first = loanCodeDOList.stream().filter(entity -> entity.getLoanCode().equals(it.code)
                    && entity.getBalanceComponent().equals(componentName(it.type))
                    && it.amount.equals(entity.getAmount())).findFirst();
            Assert.assertTrue(first.isPresent());
        });

    }

    private String componentName(TermComponentType componentType){
        if(componentType == TermComponentType.INTEREST){
            return "LEGAL_INTEREST";
        }
        return  componentType.name();
    }
}

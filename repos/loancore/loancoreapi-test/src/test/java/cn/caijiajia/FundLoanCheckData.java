package cn.caijiajia;

import cn.caijiajia.loancore.common.type.PaidOutType;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.common.type.TermStatus;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.BigDecimalUtil;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import com.google.common.collect.Maps;
import org.assertj.core.util.Lists;
import org.junit.Assert;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;


public class FundLoanCheckData {
    public Map<String, LoanFundDO> loamMap = Maps.newHashMap();
    public Map<String, Map<String, LoanFundLogDO>> loanLogDOMap = Maps.newHashMap();
    public Map<String, TermFundDO> termMap = Maps.newHashMap();
    public Map<String, Map<String, TermFundLogDO>> termLogDOMap = Maps.newHashMap();
    public Map<String, List<LoanCodeFundDO>> loanCodeMap = Maps.newHashMap();

    public void checkLoan(String billNo,
                          String productCd,
                          String bank,
                          String assetId,
                          String channel,
                          Integer loanPrin,
                          Integer loanTerm,
                          BigDecimal riskIntRate,
                          BigDecimal fundCostRate,
                          BigDecimal realFundCostRate) {
        LoanFundDO loanDO = loamMap.get(billNo);
        Assert.assertEquals(loanDO.getProductCd(), productCd);
        Assert.assertEquals(loanDO.getBank(), bank);
        Assert.assertEquals(loanDO.getAssetId(), assetId);
        Assert.assertEquals(loanDO.getChannel(), channel);
        Assert.assertEquals(loanDO.getLoanPrin(), loanPrin);
        Assert.assertEquals(loanDO.getLoanTerm(), loanTerm);
        Assert.assertTrue(BigDecimalUtil.equals(loanDO.getIntRate(), riskIntRate));
        Assert.assertTrue(BigDecimalUtil.equals(loanDO.getFundCostIntRate(), fundCostRate));
        Assert.assertTrue(BigDecimalUtil.equals(loanDO.getRealFundCostIntRate(), realFundCostRate));
    }

    public void checkLoanLogRepay(String billNo,
                                  String productCd,
                                  String bank,
                                  String assetId,
                                  String channel,
                                  Integer loanPrin,
                                  Integer loanTerm,
                                  BigDecimal riskIntRate,
                                  BigDecimal fundCostRate,
                                  BigDecimal realFundCostRate,
                                  PaidOutType paidOutType) {
        checkLoanLog(billNo, productCd, bank, assetId, channel, loanPrin, loanTerm, riskIntRate, fundCostRate, realFundCostRate);
        if (paidOutType != null) {
            Map<String, LoanFundLogDO> loanLogDOMap = Lists.newArrayList(this.loanLogDOMap.values()).get(0);
            LoanFundLogDO loanDO = loanLogDOMap.get(billNo);
            Assert.assertEquals(paidOutType, loanDO.getPaidOutType());
        }
    }

    public void checkLoanLog(String billNo,
                             String productCd,
                             String bank,
                             String assetId,
                             String channel,
                             Integer loanPrin,
                             Integer loanTerm,
                             BigDecimal riskIntRate,
                             BigDecimal fundCostRate,
                             BigDecimal realFundCostRate) {
        Map<String, LoanFundLogDO> loanLogDOMap = Lists.newArrayList(this.loanLogDOMap.values()).get(0);
        LoanFundLogDO loanDO = loanLogDOMap.get(billNo);
        Assert.assertEquals(loanDO.getProductCd(), productCd);
        Assert.assertEquals(loanDO.getBank(), bank);
        Assert.assertEquals(loanDO.getAssetId(), assetId);
        if (channel != null) {
            Assert.assertEquals(loanDO.getChannel(), channel);
        } else {
            Assert.assertNull(loanDO.getChannel());
        }
        Assert.assertEquals(loanDO.getLoanPrin(), loanPrin);
        Assert.assertEquals(loanDO.getLoanTerm(), loanTerm);
        Assert.assertTrue(BigDecimalUtil.equals(loanDO.getIntRate(), riskIntRate));
        Assert.assertTrue(BigDecimalUtil.equals(loanDO.getFundCostIntRate(), fundCostRate));
        Assert.assertTrue(BigDecimalUtil.equals(loanDO.getRealFundCostIntRate(), realFundCostRate));
    }

    public void checkTermRepay(String billNo,
                               Integer termNo,
                               TermStatus termStatus,
                               Integer principle,
                               Integer interest,
                               Integer unpaidPrinciple,
                               Integer unpaidInterest,
                               Integer paidPrinciple,
                               Integer paidInterest,
                               PaidOutType paidOutType) {
        checkTerm(billNo, termNo, termStatus, principle, interest, unpaidPrinciple, unpaidInterest, paidPrinciple, paidInterest);
        TermFundDO term = termMap.get(LoanCheckData.termMapKey(billNo, termNo));
        if (paidOutType != null) {
            Assert.assertEquals(paidOutType, term.getPaidOutType());
        }
    }

    public void checkTerm(String billNo,
                          Integer termNo,
                          TermStatus termStatus,
                          Integer principle,
                          Integer interest,
                          Integer unpaidPrinciple,
                          Integer unpaidInterest,
                          Integer paidPrinciple,
                          Integer paidInterest) {

        TermFundDO term = termMap.get(LoanCheckData.termMapKey(billNo, termNo));
        if (term.getPaidInt().compareTo(0) < 0) {
            System.out.println("getPaidPrin" + term.getPaidPrin());
        }
        Assert.assertEquals(termStatus, term.getTermStatus());
        Assert.assertEquals(principle, (Integer) term.getSchdTotalPrin());
        Assert.assertEquals(interest, (Integer) term.getSchdTotalInt());
        Assert.assertEquals(unpaidPrinciple, (Integer) term.getUnpaidPrin());
        Assert.assertEquals(unpaidInterest, (Integer) term.getUnpaidInt());
        Assert.assertEquals(paidPrinciple, (Integer) IntegerUtil.null2Zero(term.getPaidPrin()));
        Assert.assertEquals(paidInterest, (Integer) IntegerUtil.null2Zero(term.getPaidInt()));
    }

    public void checkTermSchdActual(String billNo,
                                    Integer termNo,
                                    TermStatus termStatus,
                                    Integer principle,
                                    Integer interest,
                                    Integer unpaidPrinciple,
                                    Integer unpaidInterest,
                                    Integer paidPrinciple,
                                    Integer paidInterest) {

        TermFundDO term = termMap.get(LoanCheckData.termMapKey(billNo, termNo));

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

    public void checkTermLogRepay(String billNo,
                                  Integer termNo,
                                  String adjustId,
                                  TermStatus termStatus,
                                  Integer principle,
                                  Integer interest,
                                  Integer unpaidPrinciple,
                                  Integer unpaidInterest,
                                  Integer actualPrinciple,
                                  Integer actualInterest,
                                  Integer schdActualPrinciple,
                                  Integer schdActualInterest,
                                  PaidOutType paidOutType) {
        checkTermLog(billNo, termNo, adjustId, termStatus, principle, interest, unpaidPrinciple,
                unpaidInterest, actualPrinciple,
                actualInterest, schdActualPrinciple, schdActualInterest);
        TermFundDO term = termMap.get(LoanCheckData.termMapKey(billNo, termNo));
        if (paidOutType != null) {
            Assert.assertEquals(paidOutType, term.getPaidOutType());
        }

    }

    public void checkTermLog(String billNo,
                             Integer termNo,
                             String adjustId,
                             TermStatus termStatus,
                             Integer principle,
                             Integer interest,
                             Integer unpaidPrinciple,
                             Integer unpaidInterest,
                             Integer actualPrinciple,
                             Integer actualInterest,
                             Integer schdActualPrinciple,
                             Integer schdActualInterest) {
        TermFundLogDO term = termLogDOMap.get(adjustId).get(LoanCheckData.termMapKey(billNo, termNo));
        Assert.assertEquals(termStatus, term.getPostTermStatus());
        Assert.assertEquals(principle, (Integer) term.getPostSchdTotalPrin());
        Assert.assertEquals(interest, (Integer) term.getPostSchdTotalInt());
        Assert.assertEquals(unpaidPrinciple, (Integer) term.getPostUnpaidPrin());
        Assert.assertEquals(unpaidInterest, (Integer) term.getPostUnpaidInt());
        Assert.assertEquals(actualPrinciple, (Integer) IntegerUtil.null2Zero(term.getPostPaidPrin()));
        Assert.assertEquals(actualInterest, (Integer) IntegerUtil.null2Zero(term.getPostPaidInt()));
        Assert.assertEquals(schdActualPrinciple, (Integer) IntegerUtil.null2Zero(term.getPostSchdActualPrin()));
        Assert.assertEquals(schdActualInterest, (Integer) IntegerUtil.null2Zero(term.getPostSchdActualInt()));
    }

    public void checkTermLogSchdActual(String billNo,
                                       Integer termNo,
                                       String deductNo,
                                       TermStatus termStatus,
                                       Integer principle,
                                       Integer interest,
                                       Integer unpaidPrinciple,
                                       Integer unpaidInterest,
                                       Integer paidPrinciple,
                                       Integer paidInterest) {
        TermFundLogDO term = termLogDOMap.get(deductNo).get(LoanCheckData.termMapKey(billNo, termNo));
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

    public void checkLoanCode(String billNo,
                              Integer termNo,
                              List<LoanCodeCheck> loanCodeChecks) {
        List<LoanCodeFundDO> loanCodeDOList = loanCodeMap.get(LoanCheckData.termMapKey(billNo, termNo));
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

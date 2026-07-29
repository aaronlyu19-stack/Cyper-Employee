package cn.caijiajia;

import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.BigDecimalUtil;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import com.google.common.collect.Maps;
import org.assertj.core.util.Lists;
import org.junit.Assert;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;


public class LoanCheckData {
    public Map<String, LoanDO> loanMap = Maps.newHashMap();
    public Map<String, Map<String,LoanLogDO>> loanLogDOMap = Maps.newHashMap();
    public Map<String, TermDO> termMap = Maps.newHashMap();
    public Map<String, Map<String, TermLogDO>> termLogDOMap = Maps.newHashMap();
    public Map<String, List<LoanCodeDO>> loanCodeMap = Maps.newHashMap();

    public static String termMapKey(String billNo, Integer termNo) {
        if(termNo == null){
            return billNo;
        }
        return billNo + "_" + termNo;
    }

    public void checkLoanRepay(String billNo,
                               String productCd,
                               String bank,
                               String assetId,
                               String channel,
                               Integer loanPrin,
                               Integer loanTerm,
                               BigDecimal riskIntRate,
                               BigDecimal fundCostRate,
                               PaidOutType paidOutType) {
        checkLoan(billNo, productCd, bank, assetId, channel, loanPrin, loanTerm, riskIntRate, fundCostRate, null);
        Map<String, LoanLogDO> loanLogDOMap = Lists.newArrayList(this.loanLogDOMap.values()).get(0);
        LoanLogDO loanDO = loanLogDOMap.get(billNo);
        if (paidOutType != null) {
            Assert.assertEquals(paidOutType, loanDO.getPaidOutType());
        }

    }

    public void checkLoan(String billNo,
                          String productCd,
                          String bank,
                          String assetId,
                          String channel,
                          Integer loanPrin,
                          Integer loanTerm,
                          BigDecimal riskIntRate,
                          BigDecimal fundCostRate,
                          GuaranteeType guaranteeType
                          ) {
        LoanDO loanDO = loanMap.get(billNo);
        Assert.assertEquals(loanDO.getProductCd(), productCd);
        Assert.assertEquals(loanDO.getBank(), bank);
        Assert.assertEquals(loanDO.getAssetId(), assetId);
        Assert.assertEquals(loanDO.getChannel(), channel);
        Assert.assertEquals(loanDO.getLoanPrin(), loanPrin);
        Assert.assertEquals(loanDO.getLoanTerm(), loanTerm);
        Assert.assertTrue(BigDecimalUtil.equals(loanDO.getRiskIntRate(), riskIntRate));
        if(fundCostRate != null){
            Assert.assertTrue(BigDecimalUtil.equals(loanDO.getFundCostIntRate(), fundCostRate));
        }
        if (guaranteeType != null){
            Assert.assertEquals(guaranteeType, loanDO.getGuarType());
            Assert.assertEquals(GuaranteeModelEnum.valueFrom(guaranteeType), loanDO.getGuaranteeModel());
        }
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
                                  PaidOutType paidOutType) {
        checkLoanLog(billNo, productCd, bank, assetId, channel, loanPrin, loanTerm, riskIntRate, fundCostRate);
        Map<String, LoanLogDO> loanLogDOMap = Lists.newArrayList(this.loanLogDOMap.values()).get(0);
        LoanLogDO loanDO = loanLogDOMap.get(billNo);
        if (paidOutType != null) {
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
                             BigDecimal fundCostRate) {
        Map<String, LoanLogDO> loanLogDOMap = Lists.newArrayList(this.loanLogDOMap.values()).get(0);
        LoanLogDO loanDO = loanLogDOMap.get(billNo);
        Assert.assertEquals(loanDO.getProductCd(), productCd);
        Assert.assertEquals(loanDO.getBank(), bank);
        Assert.assertEquals(loanDO.getAssetId(), assetId);
        if (channel == null) {
            Assert.assertNull(loanDO.getChannel());
        } else {
            Assert.assertEquals(loanDO.getChannel(), channel);
        }
        Assert.assertEquals(loanDO.getLoanPrin(), loanPrin);
        Assert.assertEquals(loanDO.getLoanTerm(), loanTerm);
        Assert.assertTrue(BigDecimalUtil.equals(loanDO.getIntRate(), riskIntRate));
        if(fundCostRate != null) {
            Assert.assertTrue(BigDecimalUtil.equals(loanDO.getFundCostIntRate(), fundCostRate));
        }
    }

    public void checkLoanLog(String adjustId,
                             String billNo,
                             String productCd,
                             String bank,
                             String assetId,
                             String channel,
                             Integer loanPrin,
                             Integer loanTerm,
                             BigDecimal riskIntRate,
                             BigDecimal fundCostRate) {
        Map<String, LoanLogDO> loanLogDOMap = this.loanLogDOMap.get(adjustId);
        LoanLogDO loanDO = loanLogDOMap.get(billNo);
        Assert.assertEquals(loanDO.getProductCd(), productCd);
        Assert.assertEquals(loanDO.getBank(), bank);
        Assert.assertEquals(loanDO.getAssetId(), assetId);
        if (channel == null) {
            Assert.assertNull(loanDO.getChannel());
        } else {
            Assert.assertEquals(loanDO.getChannel(), channel);
        }
        Assert.assertEquals(loanDO.getLoanPrin(), loanPrin);
        Assert.assertEquals(loanDO.getLoanTerm(), loanTerm);
        Assert.assertTrue(BigDecimalUtil.equals(loanDO.getIntRate(), riskIntRate));
        if(fundCostRate != null) {
            Assert.assertTrue(BigDecimalUtil.equals(loanDO.getFundCostIntRate(), fundCostRate));
        }
    }

    public void checkLoanLogXd(String billNo,
                             String productCd,
                             String bank,
                             String assetId,
                             String channel,
                             Integer loanPrin,
                             Integer loanTerm,
                             BigDecimal riskIntRate,
                             BigDecimal fundCostRate) {
        Map<String, LoanLogDO> loanLogDOMap = Lists.newArrayList(this.loanLogDOMap.values()).get(0);
        LoanLogDO loanDO = loanLogDOMap.get(billNo);
        Assert.assertEquals(loanDO.getProductCd(), productCd);
        Assert.assertEquals(loanDO.getBank(), bank);
        Assert.assertEquals(loanDO.getAssetId(), assetId);
        if (channel == null) {
            Assert.assertNull(loanDO.getChannel());
        } else {
            Assert.assertEquals(loanDO.getChannel(), channel);
        }
        Assert.assertEquals(loanDO.getLoanPrin(), loanPrin);
        Assert.assertEquals(loanDO.getInitTerm(), loanTerm);
        Assert.assertTrue(BigDecimalUtil.equals(loanDO.getIntRate(), riskIntRate));
        if(fundCostRate != null) {
            Assert.assertTrue(BigDecimalUtil.equals(loanDO.getFundCostIntRate(), fundCostRate));
        }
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
        checkTerm(billNo, termNo, termStatus, principle, interest, unpaidPrinciple,
                unpaidInterest, paidPrinciple, paidInterest);
        TermDO term = termMap.get(termMapKey(billNo, termNo));
        if (paidOutType != null) {
            Assert.assertEquals(paidOutType, term.getPaidOutType());
        }
    }

    /**
     * 检查term
     *
     * @param billNo billNo
     * @param termNo termNo
     * @param termStatus termStatus
     * @param principle principle
     * @param interest interest
     * @param unpaidPrinciple unpaidPrinciple
     * @param unpaidInterest unpaidInterest
     * @param paidPrinciple paidPrinciple
     * @param paidInterest paidInterest
     */
    public void checkTerm(String billNo,
                          Integer termNo,
                          TermStatus termStatus,
                          Integer principle,
                          Integer interest,
                          Integer unpaidPrinciple,
                          Integer unpaidInterest,
                          Integer paidPrinciple,
                          Integer paidInterest) {

        TermDO term = termMap.get(termMapKey(billNo, termNo));
        Assert.assertEquals(term.getTermStatus(), termStatus);
        Assert.assertEquals(principle, (Integer) term.getSchdTotalPrin());
        Assert.assertEquals(interest, (Integer) term.getSchdTotalInt());
        Assert.assertEquals(unpaidPrinciple, (Integer) term.getUnpaidPrin());
        Assert.assertEquals(unpaidInterest, (Integer) term.getUnpaidInt());
        Assert.assertEquals(paidPrinciple, (Integer) IntegerUtil.null2Zero(term.getPaidPrin()));
        Assert.assertEquals(paidInterest, (Integer) IntegerUtil.null2Zero(term.getPaidInt()));
    }

    /**
     * 检查term
     *
     * @param billNo billNo
     * @param termNo termNo
     * @param termStatus termStatus
     * @param principle principle
     * @param interest interest
     * @param unpaidPrinciple unpaidPrinciple
     * @param unpaidInterest unpaidInterest
     * @param paidPrinciple paidPrinciple
     * @param paidInterest paidInterest
     * @param payOutTime payOutTime
     */
    public void checkTerm(String billNo,
                          Integer termNo,
                          TermStatus termStatus,
                          Integer principle,
                          Integer interest,
                          Integer unpaidPrinciple,
                          Integer unpaidInterest,
                          Integer paidPrinciple,
                          Integer paidInterest,
                          LocalDateTime payOutTime) {

        TermDO term = termMap.get(termMapKey(billNo, termNo));
        Assert.assertEquals(term.getTermStatus(), termStatus);
        Assert.assertEquals(principle, (Integer) term.getSchdTotalPrin());
        Assert.assertEquals(interest, (Integer) term.getSchdTotalInt());
        Assert.assertEquals(unpaidPrinciple, (Integer) term.getUnpaidPrin());
        Assert.assertEquals(unpaidInterest, (Integer) term.getUnpaidInt());
        Assert.assertEquals(paidPrinciple, (Integer) IntegerUtil.null2Zero(term.getPaidPrin()));
        Assert.assertEquals(paidInterest, (Integer) IntegerUtil.null2Zero(term.getPaidInt()));
        Assert.assertEquals(payOutTime,  term.getPaidOutTime());
    }

    public void checkTermLogRepay(String billNo,
                                  Integer termNo,
                                  String adjustId,
                                  TermStatus termStatus,
                                  Integer principle,
                                  Integer interest,
                                  Integer unpaidPrinciple,
                                  Integer unpaidInterest,
                                  Integer paidPrinciple,
                                  Integer paidInterest,
                                  PaidOutType paidOutType) {
        checkTermLog(billNo, termNo, adjustId, termStatus, principle, interest, unpaidPrinciple,
                unpaidInterest, paidPrinciple, paidInterest);
        TermLogDO term = termLogDOMap.get(adjustId).get(termMapKey(billNo, termNo));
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
                             Integer paidPrinciple,
                             Integer paidInterest) {
        TermLogDO term = termLogDOMap.get(adjustId).get(termMapKey(billNo, termNo));
        Assert.assertEquals(termStatus, term.getPostTermStatus());
        Assert.assertEquals(principle, (Integer) term.getPostSchdTotalPrin());
        Assert.assertEquals(interest, (Integer) term.getPostSchdTotalInt());
        Assert.assertEquals(unpaidPrinciple, (Integer) term.getPostUnpaidPrin());
        Assert.assertEquals(unpaidInterest, (Integer) term.getPostUnpaidInt());
        Assert.assertEquals(paidPrinciple, (Integer) IntegerUtil.null2Zero(term.getPostPaidPrin()));
        Assert.assertEquals(paidInterest, (Integer) IntegerUtil.null2Zero(term.getPostPaidInt()));
    }

    public void checkLoanCode(String billNo,
                              Integer termNo,
                              List<LoanCodeCheck> loanCodeChecks) {
        List<LoanCodeDO> loanCodeDOList = loanCodeMap.get(termMapKey(billNo, termNo));
        loanCodeChecks.forEach(it -> {
            Optional<LoanCodeDO> first = loanCodeDOList.stream().filter(entity -> entity.getLoanCode().equals(it.code)
                    && entity.getBalanceComponent().equals(componentName(it.type))
                    && it.amount.equals(entity.getAmount())).findFirst();
            Assert.assertTrue(first.isPresent());
        });

    }

    /**
     * componentName
     * @param componentType 恒分
     * @return componentName
     */
    private String componentName(TermComponentType componentType) {
        if (componentType == TermComponentType.INTEREST) {
            return "LEGAL_INTEREST";
        }
        return componentType.name();
    }
    /**
     * 检查所属组织
     * @param adjustId 调整id
     * @param billNo 借款单号
     * @param ownedOrg 所属组织
     * @param termNo 期数
     */
    public void checkOwnedOrg(String adjustId,String billNo,String ownedOrg,Integer termNo){
        TermDO termDO = termMap.get(termMapKey(billNo, termNo));
        Assert.assertEquals(ownedOrg,termDO.getOwnedOrg());
        List<LoanCodeDO> loanCodeDOList = loanCodeMap.get(termMapKey(billNo, termNo));
        loanCodeDOList.forEach(loanCodeDO -> {
            Assert.assertEquals(ownedOrg,loanCodeDO.getLabelOwned());
        });
        TermLogDO termLogDO = termLogDOMap.get(adjustId).get(termMapKey(billNo, termNo));
        Assert.assertEquals(ownedOrg,termLogDO.getPostOwnedOrg());
    }
}

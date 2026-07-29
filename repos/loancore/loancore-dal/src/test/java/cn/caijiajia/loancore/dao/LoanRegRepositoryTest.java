package cn.caijiajia.loancore.dao;

import cn.caijiajia.BaseTest;
import cn.caijiajia.loancore.common.type.LoanAction;
import cn.caijiajia.loancore.common.type.LoanRegStatus;
import cn.caijiajia.loancore.dal.dao.ILoanRegDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanRegDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/7/19.
 */
public class LoanRegRepositoryTest extends BaseTest {

    @Autowired
    private DaoFactory daoFactory;

    @Test
    public void testSaveLoanReg() {
        LoanRegDO loanRegDO = new LoanRegDO();
        loanRegDO.setOrg("SHUHE");
        loanRegDO.setLoanRegId(UUID.randomUUID().toString().replace("-",""));
        loanRegDO.setExBizOrderId(UUID.randomUUID().toString());
        loanRegDO.setCustId("3c4d284c-b256-4aa5-a9dd-d9609b3c48f4");
        loanRegDO.setUid("3c4d284c-b256-4aa5-a9dd-d9609b3c48f4");
        loanRegDO.setLoanAcctNo("AN_GROUP202406251049210010700000");
        loanRegDO.setBillNo("CH20248756451232273");
        loanRegDO.setOrderId("ff808081904d4ae401904d4c4a720003");
        loanRegDO.setProductCd("GUARANTEE_LOAN");
        loanRegDO.setProductSubCd("GUARANTEE_LOAN|GUARANTEE_LOAN_12");
        loanRegDO.setBusinessType("GUARANTEE_LOAN");
        loanRegDO.setLoanPrin(100000);
        loanRegDO.setLendingAmt(100000);
        loanRegDO.setWithdrawAmt(100000);
        loanRegDO.setRepayMethod("AI");
        loanRegDO.setLoanAction(LoanAction.A);
        loanRegDO.setActionDate(LocalDate.of(2024, 6, 25));
        loanRegDO.setLoanRegStatus(LoanRegStatus.S);
        loanRegDO.setSetupDate(LocalDate.of(2024, 6, 25));
        loanRegDO.setBank("PACFCRD");
        loanRegDO.setAssetId("PACFCRD");
        loanRegDO.setBankCardId("ab270347-3da3-4891-a3ce-3bee9026bc1f");
        loanRegDO.setChannel("PAXJ");

        final ILoanRegDao loanRegDao = daoFactory.getDao(ILoanRegDao.class);
        loanRegDao.save(loanRegDO);

        final List<LoanRegDO> loanRegList = loanRegDao.findLoanRegList(loanRegDO.getUid());
        System.out.println(loanRegList);
    }

//    @Test
//    public void testSaveLoanDef() {
//        LoanDefDO loanDefDO = new LoanDefDO();
//        loanDefDO.setOrg("SHUHE");
//        loanDefDO.setExBizOrderId("43217fe9-3434-4b74-81ba-09152a1eaab0");
//        loanDefDO.setCustId("3c4d284c-b256-4aa5-a9dd-d9609b3c48f4");
//        loanDefDO.setUid("3c4d284c-b256-4aa5-a9dd-d9609b3c48f4");
//        loanDefDO.setLoanAcctNo("AN_GROUP202406251049210010700000");
//        loanDefDO.setBillNo("CH20248756451232273");
//        loanDefDO.setLoanRegId("ff808081904d4ae401904d4c49f60002");
//        loanDefDO.setProductGroupCd("GUARANTEE_LOAN_GROUP");
//        loanDefDO.setProductCd("GUARANTEE_LOAN");
//        loanDefDO.setProductSubCd("GUARANTEE_LOAN|GUARANTEE_LOAN_12");
//        loanDefDO.setWithdrawAmt(100000);
//        loanDefDO.setRepayMethod("AI");
//        loanDefDO.setAttachInfo("{}");
//        loanDefDO.setLoanTerm(12);
//        loanDefDO.setCycleInterval(1);
//        loanDefDO.setIntRatePeriod("Y");
//        loanDefDO.setIntRate(new BigDecimal("0.35990000"));
//        loanDefDO.setPenRadix("CTD_PRIN");
//        loanDefDO.setPenRatePeriod("D");
//        loanDefDO.setPenRate(new BigDecimal("0.00098600"));
//        loanDefDO.setPenUpRate(new BigDecimal("0.00000000"));
//        loanDefDO.setCompRate(new BigDecimal("0.00000000"));
//        loanDefDO.setGuaranteeFeeMethod("T");
//        loanDefDO.setGuaranteeFeeRadix("ZERO");
//        loanDefDO.setGuaranteeFeeRate(new BigDecimal("0.00000000"));
//        loanDefDO.setGuaranteeFeeVal(0);
//        loanDefDO.setIsJointLoan("N");
//        loanDefDO.setRiskIntRate(new BigDecimal("0.35990000"));
//        loanDefDO.setFundCostIntRate(new BigDecimal("0.04200000"));
//        loanRegRepository.save(loanDefDO);
//    }
}

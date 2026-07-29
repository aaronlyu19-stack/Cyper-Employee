package cn.caijiajia.accountingoperation.service.invoice;

import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import org.junit.Before;
import org.junit.Test;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import static org.junit.Assert.*;

/**
 * SpecialRuleIdentifier 单元测试
 */
public class SpecialRuleIdentifierTest {

    private SpecialRuleIdentifier specialRuleIdentifier;

    private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd");

    @Before
    public void setUp() {
        specialRuleIdentifier = new SpecialRuleIdentifier();
    }

    private Date parseDate(String dateStr) {
        try {
            return SDF.parse(dateStr);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    private LoanInfoNewItemFeignV2 buildLoanInfo(String withdrawDate, String paidOutDate, String bank) {
        LoanInfoNewItemFeignV2 loanInfo = new LoanInfoNewItemFeignV2();
        if (withdrawDate != null) {
            loanInfo.setWithdrawDate(parseDate(withdrawDate));
        }
        if (paidOutDate != null) {
            loanInfo.setPaidOutDate(parseDate(paidOutDate));
        }
        loanInfo.setBank(bank);
        return loanInfo;
    }

    @Test
    public void identify_nullLoanInfo_returnsNull() {
        assertNull(specialRuleIdentifier.identify(null));
    }

    @Test
    public void identify_nullWithdrawDate_returnsNull() {
        LoanInfoNewItemFeignV2 loanInfo = new LoanInfoNewItemFeignV2();
        assertNull(specialRuleIdentifier.identify(loanInfo));
    }

    @Test
    public void identify_rule001_withdrawDateBefore20200331() {
        LoanInfoNewItemFeignV2 loanInfo = buildLoanInfo("2020-01-15", null, "OTHER_BANK");
        assertEquals("RULE_001", specialRuleIdentifier.identify(loanInfo));
    }

    @Test
    public void identify_rule001_exactBoundary() {
        LoanInfoNewItemFeignV2 loanInfo = buildLoanInfo("2020-03-31", null, "OTHER_BANK");
        assertEquals("RULE_001", specialRuleIdentifier.identify(loanInfo));
    }

    @Test
    public void identify_rule001_afterBoundary_noMatch() {
        LoanInfoNewItemFeignV2 loanInfo = buildLoanInfo("2020-04-01", null, "OTHER_BANK");
        assertNull(specialRuleIdentifier.identify(loanInfo));
    }

    @Test
    public void identify_rule002_yangguangMatch() {
        LoanInfoNewItemFeignV2 loanInfo = buildLoanInfo("2024-01-15", "2024-06-01", "YANGGUANG");
        assertEquals("RULE_002", specialRuleIdentifier.identify(loanInfo));
    }

    @Test
    public void identify_rule002_noSettleDate_returnsNull() {
        LoanInfoNewItemFeignV2 loanInfo = buildLoanInfo("2024-01-15", null, "YANGGUANG");
        assertNull(specialRuleIdentifier.identify(loanInfo));
    }

    @Test
    public void identify_rule002_settleDateAfterDeadline_returnsNull() {
        LoanInfoNewItemFeignV2 loanInfo = buildLoanInfo("2024-01-15", "2024-09-01", "YANGGUANG");
        assertNull(specialRuleIdentifier.identify(loanInfo));
    }

    @Test
    public void identify_rule003_shanghaiNongshangMatch() {
        LoanInfoNewItemFeignV2 loanInfo = buildLoanInfo("2024-01-15", "2024-06-01", "SHANGHAI_NONGSHANG");
        assertEquals("RULE_003", specialRuleIdentifier.identify(loanInfo));
    }

    @Test
    public void identify_noRuleMatch_returnsNull() {
        LoanInfoNewItemFeignV2 loanInfo = buildLoanInfo("2024-01-15", "2024-06-01", "OTHER_BANK");
        assertNull(specialRuleIdentifier.identify(loanInfo));
    }
}

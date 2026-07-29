package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.xishbank;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;

/**
 * @author 胡彪
 * @date 2020-07-09
 */
public class XishbankCompensatoryReconServiceTest extends BaseMockTest {
    @InjectMocks
    private XishbankCompensatoryReconService xishbankCompensatoryReconService;

    @Test
    public void test(){
        BankEnum bank = xishbankCompensatoryReconService.getBank();
        Assert.assertEquals(bank,BankEnum.XISHBANK);
    }
}

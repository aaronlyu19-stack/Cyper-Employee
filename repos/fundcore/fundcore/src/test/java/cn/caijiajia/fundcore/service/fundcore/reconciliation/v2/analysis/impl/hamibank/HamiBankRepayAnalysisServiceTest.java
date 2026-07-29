package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.hamibank;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.BaseMockTest;
import org.junit.Test;
import org.mockito.InjectMocks;

public class HamiBankRepayAnalysisServiceTest extends BaseMockTest {

    @InjectMocks
    private HamiBankRepayAnalysisService service;

    @Test
    public void testParseFile() {
        String fileStr = "{\"loanNo\":\"10000017170900000\",\"repayStatus\":\"S\",\"repayStage\":\"1\",\"repayDate\":\"2020-11-15\",\"chargeAmout\":\"100\",\"repayMode\":\"N\",\"marginInterest\":\"200\"}";
        service.parseFile(fileStr, ReconType.REPAY.name());

        String fileStr1 = "{\"loanNo\":\"10000017170900000\",\"repayStatus\":\"F\",\"repayStage\":\"1\",\"repayDate\":\"2020-11-15\",\"chargeAmout\":\"100\",\"repayMode\":\"N\",\"marginInterest\":\"200\"}";
        service.parseFile(fileStr1, ReconType.REPAY.name());

        try {
            service.parseFile("faa",ReconType.REPAY.name());
        }catch (Exception e){}
    }
}
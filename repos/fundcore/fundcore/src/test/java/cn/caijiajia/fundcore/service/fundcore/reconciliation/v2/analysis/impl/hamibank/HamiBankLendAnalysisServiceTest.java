package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.hamibank;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.BaseMockTest;
import org.junit.Test;
import org.mockito.InjectMocks;

public class HamiBankLendAnalysisServiceTest extends BaseMockTest {

    @InjectMocks
    private HamiBankLendAnalysisService service;

    @Test
    public void testParseFile() {
        String fileStr = "{\"loanNo\":\"10000017170900000\",\"lendStatus\":\"S\",\"marginStage\":\"1\",\"lendDate\":\"2020-11-15\",\"lendAmount\":\"100\",\"marginPrincipal\":\"100\",\"marginInterest\":\"200\"}";
        service.parseFile(fileStr, ReconType.LOAN.name());


        String fileStr1 = "{\"loanNo\":\"10000017170900000\",\"lendStatus\":\"F\",\"marginStage\":\"1\",\"lendDate\":\"2020-11-15\",\"lendAmount\":\"100\",\"marginPrincipal\":\"100\",\"marginInterest\":\"200\"}";
        service.parseFile(fileStr1, ReconType.LOAN.name());

        try {
            service.parseFile("fa",ReconType.LOAN.name());
        }catch (Exception e){}
    }
}
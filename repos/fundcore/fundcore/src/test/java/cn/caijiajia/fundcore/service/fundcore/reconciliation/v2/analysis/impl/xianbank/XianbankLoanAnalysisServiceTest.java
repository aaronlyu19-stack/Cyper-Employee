package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.xianbank;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.BaseMockTest;
import org.junit.Test;
import org.mockito.InjectMocks;

public class XianbankLoanAnalysisServiceTest extends BaseMockTest {

    @InjectMocks
    private XianbankLoanAnalysisService service;

    @Test
    public void testParseFile() {
        String fileStr = "000004000000001171|&|12|&|2022-09-15|&|100000|&|100000|&|100|&|2022-09-15|&| |&| |&|S";
        service.parseFile(fileStr, ReconType.LOAN.name());

        try {
            service.parseFile(" ",ReconType.REPAY.name());
        }catch (Exception e){}
    }
}
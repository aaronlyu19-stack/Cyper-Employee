package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.hrbbcf;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.BaseMockTest;
import org.junit.Test;
import org.mockito.InjectMocks;

public class HrbbcfLoanAnalysisServiceTest extends BaseMockTest {

    @InjectMocks
    private HrbbcfLoanAnalysisService service;

    @Test
    public void testParseFile() {
        service.parseFile("hrbbcf2020050700000000194@!@CI418274933615362560@!@吴松松@!@0@!@370102198903075555@!@9@!@S@!@@!@20200507@!@20210605@!@180048@!@156@!@02@!@M@!@6@!@3@!@S@!@0@!@@!@6217001355556655545@!@吴松松@!@0@!@OTH@!@0.0000@!@PAY20200507643@!@2020-05-07 16:46:03@!@20201205", ReconType.LOAN.name());
        try {
            service.parseFile(" ",ReconType.LOAN.name());
        }catch (Exception e){}
    }
}
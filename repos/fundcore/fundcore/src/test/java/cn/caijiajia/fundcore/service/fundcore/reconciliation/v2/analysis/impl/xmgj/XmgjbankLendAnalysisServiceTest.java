package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.xmgj;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.BaseMockTest;
import org.junit.Test;
import org.mockito.InjectMocks;

public class XmgjbankLendAnalysisServiceTest extends BaseMockTest {

    @InjectMocks
    XmgjbankLendAnalysisService service;

    @Test
    public void testParseFile() {
        service.parseFile("000004000000001171|12|2022-09-15|100000|100000| |S", ReconType.LOAN.name());

        try {
            service.parseFile(" ",ReconType.LOAN.name());
        }catch (Exception e){}
    }
}
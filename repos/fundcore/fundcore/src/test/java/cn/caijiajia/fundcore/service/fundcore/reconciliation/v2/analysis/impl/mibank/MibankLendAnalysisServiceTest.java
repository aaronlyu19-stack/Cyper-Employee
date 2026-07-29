package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.mibank;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.BaseMockTest;
import org.junit.Test;
import org.mockito.InjectMocks;

public class MibankLendAnalysisServiceTest extends BaseMockTest {

    @InjectMocks
    private MibankLendAnalysisService service;

    @Test
    public void testParseFile() {
        service.parseFile("A|qinnore2021011900000032076|2021-05-05|444.44|compensate|200|419.16|25.28|2", ReconType.LOAN.name());
        try {
            service.parseFile(" ", ReconType.LOAN.name());
        }catch (Exception e){}
    }
}
package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.qinnobank;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.BaseMockTest;
import org.junit.Test;
import org.mockito.InjectMocks;

public class QinnobankLendAnalysisServiceTest extends BaseMockTest {

    @InjectMocks
    private QinnobankLendAnalysisService service;

    @Test
    public void testParseFile() {
        service.parseFile("LOANRCZ7A4H92P5GGO97,8027472662793601024,2020-11-29,6000.00,0.078012,12", ReconType.LOAN.name());
        try {
            service.parseFile(" ", ReconType.LOAN.name());
        }catch (Exception e){}
    }
}
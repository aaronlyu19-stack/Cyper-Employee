package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.qinnobank;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.BaseMockTest;
import org.junit.Test;
import org.mockito.InjectMocks;

public class QinnobankRepayAnalysisServiceTest extends BaseMockTest {
    @InjectMocks
    private QinnobankRepayAnalysisService service;

    @Test
    public void testParseFile() {
        service.parseFile("HBqinno2020121700000000130,8027834798638415872,qinnore2021011800000014928,2021-03-29,472.00,normal,2,468.80,3.20", ReconType.REPAY.name());

        try {
            service.parseFile(" ", ReconType.REPAY.name());
        }catch (Exception e){}
    }
}
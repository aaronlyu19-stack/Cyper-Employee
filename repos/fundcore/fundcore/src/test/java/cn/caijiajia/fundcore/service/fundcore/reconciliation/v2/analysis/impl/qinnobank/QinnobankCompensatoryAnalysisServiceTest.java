package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.qinnobank;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.BaseMockTest;
import org.junit.Test;
import org.mockito.InjectMocks;

public class QinnobankCompensatoryAnalysisServiceTest extends BaseMockTest {

    @InjectMocks
    private QinnobankCompensatoryAnalysisService service;

    @Test
    public void testParseFile() {
        service.parseFile("HBqinno2021011300000000102,8037594608376135680,qinnore2021011900000032076,2021-05-05,444.44,compensate,2,419.16,25.28", ReconType.REPAY.name());
        try {
            service.parseFile(" ", ReconType.REPAY.name());
        }catch (Exception e){}
    }
}
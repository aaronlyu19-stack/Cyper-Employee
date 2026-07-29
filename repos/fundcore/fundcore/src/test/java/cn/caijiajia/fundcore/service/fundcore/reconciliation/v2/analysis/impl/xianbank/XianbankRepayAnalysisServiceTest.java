package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.xianbank;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.BaseMockTest;
import org.junit.Test;
import org.mockito.InjectMocks;

public class XianbankRepayAnalysisServiceTest extends BaseMockTest {

    @InjectMocks
    private XianbankRepayAnalysisService service;

    @Test
    public void testParseFile() {
        service.parseFile("000004000000001171|&|12|&|2022-09-15|&|100000|&|2022-09-15|&|100|&|2022-09-15|&| |&|11|&|S|&|5|&|6|&|7|&|8|&|9|&|100|&| |&|", ReconType.REPAY.name());

    }

    @Test(expected = CjjServerException.class)
    public void testParseFile2() {
        service.parseFile(" ", ReconType.REPAY.name());
    }
}
package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.xmgj;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.BaseMockTest;
import org.junit.Test;
import org.mockito.InjectMocks;

public class XmgjCompensarotyAnalysisServiceTest extends BaseMockTest {

    @InjectMocks
    private XmgjCompensarotyAnalysisService service;

    @Test
    public void testParseFile() {
        String fileStr = "000004000000001511|E|2|2023-03-25|8687|8101|575|S";
        service.parseFile(fileStr, ReconType.MARGIN.toString());

        try {
            service.parseFile(" ",ReconType.MARGIN.toString());
        }catch (Exception e){}
    }
}
package cn.caijiajia.fundcore.service.buyback.impl;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import org.apache.commons.io.IOUtils;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.io.IOException;
import java.io.InputStream;

import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class SdictktrustBuyBackHandleServiceTest extends BaseMockTest {

    @InjectMocks
    private SdictktrustBuyBackHandleService sdictktrustBuyBackHandleService;
    @Mock
    protected S3Service s3Service;
    @Mock
    protected BizFlowFactory bizFlowFactory;


    @Test
    public void testFileAnalysis() throws IOException {
        InputStream inputStream = IOUtils.toInputStream("1|11|111|11", "UTF-8");
        when(s3Service.downloadFile(anyString(), anyString())).thenReturn(inputStream);
        doNothing().when(bizFlowFactory).runBizFlow(anyString(), anyString(),anyString(),anyMap(),anyMap());
        sdictktrustBuyBackHandleService.fileAnalysis("sr", "/sr");
    }

    @Test
    public void testHandle() {
    }
}
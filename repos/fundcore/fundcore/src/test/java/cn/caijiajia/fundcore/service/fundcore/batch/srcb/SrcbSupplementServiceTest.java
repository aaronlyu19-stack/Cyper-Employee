package cn.caijiajia.fundcore.service.fundcore.batch.srcb;

import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.service.fundcore.common.CertValidLogService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

public class SrcbSupplementServiceTest extends BaseMockTest {

    @InjectMocks
    SrcbSupplementService service;
    @Mock
    private S3FileTransferService s3FileTransferService;
    @Mock
    private BizFlowFactory bizFlowFactory;
    @Mock
    private BfFlowInfoMapper bfFlowInfoMapper;
    @Mock
    private CertValidLogService certValidLogService;
    @Test
    public void execute() {
    }

    @Test
    public void downFilefromS3() {
    }

    @Test
    public void getChartName() {
    }
}
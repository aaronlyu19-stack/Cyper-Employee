package cn.caijiajia.fundcore.service;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.filegw.common.req.FileGwNotifyReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.config.FileTransferConfig;
import cn.caijiajia.fundcore.configuration.FileTransferConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.support.BfTaskThreadFactory;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.SequenceUtil;
import org.apache.commons.io.IOUtils;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class CiticcfcFileGWCallBackServiceTest extends BaseMockTest {

    @InjectMocks
    CiticcfcFileGWCallBackService service;
    @Mock
    private S3Service s3Service;
    @Mock
    private FileTransferConfigs fileTransferConfigs;
    @Mock
    private SequenceUtil sequenceUtil;
    @Mock
    private BizFlowFactory bizFlowFactory;
    @Mock
    private BfTaskThreadFactory threadFactory;
    @Mock
    private CommonService commonService;
    @Mock
    private ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;

    @Test
    public void service() {

        when(fileTransferConfigs.getCiticcfcAfreshDate()).thenReturn(new HashMap<>());
        Map<String, FileTransferConfig.GenAndTransferConfig> genAndTransferConfigMap = new HashMap<>();
        genAndTransferConfigMap.put(FileGenTypeEnum.BATCHRESULTFILE.name().toLowerCase(), new FileTransferConfig.GenAndTransferConfig());
        when(fileTransferConfigs.getGenAndTransferConfig()).thenReturn(genAndTransferConfigMap);
        when(sequenceUtil.getSequenceValue()).thenReturn("Ch111");

        doNothing().when(bizFlowFactory).createBizFlowBatch(anyList());
        doNothing().when(threadFactory).runTask(anyString(),anyString(),anyString());
        FileGwNotifyReq fileGwNotifyReq = new FileGwNotifyReq();
        fileGwNotifyReq.setInterfaceId("d.citiccfc.batch.file");
        fileGwNotifyReq.setResultPath("/result");

        service.service(fileGwNotifyReq);
    }

    @Test
    public void service2() {

        when(fileTransferConfigs.getCiticcfcAfreshDate()).thenReturn(new HashMap<>());
        Map<String, FileTransferConfig.GenAndTransferConfig> genAndTransferConfigMap = new HashMap<>();
        FileTransferConfig.GenAndTransferConfig genAndTransferConfig = new FileTransferConfig.GenAndTransferConfig();
        genAndTransferConfig.setTransfer("/transfer");
        genAndTransferConfig.setGen("/gen");
        genAndTransferConfigMap.put(FileGenTypeEnum.REPAYDETAIL.name().toLowerCase(), genAndTransferConfig);
        when(fileTransferConfigs.getGenAndTransferConfig()).thenReturn(genAndTransferConfigMap);
        when(sequenceUtil.getSequenceValue()).thenReturn("Ch111");

        doNothing().when(bizFlowFactory).createBizFlowBatch(anyList());
        doNothing().when(threadFactory).runTask(anyString(),anyString(),anyString());
        FileGwNotifyReq fileGwNotifyReq = new FileGwNotifyReq();
        fileGwNotifyReq.setInterfaceId("d.citiccfc.batchresultfile");
        fileGwNotifyReq.setResultPath("/result");

        service.service(fileGwNotifyReq);
    }

    @Test
    public void service3() throws IOException {

        when(fileTransferConfigs.getCiticcfcAfreshDate()).thenReturn(new HashMap<>());
        Map<String, FileTransferConfig.GenAndTransferConfig> genAndTransferConfigMap = new HashMap<>();
        genAndTransferConfigMap.put(FileGenTypeEnum.REPAYDETAIL.name().toLowerCase(), new FileTransferConfig.GenAndTransferConfig());
        when(fileTransferConfigs.getGenAndTransferConfig()).thenReturn(genAndTransferConfigMap);
        when(sequenceUtil.getSequenceValue()).thenReturn("Ch111");

        doNothing().when(bizFlowFactory).createBizFlowBatch(anyList());
        doNothing().when(threadFactory).runTask(anyString(),anyString(),anyString());

        InputStream inputStream = IOUtils.toInputStream("1|11|111|00000|2022-03-02|11", "UTF-8");
        when(s3Service.downloadFile(isNull(), anyString())).thenReturn(inputStream);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        stageOrder.setTotalStage(1);
        stageOrder.setFundStatus(StagePlanStatusEnum.LENDING.name());
        when(stageOrderService.getStageOrderLoanReceiptNo(anyString())).thenReturn(stageOrder);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setId(1);
        stagePlan.setStageNo(1);
        when(stagePlanService.getStagePlanByStage(any(), anyInt())).thenReturn(stagePlan);

        when(stagePlanService.updateByPrimaryKeySelective(any())).thenReturn(1);

        doNothing().when(stageOrderService).updateByPrimaryKeySelective(any());

        doNothing().when(clearingRepayReconAgentAdapter).handleMargin(any(), any());
        FileGwNotifyReq fileGwNotifyReq = new FileGwNotifyReq();
        fileGwNotifyReq.setInterfaceId("d.citiccfc.margin.file");
        fileGwNotifyReq.setResultPath("/result");


        service.service(fileGwNotifyReq);
    }
}
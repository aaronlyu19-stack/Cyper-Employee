package cn.caijiajia.fundcore.service.fundcore.batch.xishang;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.recon.file.parser.repay.impl.XishangRebateAnalysisService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.*;
import org.springframework.core.task.TaskExecutor;
import org.springframework.transaction.support.TransactionCallback;

import java.util.Arrays;
import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class XishangOfflineRepayPushServiceTest extends BaseMockTest {

    @InjectMocks
    XishangOfflineRepayPushService service;
    @Mock
    private BizFlowFactory bizFlowFactory;
    @Mock
    private StageOrderService stageOrderService;
    @Mock
    private TransLogService transLogService;
    @Mock
    private XishangRebateAnalysisService xishangRebateAnalysisService;
    @Mock
    private Configs configs;
    @Mock
    private cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService ObtainUserInfoService;
    @Mock
    private ObtainCardService cardService;
    @Mock
    private S3FileTransferService s3FileTransferService;
    @Mock
    private TaskExecutor taskExecutor;
//    @Captor
//    private ArgumentCaptor<XishangOfflineRepayPushService.RepayPushThread> captor;

    @Test(expected = CjjClientException.class)
    public void begin() {
        String fileContent = "";
        when(s3FileTransferService.downloadString(Mockito.isNull(), anyString(),anyString())).thenReturn(null);
//
//        JSONObject jsonObject = new JSONObject();
//        when(xishangRebateAnalysisService.parseFile(anyString(), anyString())).thenReturn(Arrays.asList(jsonObject));
//
//        doNothing().when(taskExecutor).execute(captor.capture());
//        captor.getValue().run();
        service.begin(new Date(), "LEND");
    }


    @Test
    public void pushRebateData() {
    }

    @Test
    public void isHbDropped() {
    }
}
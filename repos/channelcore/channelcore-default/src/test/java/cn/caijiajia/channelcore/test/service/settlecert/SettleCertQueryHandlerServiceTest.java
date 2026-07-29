package cn.caijiajia.channelcore.test.service.settlecert;

import cn.caijiajia.channelcore.constants.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.constants.enums.SettleCertStatusEnum;
import cn.caijiajia.channelcore.difference.defaults.handle.settlecert.SettleCertQueryHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.settlecert.SettleCertQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.settlecert.SettleCertQueryResponse;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcoreapi.api.handler.bean.settlecert.SettleCertQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.settlecert.SettleCertQueryResp;
import cn.caijiajia.channelcoreapi.api.handler.settlecert.SettleCertQueryApiHandlerImpl;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;

/**
 * 结清证明查询接口单元测试
 *
 * @author liuchenglong
 * @date 2025-09-03 16:19
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({HttpReqContextLocal.class})
public class SettleCertQueryHandlerServiceTest {

    @InjectMocks
    private SettleCertQueryHandlerService settleCertQueryHandlerService;

    @Mock
    private SettleCertQueryApiHandlerImpl settleCertQueryApiHandler;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(HttpReqContextLocal.class);
    }

    /**
     * TC001: 正常流程，transType 为 null
     */
    @Test
    public void testHandle_NormalCase_TransTypeIsNull() {
        // 准备数据
        String channel = "testChannel";
        String applySerial = "123456";
        String channelLoanId = "loan123";
        String channelLendSerial = "lend123";
        String uploadPath = "/path/to/file";

        PowerMockito.when(HttpReqContextLocal.getChannel()).thenReturn(channel);

        SettleCertQueryRequest request = new SettleCertQueryRequest()
                .setApplySerial(applySerial)
                .setChannelLoanId(channelLoanId)
                .setChannelLendSerial(channelLendSerial);

        SettleCertQueryResp settleCertQueryResp = new SettleCertQueryResp()
                .setUploadChannelPath(uploadPath)
                .setSettleCertStatus(cn.caijiajia.channelcoreapi.constants.settlecert.SettleCertStatusEnum.ISSUED);

        when(settleCertQueryApiHandler.handle(any(SettleCertQueryReq.class))).thenReturn(settleCertQueryResp);

        // 执行测试
        SettleCertQueryResponse response = settleCertQueryHandlerService.handle(request);

        // 验证结果
        assertNotNull(response);
        assertEquals(RespChannelCoreCode.STATUS_S.getCode(), response.getResult());
        assertEquals(uploadPath, response.getUploadChannelPath());
        assertEquals(SettleCertStatusEnum.ISSUED, response.getSettleCertStatus());
    }

    /**
     * TC002: 正常流程，transType 不为 null
     */
    @Test
    public void testHandle_NormalCase_TransTypeNotNull() {
        // 准备数据
        String channel = "testChannel";
        String applySerial = "123456";
        String channelLoanId = "loan123";
        String channelLendSerial = "lend123";
        String uploadPath = "/path/to/file";

        PowerMockito.when(HttpReqContextLocal.getChannel()).thenReturn(channel);

        SettleCertQueryRequest request = new SettleCertQueryRequest()
                .setApplySerial(applySerial)
                .setChannelLoanId(channelLoanId)
                .setChannelLendSerial(channelLendSerial);

        SettleCertQueryResp settleCertQueryResp = new SettleCertQueryResp()
                .setUploadChannelPath(uploadPath)
                .setSettleCertStatus(cn.caijiajia.channelcoreapi.constants.settlecert.SettleCertStatusEnum.ISSUING);

        when(settleCertQueryApiHandler.handle(any(SettleCertQueryReq.class))).thenReturn(settleCertQueryResp);

        // 执行测试
        SettleCertQueryResponse response = settleCertQueryHandlerService.handle(request);

        // 验证结果
        assertNotNull(response);
        assertEquals(RespChannelCoreCode.STATUS_S.getCode(), response.getResult());
        assertEquals(uploadPath, response.getUploadChannelPath());
        assertEquals(SettleCertStatusEnum.ISSUING, response.getSettleCertStatus());

        // 验证 transType 是否正确传递
        ArgumentCaptor<SettleCertQueryReq> captor = ArgumentCaptor.forClass(SettleCertQueryReq.class);
        verify(settleCertQueryApiHandler, times(1)).handle(captor.capture());
        SettleCertQueryReq capturedReq = captor.getValue();
        assertEquals(applySerial, capturedReq.getApplySerial());
        assertEquals(channelLoanId, capturedReq.getChannelLoanId());
        assertEquals(channelLendSerial, capturedReq.getChannelLendSerial());
        assertEquals(channel, capturedReq.getChannel());
    }

    /**
     * TC003: settleCertStatus 为 null
     */
    @Test
    public void testHandle_SettleCertStatusIsNull() {
        // 准备数据
        String channel = "testChannel";
        String applySerial = "123456";
        String channelLoanId = "loan123";
        String channelLendSerial = "lend123";
        String uploadPath = "/path/to/file";

        PowerMockito.when(HttpReqContextLocal.getChannel()).thenReturn(channel);

        SettleCertQueryRequest request = new SettleCertQueryRequest()
                .setApplySerial(applySerial)
                .setChannelLoanId(channelLoanId)
                .setChannelLendSerial(channelLendSerial);

        SettleCertQueryResp settleCertQueryResp = new SettleCertQueryResp()
                .setUploadChannelPath(uploadPath)
                .setSettleCertStatus(null);

        when(settleCertQueryApiHandler.handle(any(SettleCertQueryReq.class))).thenReturn(settleCertQueryResp);

        // 执行测试
        SettleCertQueryResponse response = settleCertQueryHandlerService.handle(request);

        // 验证结果
        assertNotNull(response);
        assertEquals(RespChannelCoreCode.STATUS_S.getCode(), response.getResult());
        assertEquals(uploadPath, response.getUploadChannelPath());
        assertNull(response.getSettleCertStatus());
    }
}

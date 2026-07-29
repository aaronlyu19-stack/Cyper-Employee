package cn.caijiajia.channelcore.test.loancoreapi.handler.access;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.test.loancoreapi.BaseUnitTest;
import cn.caijiajia.channelcoreapi.api.handler.access.AccessApiHandlerImpl;
import cn.caijiajia.channelcoreapi.api.handler.bean.access.AccessReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.access.AccessResp;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
import cn.caijiajia.channelcoreapi.convertor.AccessMapping;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import com.google.common.collect.Maps;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 撞库单元测试
 *
 * @author wangtaotao
 * @date 2025/1/24
 */
public class AccessApiHandlerImplUnitTest extends BaseUnitTest {

    @InjectMocks
    private AccessApiHandlerImpl accessApiHandlerImpl;

    @Mock
    private BizFlowService bizFlowService;

    @Mock
    private ChannelApiConfigs channelApiConfigs;

    @Mock
    private AccessMapping accessMapping;


    @Test
    public void testMethod() {
        assertEquals(Method.ACCESS.getMethod(), accessApiHandlerImpl.method());
    }

    @Test
    public void testHandleWhenBizflowRespIsNull() {
        AccessReq accessReq = new AccessReq();
        AccessBO accessBO = new AccessBO();
        when(accessMapping.convertAccessBO(accessReq)).thenReturn(accessBO);
        when(channelApiConfigs.getBizFlowKeyMapping()).thenReturn(Maps.newHashMap());
        when(bizFlowService.runBizFlowV5(any(), any(), any(), any())).thenReturn(null);

        AccessResp accessResp = accessApiHandlerImpl.handle(accessReq);
        assertEquals(AccessStatus.REJECT, accessResp.getAccessStatus());
        assertEquals(ResponseEnum.SYS_ERROR.getCode(), accessResp.getCode());
        assertEquals(ResponseEnum.SYS_ERROR.getMsg(), accessResp.getMsg());
    }

    @Test
    public void testHandleWhenBizflowRespIsNotNull() {
        AccessReq accessReq = new AccessReq();
        AccessBO accessBO = new AccessBO();
        when(accessMapping.convertAccessBO(accessReq)).thenReturn(accessBO);
        when(channelApiConfigs.getBizFlowKeyMapping()).thenReturn(Maps.newHashMap());
        when(bizFlowService.runBizFlowV5(any(), any(), any(), any())).thenReturn(new  BizflowResp<>());
        AccessResp expectedResp = new AccessResp();
        when(accessMapping.convertAccessRes(any())).thenReturn(expectedResp);

        AccessResp accessResp = accessApiHandlerImpl.handle(accessReq);
        assertEquals(expectedResp, accessResp);
    }

    @Test
    public void testRequestClass() {
        assertEquals(AccessReq.class, accessApiHandlerImpl.requestClass());
    }
}
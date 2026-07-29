package cn.caijiajia.channelcore.openapi.convert.dxm.card;

import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmQuerySmsCodeVerifyResultRequest;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmQuerySmsCodeVerifyResultResponse;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.when;

/**
 * @author wuxiaoxing
 * @date 2023/12/5 14:38
 */
@Ignore
public class DxmQuerySmsCodeVerifyResultConvertorTest {

    @InjectMocks
    private DxmQuerySmsCodeVerifyResultConvertor convertor;

    @Mock
    private ParamHandleService paramHandleService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        Map<String, IConvertService> convertServiceMap = Maps.newHashMap();
        ReflectionTestUtils.setField(convertor, "convertServiceMap", convertServiceMap);
    }

    @Test
    public void convertorToRequest() {

        HttpReqContextLocal.creation();

        when(paramHandleService.requestConvert(Mockito.anyString(), Mockito.anyObject()))
                .thenAnswer(e -> DxmQuerySmsCodeVerifyResultRequest
                        .builder()
                        .mobile("11111")
                        .userId("11111")
                        .seqNo("11111")
                        .build());

        // Prepare test data
        Object req = new Object();
        String channel = "testChannel";

        // Set the channel and other necessary data in the HttpReqContextLocal
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, channel);

        // Call the method under test
        Request result = convertor.convertorToRequest(req);

        // Verify the result
        assertNotNull(result);
        Assert.assertEquals(channel, HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME));
        Assert.assertTrue(result instanceof DxmQuerySmsCodeVerifyResultRequest);

    }

    @Test
    public void convertToDto() {

        String channel = "testChannel";
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, channel);

        when(paramHandleService.responseConvert(Mockito.any(DxmQuerySmsCodeVerifyResultResponse.class)))
                .thenAnswer(e -> {
                    DxmQuerySmsCodeVerifyResultResponse dxmQuerySmsCodeVerifyResultResponse = new DxmQuerySmsCodeVerifyResultResponse();
                    dxmQuerySmsCodeVerifyResultResponse.setVerifyStatus(1);
                    return dxmQuerySmsCodeVerifyResultResponse;
                });

        Object result = convertor.convertToDto(new DxmQuerySmsCodeVerifyResultResponse());

        // Verify the result
        assertNotNull(result);

    }
}
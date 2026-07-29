package cn.caijiajia.channelcore.openapi.convert.dxm.lend;

import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmLendTrialResponse;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/12/5 18:43
 */
public class DxmLendTrialConvertorTest {

    @InjectMocks
    private DxmLendTrialConvertor dxmLendTrialConvertor;

    @Mock
    private ParamHandleService paramHandleService;

    @Spy
    private DxmLendTrialConvertServiceImpl dxmLendTrialConvertService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Map<String, IConvertService> convertServiceMap = Maps.newHashMap();
        convertServiceMap.put(Joiner.on("_").join(dxmLendTrialConvertService.channel(), dxmLendTrialConvertService.scene()),dxmLendTrialConvertService);
        ReflectionTestUtils.setField(dxmLendTrialConvertor, "convertServiceMap", convertServiceMap);

    }

    @Test
    public void convertorToRequest() {

        Mockito.when(paramHandleService.requestConvert(Mockito.anyString(), Mockito.anyObject()))
                .thenAnswer(e -> {
                    LendTrialRequest lendTrialRequest = LendTrialRequest.builder().build();
                    return lendTrialRequest;
                });

        Mockito.when(paramHandleService.responseConvert(Mockito.any()))
                .thenAnswer(e -> {
                    DxmLendTrialResponse dxmLendTrialResponse = (DxmLendTrialResponse) DxmLendTrialResponse.builder().build();
                    return dxmLendTrialResponse;
                });

        HttpReqContextLocal.creation();

        // Prepare test data
        Object req = new Object();
        String channel = "testChannel";
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, channel);
        String param = req.toString();

        // Mock dependencies
        LendTrialRequest expectedRequest = new LendTrialRequest();
        expectedRequest.setRequestNo(UuidUtil.uuid());

        // Execute the method to be tested
        LendTrialRequest result = (LendTrialRequest) dxmLendTrialConvertor.convertorToRequest(req);

        System.out.println(JSON.toJSONString(result));
    }

    @Test
    public void convertToDto() {
        // Create a mock DxmLendTrialResponse object
        DxmLendTrialResponse response = new DxmLendTrialResponse();

        // Create a mock channel
        String channel = "mockChannel";

        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, channel);

        // Call the convertToDto method of the convertor with the mock response object
        Object result = dxmLendTrialConvertor.convertToDto(response);

        System.out.println(JSON.toJSONString(result));
    }

    @Test
    public void exceptionConvert() {
        // Prepare
        String channel = "testChannel";
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, channel);

        // Execute
        Response response = dxmLendTrialConvertor.exceptionConvert(new Throwable());

        System.out.println(JSON.toJSONString(response));
    }
}
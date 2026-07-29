package cn.caijiajia.channelcore.openapi.convert.dxm.credit;

import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmUserInfoChangeRequest;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static cn.caijiajia.channelcore.enums.ParamConfigChannel.DXM;

/**
 * @author wuxiaoxing
 * @date 2024/3/12 15:36
 */
public class DxmUserInfoChangeConvertorTest {

    @InjectMocks
    private DxmUserInfoChangeConvertor dxmUserInfoChangeConvertor;

    @Mock
    private ParamHandleService paramHandleService;



    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Map<String, IConvertService> convertServiceMap = Maps.newHashMap();
        ReflectionTestUtils.setField(dxmUserInfoChangeConvertor, "convertServiceMap", convertServiceMap);

        Mockito.when(paramHandleService.requestConvert(Mockito.anyString(), Mockito.any())).thenAnswer(e->{
            return DxmUserInfoChangeRequest.builder().build();
        });

        Mockito.when(paramHandleService.responseConvert(Mockito.any())).thenAnswer(e->{
            return null;
        });
    }

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, DXM.getChannel());

        DxmUserInfoChangeRequest request = (DxmUserInfoChangeRequest) dxmUserInfoChangeConvertor.convertorToRequest("{\"data\":{\"reqSn\":\"11111\",\"timestamp\":\"22222\",\"bizMsg\":{\"transactionId\":\"dxmtest202309151518001\",\"changeTime\":\"2023-03-12 14:20:00\",\"prcid\":\"420101199706181116\",\"name\":\"赵瑾昆\",\"cerType\":\"\",\"certValidStartDate\":\"2010.04.05\",\"certValidEndDate\":\"2030.04.05\",\"nationality\":\"42010119810218205X\",\"sex\":\"01\",\"occupation\":\"42010119810218205X\",\"address\":\"42010119810218205X\",\"phoneNumber\":\"42010119810218205X\",\"phoneStatus\":\"42010119810218205X\",\"expanding\":\"123\"}}}");
        System.out.println(JSON.toJSONString(request));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, DXM.getChannel());
        Object o = dxmUserInfoChangeConvertor.convertToDto(DefaultResponseBody.success());
        System.out.println(JSON.toJSONString(o));
    }

    @Test
    public void exceptionConvert() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, DXM.getChannel());
        dxmUserInfoChangeConvertor.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg()));
    }
}
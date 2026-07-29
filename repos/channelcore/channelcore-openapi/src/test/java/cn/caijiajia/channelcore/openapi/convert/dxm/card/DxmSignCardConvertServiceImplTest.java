package cn.caijiajia.channelcore.openapi.convert.dxm.card;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/5 15:07
 */
public class DxmSignCardConvertServiceImplTest {

    @InjectMocks
    private DxmSignCardConvertServiceImpl service;


    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void convertorToRequest() {
    }

    @Test
    public void convertToDto() {
        // Arrange
        SigningCardRequest signingCardRequest = new SigningCardRequest();
        signingCardRequest.setRequestNo("123456");

        DefaultResponseBody responseBody = DefaultResponseBody.builder()
                .result(RespChannelCoreCode.STATUS_S.getCode())
                .build();

        // Act
        Object result = service.convertToDto(responseBody, new Object(), signingCardRequest);
        System.out.println(JSON.toJSONString(result));

        responseBody.setResult(RespChannelCoreCode.STATUS_F.getCode());
        // Act
        Object result2 = service.convertToDto(responseBody, new Object(), signingCardRequest);
        System.out.println(JSON.toJSONString(result2));

    }
}
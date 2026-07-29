package cn.caijiajia.channelcore.difference.tckj.conver.access;

import cn.caijiajia.channelcore.difference.tckj.entity.webvo.access.TckjAccessRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.access.TckjAccessResponse;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessExtendRequest;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 14:25
 */
public class TckjAccessConvertorTest {

    @InjectMocks
    private TckjAccessConvertor tckjAccessConvertor;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void convertorToRequest() {
        // 创建一个TckjAccessRequest对象
        TckjAccessRequest tckjAccessRequest = new TckjAccessRequest();
        tckjAccessRequest.setPhoneIdCard("12345678901_*****"); // 设置合适的phoneIdCard值
        tckjAccessRequest.setUserName("testUser");
        tckjAccessRequest.setOpenId("testOpenId");
        tckjAccessRequest.setProductId("testProductId");

        // 调用被测试方法
        AccessExtendRequest result = (AccessExtendRequest) tckjAccessConvertor.convertorToRequest(JSON.toJSONString(tckjAccessRequest));

    }

    @Test
    public void convertToDto() {
        // Test case 1: DefaultResponseBody result is STATUS_S
        DefaultResponseBody defaultResponseBody1 = new DefaultResponseBody();
        defaultResponseBody1.setResult(RespChannelCoreCode.STATUS_S.getCode());
        TckjAccessResponse response1 = (TckjAccessResponse) tckjAccessConvertor.convertToDto(defaultResponseBody1);


        // Test case 2: DefaultResponseBody result is not STATUS_S
        DefaultResponseBody defaultResponseBody2 = new DefaultResponseBody();
        defaultResponseBody2.setResult(RespChannelCoreCode.STATUS_F.getCode());
        defaultResponseBody2.setReasonMsg("REASON_MSG");
        TckjAccessResponse response2 = (TckjAccessResponse) tckjAccessConvertor.convertToDto(defaultResponseBody2);


        // Test case 3: DefaultResponseBody reasonMsg is STOCK_CUSTOMERS
        DefaultResponseBody defaultResponseBody3 = new DefaultResponseBody();
        defaultResponseBody3.setReasonMsg("STOCK_CUSTOMERS");
        TckjAccessResponse response3 = (TckjAccessResponse) tckjAccessConvertor.convertToDto(defaultResponseBody3);

    }
}
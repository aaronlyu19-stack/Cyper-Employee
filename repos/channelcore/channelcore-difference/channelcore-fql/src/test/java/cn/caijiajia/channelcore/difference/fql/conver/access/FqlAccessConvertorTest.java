package cn.caijiajia.channelcore.difference.fql.conver.access;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 17:58
 */
public class FqlAccessConvertorTest {

    @InjectMocks
    private FqlAccessConvertor fqlAccessConvertor;

    @Mock
    private ValidateUtil validateUtil;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void convertorToRequest() {
        // 构造输入对象
        JSONObject jsonObject = JSON.parseObject("{\"creditIdHash\":\"1234567890\",\"mobileHash\":\"0987654321\",\"nameHash\":\"abcdefg\",\"userId\":\"xyz\"}");
        Object obj = jsonObject;

        // 调用被测试的方法
        Request actualRequest = fqlAccessConvertor.convertorToRequest(obj);

        System.out.println(JSON.toJSONString(actualRequest));
    }

    @Test
    public void convertToDto() {
        // Create a DefaultResponseBody instance with valid data
        DefaultResponseBody defaultResponseBody = new DefaultResponseBody();
        defaultResponseBody.setReasonCode("ACCESS_SUCCESS");
        defaultResponseBody.setResult("STATUS_S");

        // Execute the method
        Response response = fqlAccessConvertor.convertToDto(defaultResponseBody);

        System.out.println(JSON.toJSONString(response));

    }
}
package cn.caijiajia.channelcore.difference.fql.conver.contract;

import cn.caijiajia.channelcore.difference.fql.entity.webvo.contract.FqlSignResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/4/4 15:43
 */
public class FqlLoanSignConvertTest  {
    @InjectMocks
    private FqlLoanSignConvert convert;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void test() {
        String fqlLoanSignRequest = "{\n" +
                "    \"fqlOrderId\": \"O20220916052596506130\",\n" +
                "    \"creditFlowId\": \"\",\n" +
                "    \"partnerOrderId\": \"98221201182520819800\",\n" +
                "    \"openId\": \"111111\",\n" +
                "    \"method\": \"contract.query.orderSign\"\n" +
                "}";
        Request request = convert.convertorToRequest(fqlLoanSignRequest);
        System.out.println(JSON.toJSONString(request));

        String fqlSignResponse = "{}";
        Response response = convert.convertToDto(JSON.parseObject(fqlSignResponse, FqlSignResponse.class));
        System.out.println(JSON.toJSONString(response));
    }

}
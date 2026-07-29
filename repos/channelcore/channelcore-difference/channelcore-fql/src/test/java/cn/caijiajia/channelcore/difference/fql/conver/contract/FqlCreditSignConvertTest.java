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
 * @date 2023/4/4 14:38
 */
public class FqlCreditSignConvertTest  {

    @InjectMocks
    private FqlCreditSignConvert creditSignConvert;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void test() {
        String fqlCreditSignRequest = "{\"creditFlowId\":\"\",\"openId\":\"111111\",\"method\":\"contract.query.creditSign\"}";
        Request request = creditSignConvert.convertorToRequest(fqlCreditSignRequest);
        System.out.println(JSON.toJSONString(request));

        String fqlSignResponse = "{}";
        Response response = creditSignConvert.convertToDto(JSON.parseObject(fqlSignResponse, FqlSignResponse.class));
        System.out.println(JSON.toJSONString(response));
    }


}